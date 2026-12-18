package com.xyloryn.owner.ui.screens

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.drawable.BitmapDrawable
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.net.Uri
import android.os.Looper
import android.view.ViewGroup
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material.icons.rounded.Navigation
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.TextButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import com.xyloryn.owner.domain.model.ScheduledTripPlan
import com.xyloryn.owner.domain.model.TripRoutePreset
import com.xyloryn.owner.model.AppLanguage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import org.osmdroid.config.Configuration
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.BoundingBox
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.Marker as OsmMarker
import org.osmdroid.views.overlay.Polyline as OsmPolyline
import org.osmdroid.views.overlay.TilesOverlay
import java.io.File
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

private data class PlaceResult(
    val displayName: String,
    val shortName: String,
    val lat: Double,
    val lon: Double
)

private data class RouteResult(
    val points: List<GeoPoint>,
    val distanceKm: Double,
    val durationMin: Int
)

@SuppressLint("MissingPermission")
@Composable
fun MapScreen(
    language: AppLanguage,
    plan: ScheduledTripPlan,
    presets: List<TripRoutePreset>,
    onSavePlan: (ScheduledTripPlan) -> Unit,
    onOpenAiVoice: () -> Unit,
    engineRunning: Boolean = false,
    onPrepareCarForTrip: () -> Unit = {},
    contentPadding: PaddingValues
) {
    val context = LocalContext.current
    val focusManager = LocalFocusManager.current
    val scope = rememberCoroutineScope()
    val isAr = language == AppLanguage.AR

    val gold = Color(0xFFE6C875)
    val goldBright = Color(0xFFFFF0B8)
    val goldDark = Color(0xFFB88D38)
    val darkBg = Color(0xFF141619)
    val muted = Color(0xFF9EA5B5)

    // Intro shimmer overlay state (plays cleanly for ~2s then fades out)
    var showMapIntro by remember { mutableStateOf(true) }
    val introShimmer = remember { Animatable(-0.3f) }
    val introAlpha = remember { Animatable(1f) }
    LaunchedEffect(Unit) {
        launch { introShimmer.animateTo(1.35f, tween(1300, easing = LinearEasing)) }
        delay(1350)
        introAlpha.animateTo(0f, tween(550, easing = FastOutSlowInEasing))
        showMapIntro = false
    }

    // Live GPS coordinates (default Alexandria fallback until GPS locks)
    var myLat by remember { mutableDoubleStateOf(31.2454) }
    var myLon by remember { mutableDoubleStateOf(29.9954) }
    var carBearing by remember { mutableFloatStateOf(0f) }
    var hasLiveGps by remember { mutableStateOf(false) }

    // Search & destination state
    var searchQuery by remember { mutableStateOf("") }
    var searchResults by remember { mutableStateOf<List<PlaceResult>>(emptyList()) }
    var isSearching by remember { mutableStateOf(false) }
    var selectedDest by remember { mutableStateOf<PlaceResult?>(null) }
    var activeRoute by remember { mutableStateOf<RouteResult?>(null) }
    var isRouting by remember { mutableStateOf(false) }
    var routeError by remember { mutableStateOf<String?>(null) }
    var showPrepareCarDialog by remember { mutableStateOf(false) }

    // Predictive live autocomplete as the user types (debounced 380ms)
    LaunchedEffect(searchQuery) {
        val q = searchQuery.trim()
        if (q.length < 2) {
            searchResults = emptyList()
            isSearching = false
            return@LaunchedEffect
        }
        if (selectedDest != null && q.equals(selectedDest?.shortName?.trim(), ignoreCase = true)) {
            return@LaunchedEffect
        }
        delay(380L)
        isSearching = true
        val found = fetchNominatimPlaces(q)
        searchResults = found
        isSearching = false
    }

    // Preview animation state along the golden route
    var previewCarPoint by remember { mutableStateOf<GeoPoint?>(null) }
    var mapViewRef by remember { mutableStateOf<MapView?>(null) }

    // Start live GPS updates cleanly
    DisposableEffect(context) {
        val locManager = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager
        val hasFine = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
        val hasCoarse = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED

        val listener = object : LocationListener {
            override fun onLocationChanged(location: Location) {
                val prev = GeoPoint(myLat, myLon)
                val next = GeoPoint(location.latitude, location.longitude)
                if (hasLiveGps && prev.distanceToAsDouble(next) > 3.0) {
                    carBearing = if (location.hasBearing()) location.bearing else computeBearing(prev, next)
                }
                myLat = location.latitude
                myLon = location.longitude
                hasLiveGps = true
            }
        }

        if ((hasFine || hasCoarse) && locManager != null) {
            runCatching {
                val last = locManager.getLastKnownLocation(LocationManager.GPS_PROVIDER)
                    ?: locManager.getLastKnownLocation(LocationManager.NETWORK_PROVIDER)
                if (last != null) {
                    myLat = last.latitude
                    myLon = last.longitude
                    hasLiveGps = true
                }
                if (locManager.isProviderEnabled(LocationManager.GPS_PROVIDER)) {
                    locManager.requestLocationUpdates(LocationManager.GPS_PROVIDER, 2500L, 4f, listener, Looper.getMainLooper())
                }
                if (locManager.isProviderEnabled(LocationManager.NETWORK_PROVIDER)) {
                    locManager.requestLocationUpdates(LocationManager.NETWORK_PROVIDER, 4000L, 10f, listener, Looper.getMainLooper())
                }
            }
        }

        onDispose {
            runCatching { locManager?.removeUpdates(listener) }
        }
    }

    // Trigger real place search (OpenStreetMap Nominatim — free, zero API key)
    fun performSearch() {
        val q = searchQuery.trim()
        if (q.length < 2) return
        focusManager.clearFocus()
        isSearching = true
        routeError = null
        scope.launch {
            val found = fetchNominatimPlaces(q)
            searchResults = found
            isSearching = false
            if (found.isEmpty()) {
                routeError = if (isAr) "ملقيناش نتائج لـ \"$q\"" else "No places found for \"$q\""
            }
        }
    }

    // Select a place & compute real driving route (OSRM — free, zero API key)
    fun selectDestination(place: PlaceResult) {
        selectedDest = place
        searchQuery = place.shortName
        searchResults = emptyList()
        routeError = null
        isRouting = true
        previewCarPoint = null
        focusManager.clearFocus()
        onSavePlan(
            plan.copy(
                destinationName = place.shortName
            )
        )
        scope.launch {
            val origin = GeoPoint(myLat, myLon)
            val dest = GeoPoint(place.lat, place.lon)
            val route = fetchOsrmDrivingRoute(origin, dest)
            isRouting = false
            if (route != null && route.points.size >= 2) {
                activeRoute = route
                carBearing = computeBearing(route.points[0], route.points[1])
                mapViewRef?.let { mv ->
                    val box = BoundingBox.fromGeoPoints(route.points)
                    mv.post {
                        runCatching { mv.zoomToBoundingBox(box, true, 120) }
                    }
                }
            } else {
                activeRoute = RouteResult(
                    points = listOf(origin, dest),
                    distanceKm = origin.distanceToAsDouble(dest) / 1000.0,
                    durationMin = ((origin.distanceToAsDouble(dest) / 1000.0) / 0.9).roundToInt().coerceAtLeast(1)
                )
                carBearing = computeBearing(origin, dest)
            }
        }
    }

    // Refresh osmdroid overlays whenever origin, destination, route, or miniature car moves
    fun updateMapOverlays(mapView: MapView) {
        mapView.overlays.clear()
        val routePts = activeRoute?.points
        if (routePts != null && routePts.size >= 2) {
            // Soft outer golden glow line
            val glowLine = OsmPolyline(mapView).apply {
                setPoints(routePts)
                outlinePaint.color = 0x55E6C875
                outlinePaint.strokeWidth = 20f
                outlinePaint.strokeCap = Paint.Cap.ROUND
                outlinePaint.strokeJoin = Paint.Join.ROUND
            }
            mapView.overlays.add(glowLine)

            // Crisp metallic gold route line
            val mainLine = OsmPolyline(mapView).apply {
                setPoints(routePts)
                outlinePaint.color = 0xFFE6C875.toInt()
                outlinePaint.strokeWidth = 9f
                outlinePaint.strokeCap = Paint.Cap.ROUND
                outlinePaint.strokeJoin = Paint.Join.ROUND
            }
            mapView.overlays.add(mainLine)
        }

        // Destination gold teardrop pin
        selectedDest?.let { dest ->
            val destPin = OsmMarker(mapView).apply {
                position = GeoPoint(dest.lat, dest.lon)
                title = dest.shortName
                icon = createGoldPinDrawable(context, 0xFFE6C875.toInt(), 0xFF141619.toInt())
                setAnchor(OsmMarker.ANCHOR_CENTER, OsmMarker.ANCHOR_BOTTOM)
            }
            mapView.overlays.add(destPin)
        }

        // Miniature top-down XYLORYN supercar marker representing our live position on the golden route
        val carPos = previewCarPoint ?: GeoPoint(myLat, myLon)
        val carMarker = OsmMarker(mapView).apply {
            position = carPos
            title = "XYLORYN V7"
            icon = createMiniTopCarDrawable(context)
            rotation = -carBearing
            setAnchor(OsmMarker.ANCHOR_CENTER, OsmMarker.ANCHOR_CENTER)
            isFlat = true
        }
        mapView.overlays.add(carMarker)
        mapView.invalidate()
    }

    LaunchedEffect(myLat, myLon, carBearing, selectedDest, activeRoute, previewCarPoint) {
        mapViewRef?.let { updateMapOverlays(it) }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(darkBg)
            .padding(bottom = contentPadding.calculateBottomPadding())
    ) {
        // 1. Native Full-Screen Dark osmdroid Map
        AndroidView(
            modifier = Modifier.fillMaxSize(),
            factory = { ctx ->
                Configuration.getInstance().apply {
                    userAgentValue = "XylorynOwnerApp/7.0"
                    osmdroidBasePath = File(ctx.cacheDir, "osmdroid")
                    osmdroidTileCache = File(ctx.cacheDir, "osmdroid/tiles")
                }
                MapView(ctx).apply {
                    layoutParams = ViewGroup.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.MATCH_PARENT
                    )
                    setTileSource(TileSourceFactory.MAPNIK)
                    setMultiTouchControls(true)
                    overlayManager.tilesOverlay.setColorFilter(TilesOverlay.INVERT_COLORS)
                    controller.setZoom(14.5)
                    controller.setCenter(GeoPoint(myLat, myLon))
                    mapViewRef = this
                    updateMapOverlays(this)
                }
            }
        )

        // 2. Floating Real Search Bar (Nominatim) + Results Dropdown
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 14.dp, vertical = 12.dp)
                .align(Alignment.TopCenter),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(Color(0xE6181B21))
                    .border(1.dp, gold.copy(alpha = 0.42f), RoundedCornerShape(18.dp))
                    .padding(horizontal = 6.dp, vertical = 2.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = {
                        searchQuery = it
                        routeError = null
                    },
                    placeholder = {
                        Text(
                            text = if (isAr) "ابحث عن أي مكان حقيقي..." else "Search real destination...",
                            color = muted,
                            fontSize = 13.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                    keyboardActions = KeyboardActions(onSearch = { performSearch() }),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Color.Transparent,
                        unfocusedBorderColor = Color.Transparent,
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        cursorColor = gold
                    ),
                    modifier = Modifier.weight(1f)
                )

                if (isSearching) {
                    CircularProgressIndicator(
                        color = gold,
                        strokeWidth = 2.dp,
                        modifier = Modifier.size(20.dp).padding(end = 4.dp)
                    )
                } else {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = {
                            searchQuery = ""
                            searchResults = emptyList()
                            routeError = null
                        }) {
                            Icon(Icons.Rounded.Close, contentDescription = "Clear", tint = muted, modifier = Modifier.size(18.dp))
                        }
                    }
                    IconButton(onClick = { performSearch() }) {
                        Icon(Icons.Rounded.Search, contentDescription = "Search", tint = gold, modifier = Modifier.size(22.dp))
                    }
                }
            }

            if (routeError != null) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0xE62A1C1C))
                        .border(1.dp, Color(0x66EF4444), RoundedCornerShape(12.dp))
                        .padding(horizontal = 12.dp, vertical = 8.dp)
                ) {
                    Text(routeError ?: "", color = Color(0xFFFCA5A5), fontSize = 12.sp)
                }
            }

            if (searchResults.isNotEmpty()) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color(0xF2181B21))
                        .border(1.dp, gold.copy(alpha = 0.35f), RoundedCornerShape(16.dp))
                ) {
                    searchResults.forEachIndexed { idx, place ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { selectDestination(place) }
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(Icons.Rounded.LocationOn, null, tint = gold, modifier = Modifier.size(18.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = place.shortName,
                                    color = Color.White,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = place.displayName,
                                    color = muted,
                                    fontSize = 10.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                        if (idx < searchResults.lastIndex) {
                            HorizontalDivider(color = Color(0x22FFFFFF), modifier = Modifier.padding(horizontal = 12.dp))
                        }
                    }
                }
            }
        }

        // 3. Compact Side Floating Controls (Recenter GPS & AI Voice)
        Column(
            modifier = Modifier
                .align(Alignment.CenterStart)
                .padding(start = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            MapFabButton(icon = Icons.Rounded.MyLocation, tint = gold) {
                previewCarPoint = null
                mapViewRef?.controller?.animateTo(GeoPoint(myLat, myLon))
                mapViewRef?.controller?.setZoom(15.5)
            }
            MapFabButton(icon = Icons.Rounded.Mic, tint = Color.White) {
                onOpenAiVoice()
            }
        }

        // 4. Car-Only Luxury Navigation Card (NO bus, train, bike, or walk!)
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 14.dp)
                .clip(RoundedCornerShape(22.dp))
                .background(Color(0xEB181B21))
                .border(1.dp, gold.copy(alpha = 0.42f), RoundedCornerShape(22.dp))
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(gold.copy(alpha = 0.16f))
                            .border(1.dp, gold.copy(alpha = 0.55f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Rounded.DirectionsCar, null, tint = gold, modifier = Modifier.size(20.dp))
                    }
                    Column {
                        if (isRouting) {
                            Text(
                                text = if (isAr) "جارٍ حساب المسار..." else "Calculating route...",
                                color = gold,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold
                            )
                        } else if (activeRoute != null && selectedDest != null) {
                            val dist = String.format("%.1f", activeRoute!!.distanceKm)
                            Text(
                                text = "${activeRoute!!.durationMin} min • $dist km",
                                color = Color.White,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                            Text(
                                text = selectedDest!!.shortName,
                                color = gold,
                                fontSize = 11.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        } else {
                            Text(
                                text = if (isAr) "موقع XYLORYN جاهز" else "XYLORYN READY",
                                color = Color.White,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.ExtraBold,
                                letterSpacing = 0.8.sp
                            )
                            Text(
                                text = if (hasLiveGps) {
                                    String.format("%.4f, %.4f", myLat, myLon)
                                } else {
                                    if (isAr) "ابحث عن وجهتك لرسم المسار الذهبي" else "Search a destination to plot your route"
                                },
                                color = muted,
                                fontSize = 11.sp
                            )
                        }
                    }
                }

                if (selectedDest != null) {
                    IconButton(
                        onClick = {
                            selectedDest = null
                            activeRoute = null
                            previewCarPoint = null
                            searchQuery = ""
                        },
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF282C35))
                    ) {
                        Icon(Icons.Rounded.Close, null, tint = Color.White, modifier = Modifier.size(16.dp))
                    }
                }
            }

            // Car-Only Action Pills: Navigate | My Car | Share
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                CarMapActionButton(
                    icon = Icons.Rounded.Navigation,
                    label = if (isAr) "انطلاق" else "Navigate",
                    primary = true,
                    gold = gold,
                    modifier = Modifier.weight(1.2f)
                ) {
                    val dest = selectedDest
                    if (dest != null) {
                        if (!engineRunning) {
                            showPrepareCarDialog = true
                        } else {
                            val uri = Uri.parse("google.navigation:q=${dest.lat},${dest.lon}&mode=d")
                            val intent = Intent(Intent.ACTION_VIEW, uri).apply {
                                setPackage("com.google.android.apps.maps")
                            }
                            runCatching { context.startActivity(intent) }.onFailure {
                                val webUri = Uri.parse("https://www.google.com/maps/dir/?api=1&destination=${dest.lat},${dest.lon}&travelmode=driving")
                                runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, webUri)) }
                            }
                        }
                    } else {
                        performSearch()
                    }
                }

                CarMapActionButton(
                    icon = Icons.Rounded.DirectionsCar,
                    label = if (isAr) "سيارتي" else "My Car",
                    primary = false,
                    gold = gold,
                    modifier = Modifier.weight(1f)
                ) {
                    previewCarPoint = null
                    mapViewRef?.controller?.animateTo(GeoPoint(myLat, myLon))
                    mapViewRef?.controller?.setZoom(16.0)
                }

                CarMapActionButton(
                    icon = Icons.Rounded.Share,
                    label = if (isAr) "مشاركة" else "Share",
                    primary = false,
                    gold = gold,
                    modifier = Modifier.weight(1f)
                ) {
                    val tLat = selectedDest?.lat ?: myLat
                    val tLon = selectedDest?.lon ?: myLon
                    val label = selectedDest?.shortName ?: "XYLORYN V7"
                    val shareIntent = Intent(Intent.ACTION_SEND).apply {
                        type = "text/plain"
                        putExtra(Intent.EXTRA_TEXT, "$label: https://maps.google.com/?q=$tLat,$tLon")
                    }
                    runCatching { context.startActivity(Intent.createChooser(shareIntent, label)) }
                }
            }
        }

        // 5. Golden Shimmer Map Intro Overlay (shows XYLORYN V7 on open, then fades away)
        AnimatedVisibility(
            visible = showMapIntro,
            enter = fadeIn(),
            exit = fadeOut(tween(500))
        ) {
            val p = introShimmer.value
            val brush = Brush.linearGradient(
                colorStops = arrayOf(
                    0.0f to goldDark,
                    (p - 0.18f).coerceIn(0f, 1f) to gold,
                    p.coerceIn(0f, 1f) to goldBright,
                    (p + 0.18f).coerceIn(0f, 1f) to gold,
                    1.0f to goldDark
                )
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .alpha(introAlpha.value)
                    .background(Color(0xF00B0C0F)),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "XYLORYN V7",
                        style = TextStyle(
                            brush = brush,
                            fontSize = 32.sp,
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 5.sp
                        )
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = if (isAr) "نظام الملاحة الذكي" else "NAVIGATION",
                        color = gold.copy(alpha = 0.72f),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = 4.sp
                    )
                }
            }
        }
    }

    if (showPrepareCarDialog && selectedDest != null) {
        val dest = selectedDest!!
        AlertDialog(
            onDismissRequest = { showPrepareCarDialog = false },
            containerColor = Color(0xFF1A1D22),
            titleContentColor = gold,
            title = {
                Text(
                    text = if (isAr) "تحب تجهّز عربيتك؟" else "Get your car ready?",
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 18.sp
                )
            },
            text = {
                Text(
                    text = if (isAr) {
                        "ندوّر المحرك ونسخّن العربية قبل ما نبدأ التوجيه إلى ${dest.shortName}؟"
                    } else {
                        "Start the engine and warm up your XYLORYN before navigating to ${dest.shortName}?"
                    },
                    color = Color(0xFFD5DAE6),
                    fontSize = 14.sp,
                    lineHeight = 20.sp
                )
            },
            dismissButton = {
                TextButton(onClick = {
                    showPrepareCarDialog = false
                    val uri = Uri.parse("google.navigation:q=${dest.lat},${dest.lon}&mode=d")
                    val intent = Intent(Intent.ACTION_VIEW, uri).apply {
                        setPackage("com.google.android.apps.maps")
                    }
                    runCatching { context.startActivity(intent) }.onFailure {
                        val webUri = Uri.parse("https://www.google.com/maps/dir/?api=1&destination=${dest.lat},${dest.lon}&travelmode=driving")
                        runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, webUri)) }
                    }
                }) {
                    Text(
                        text = if (isAr) "انطلاق فقط" else "Navigate Only",
                        color = muted,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    showPrepareCarDialog = false
                    onPrepareCarForTrip()
                    val uri = Uri.parse("google.navigation:q=${dest.lat},${dest.lon}&mode=d")
                    val intent = Intent(Intent.ACTION_VIEW, uri).apply {
                        setPackage("com.google.android.apps.maps")
                    }
                    runCatching { context.startActivity(intent) }.onFailure {
                        val webUri = Uri.parse("https://www.google.com/maps/dir/?api=1&destination=${dest.lat},${dest.lon}&travelmode=driving")
                        runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, webUri)) }
                    }
                }) {
                    Text(
                        text = if (isAr) "أيوه، دوّر وانطلق" else "Yes, Start & Go",
                        color = goldBright,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            }
        )
    }
}

@Composable
private fun MapFabButton(
    icon: ImageVector,
    tint: Color,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .size(44.dp)
            .clip(CircleShape)
            .background(Color(0xE6181B21))
            .border(1.dp, Color(0x4DE6C875), CircleShape)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(20.dp))
    }
}

@Composable
private fun CarMapActionButton(
    icon: ImageVector,
    label: String,
    primary: Boolean,
    gold: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(if (primary) gold else Color(0xFF252932))
            .border(1.dp, if (primary) gold else Color(0x33FFFFFF), RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 10.dp, horizontal = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = if (primary) Color(0xFF141619) else Color.White,
            modifier = Modifier.size(16.dp)
        )
        Spacer(modifier = Modifier.width(5.dp))
        Text(
            text = label,
            color = if (primary) Color(0xFF141619) else Color.White,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

private suspend fun fetchNominatimPlaces(query: String): List<PlaceResult> = withContext(Dispatchers.IO) {
    runCatching {
        val encoded = URLEncoder.encode(query, "UTF-8")
        val url = URL("https://nominatim.openstreetmap.org/search?format=json&limit=5&q=$encoded")
        val conn = (url.openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            setRequestProperty("User-Agent", "XylorynOwnerApp/7.0")
            connectTimeout = 6000
            readTimeout = 6000
        }
        val body = conn.inputStream.bufferedReader().use { it.readText() }
        conn.disconnect()
        val arr = JSONArray(body)
        buildList {
            for (i in 0 until arr.length()) {
                val obj = arr.getJSONObject(i)
                val full = obj.optString("display_name")
                val shortName = full.split(",").firstOrNull()?.trim().orEmpty().ifEmpty { full }
                add(
                    PlaceResult(
                        displayName = full,
                        shortName = shortName,
                        lat = obj.optDouble("lat"),
                        lon = obj.optDouble("lon")
                    )
                )
            }
        }
    }.getOrDefault(emptyList())
}

private suspend fun fetchOsrmDrivingRoute(origin: GeoPoint, dest: GeoPoint): RouteResult? = withContext(Dispatchers.IO) {
    runCatching {
        val urlStr = "https://router.project-osrm.org/route/v1/driving/${origin.longitude},${origin.latitude};${dest.longitude},${dest.latitude}?overview=full&geometries=geojson"
        val conn = (URL(urlStr).openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            setRequestProperty("User-Agent", "XylorynOwnerApp/7.0")
            connectTimeout = 7000
            readTimeout = 7000
        }
        val body = conn.inputStream.bufferedReader().use { it.readText() }
        conn.disconnect()
        val root = JSONObject(body)
        val routes = root.optJSONArray("routes") ?: return@withContext null
        if (routes.length() == 0) return@withContext null
        val r0 = routes.getJSONObject(0)
        val distMeters = r0.optDouble("distance", 0.0)
        val durSeconds = r0.optDouble("duration", 0.0)
        val coords = r0.getJSONObject("geometry").getJSONArray("coordinates")
        val pts = buildList {
            for (i in 0 until coords.length()) {
                val pair = coords.getJSONArray(i)
                add(GeoPoint(pair.getDouble(1), pair.getDouble(0)))
            }
        }
        RouteResult(
            points = pts,
            distanceKm = distMeters / 1000.0,
            durationMin = (durSeconds / 60.0).roundToInt().coerceAtLeast(1)
        )
    }.getOrNull()
}

private fun computeBearing(from: GeoPoint, to: GeoPoint): Float {
    val lat1 = Math.toRadians(from.latitude)
    val lat2 = Math.toRadians(to.latitude)
    val dLon = Math.toRadians(to.longitude - from.longitude)
    val y = sin(dLon) * cos(lat2)
    val x = cos(lat1) * sin(lat2) - sin(lat1) * cos(lat2) * cos(dLon)
    return ((Math.toDegrees(atan2(y, x)) + 360.0) % 360.0).toFloat()
}

private fun createGoldPinDrawable(context: Context, fillHex: Int, centerHex: Int): BitmapDrawable {
    val density = context.resources.displayMetrics.density
    val w = (30f * density).toInt().coerceAtLeast(30)
    val h = (40f * density).toInt().coerceAtLeast(40)
    val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bmp)
    val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    val cx = w / 2f
    val cy = w / 2f
    val r = w * 0.42f

    paint.color = 0x55E6C875
    canvas.drawCircle(cx, cy, r * 1.15f, paint)

    paint.color = fillHex
    val path = Path().apply {
        addCircle(cx, cy, r, Path.Direction.CW)
        moveTo(cx - r * 0.72f, cy + r * 0.55f)
        lineTo(cx, h - 2f * density)
        lineTo(cx + r * 0.72f, cy + r * 0.55f)
        close()
    }
    canvas.drawPath(path, paint)

    paint.color = centerHex
    canvas.drawCircle(cx, cy, r * 0.42f, paint)
    return BitmapDrawable(context.resources, bmp)
}

private fun createMiniTopCarDrawable(context: Context): BitmapDrawable {
    val d = context.resources.displayMetrics.density
    val w = (30f * d).toInt().coerceAtLeast(30)
    val h = (48f * d).toInt().coerceAtLeast(48)
    val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bmp)
    val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    val cx = w / 2f

    // Soft golden ground halo around the miniature supercar
    paint.color = 0x55E6C875
    canvas.drawOval(RectF(cx - 12f * d, 4f * d, cx + 12f * d, h - 4f * d), paint)

    // Subtle headlight beams pointing forward (up)
    paint.color = 0x66FFF0B8
    canvas.drawOval(RectF(cx - 8f * d, 0f, cx - 2f * d, 10f * d), paint)
    canvas.drawOval(RectF(cx + 2f * d, 0f, cx + 8f * d, 10f * d), paint)

    // Sleek dark obsidian supercar body
    paint.color = 0xFF1A1D24.toInt()
    canvas.drawRoundRect(RectF(cx - 8.5f * d, 7f * d, cx + 8.5f * d, h - 7f * d), 7f * d, 7f * d, paint)

    // Metallic gold outline trim
    paint.style = Paint.Style.STROKE
    paint.strokeWidth = 1.6f * d
    paint.color = 0xFFE6C875.toInt()
    canvas.drawRoundRect(RectF(cx - 8.5f * d, 7f * d, cx + 8.5f * d, h - 7f * d), 7f * d, 7f * d, paint)
    paint.style = Paint.Style.FILL

    // Dark tinted canopy / cockpit windshield
    paint.color = 0xFF0A0C10.toInt()
    canvas.drawRoundRect(RectF(cx - 5.5f * d, 15f * d, cx + 5.5f * d, 30f * d), 4f * d, 4f * d, paint)

    // Rear red taillight bar
    paint.color = 0xFFEF4444.toInt()
    canvas.drawRect(RectF(cx - 6.5f * d, h - 9.5f * d, cx + 6.5f * d, h - 7.5f * d), paint)

    return BitmapDrawable(context.resources, bmp)
}

package com.xyloryn.owner.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import com.xyloryn.owner.R

@Composable
fun XylorynCompanyLogo(
    modifier: Modifier = Modifier,
    contentDescription: String = "XYLORYN Company Logo"
) {
    Image(
        painter = painterResource(id = R.drawable.xyloryn_company_logo),
        contentDescription = contentDescription,
        contentScale = ContentScale.Crop,
        modifier = modifier.clip(CircleShape)
    )
}

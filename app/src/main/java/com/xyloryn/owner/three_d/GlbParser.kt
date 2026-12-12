package com.xyloryn.owner.three_d

import android.content.Context
import org.json.JSONObject
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.nio.FloatBuffer
import java.nio.IntBuffer

data class GlbMaterial(
    val name: String,
    val baseColor: FloatArray,
    val metallic: Float,
    val roughness: Float,
    val emissive: FloatArray
)

data class GlbMeshPart(
    val name: String,
    val positions: FloatBuffer,
    val normals: FloatBuffer,
    val indices: IntBuffer,
    val indexCount: Int,
    val material: GlbMaterial,
    val minBounds: FloatArray,
    val maxBounds: FloatArray
)

data class GlbModel(
    val parts: List<GlbMeshPart>
)

object GlbParser {
    fun loadFromAssets(context: Context, assetPath: String): GlbModel {
        val bytes = context.assets.open(assetPath).use { it.readBytes() }
        val buffer = ByteBuffer.wrap(bytes).order(ByteOrder.LITTLE_ENDIAN)

        val magic = buffer.int
        val version = buffer.int
        buffer.int // total length
        require(magic == 0x46546C67 && version == 2) { "Invalid GLB 2.0 file" }

        var jsonText = ""
        var binChunk: ByteBuffer? = null

        while (buffer.hasRemaining()) {
            val chunkLength = buffer.int
            val chunkType = buffer.int
            val chunkStart = buffer.position()
            if (chunkType == 0x4E4F534A) { // JSON
                val jsonBytes = ByteArray(chunkLength)
                buffer.get(jsonBytes)
                jsonText = String(jsonBytes, Charsets.UTF_8)
            } else if (chunkType == 0x004E4942) { // BIN
                val binSlice = buffer.slice().order(ByteOrder.LITTLE_ENDIAN)
                binSlice.limit(chunkLength)
                binChunk = binSlice
                buffer.position(chunkStart + chunkLength)
            } else {
                buffer.position(chunkStart + chunkLength)
            }
        }

        val bin = binChunk ?: error("Missing BIN chunk in GLB")
        val gltf = JSONObject(jsonText)
        val bufferViews = gltf.getJSONArray("bufferViews")
        val accessors = gltf.getJSONArray("accessors")
        val materialsJson = gltf.optJSONArray("materials")
        val meshesJson = gltf.getJSONArray("meshes")

        val materials = mutableListOf<GlbMaterial>()
        if (materialsJson != null) {
            for (i in 0 until materialsJson.length()) {
                val m = materialsJson.getJSONObject(i)
                val pbr = m.optJSONObject("pbrMetallicRoughness")
                val baseArr = pbr?.optJSONArray("baseColorFactor")
                val baseColor = if (baseArr != null) {
                    floatArrayOf(
                        baseArr.optDouble(0, 0.5).toFloat(),
                        baseArr.optDouble(1, 0.5).toFloat(),
                        baseArr.optDouble(2, 0.5).toFloat(),
                        baseArr.optDouble(3, 1.0).toFloat()
                    )
                } else {
                    floatArrayOf(0.5f, 0.5f, 0.5f, 1.0f)
                }
                val emArr = m.optJSONArray("emissiveFactor")
                val emissive = if (emArr != null) {
                    floatArrayOf(
                        emArr.optDouble(0, 0.0).toFloat(),
                        emArr.optDouble(1, 0.0).toFloat(),
                        emArr.optDouble(2, 0.0).toFloat()
                    )
                } else {
                    floatArrayOf(0f, 0f, 0f)
                }
                materials.add(
                    GlbMaterial(
                        name = m.optString("name", "Material_$i"),
                        baseColor = baseColor,
                        metallic = pbr?.optDouble("metallicFactor", 0.5)?.toFloat() ?: 0.5f,
                        roughness = pbr?.optDouble("roughnessFactor", 0.5)?.toFloat() ?: 0.5f,
                        emissive = emissive
                    )
                )
            }
        }

        fun readFloatVec3(accessorIdx: Int): Pair<FloatBuffer, Pair<FloatArray, FloatArray>> {
            val acc = accessors.getJSONObject(accessorIdx)
            val bv = bufferViews.getJSONObject(acc.getInt("bufferView"))
            val offset = bv.optInt("byteOffset", 0) + acc.optInt("byteOffset", 0)
            val count = acc.getInt("count")
            val floats = FloatArray(count * 3)
            val dup = bin.duplicate().order(ByteOrder.LITTLE_ENDIAN)
            dup.position(offset)
            for (i in floats.indices) {
                floats[i] = dup.float
            }
            val minArr = acc.optJSONArray("min")
            val maxArr = acc.optJSONArray("max")
            val minB = if (minArr != null) {
                floatArrayOf(minArr.getDouble(0).toFloat(), minArr.getDouble(1).toFloat(), minArr.getDouble(2).toFloat())
            } else floatArrayOf(0f, 0f, 0f)
            val maxB = if (maxArr != null) {
                floatArrayOf(maxArr.getDouble(0).toFloat(), maxArr.getDouble(1).toFloat(), maxArr.getDouble(2).toFloat())
            } else floatArrayOf(0f, 0f, 0f)

            val fb = ByteBuffer.allocateDirect(floats.size * 4)
                .order(ByteOrder.nativeOrder())
                .asFloatBuffer()
            fb.put(floats).position(0)
            return fb to (minB to maxB)
        }

        fun readIndices(accessorIdx: Int): Pair<IntBuffer, Int> {
            val acc = accessors.getJSONObject(accessorIdx)
            val bv = bufferViews.getJSONObject(acc.getInt("bufferView"))
            val offset = bv.optInt("byteOffset", 0) + acc.optInt("byteOffset", 0)
            val count = acc.getInt("count")
            val compType = acc.getInt("componentType")
            val ints = IntArray(count)
            val dup = bin.duplicate().order(ByteOrder.LITTLE_ENDIAN)
            dup.position(offset)
            for (i in 0 until count) {
                ints[i] = when (compType) {
                    5125 -> dup.int // UNSIGNED_INT
                    5123 -> dup.short.toInt() and 0xFFFF // UNSIGNED_SHORT
                    5121 -> dup.get().toInt() and 0xFF // UNSIGNED_BYTE
                    else -> dup.int
                }
            }
            val ib = ByteBuffer.allocateDirect(ints.size * 4)
                .order(ByteOrder.nativeOrder())
                .asIntBuffer()
            ib.put(ints).position(0)
            return ib to count
        }

        val parts = mutableListOf<GlbMeshPart>()
        for (i in 0 until meshesJson.length()) {
            val mesh = meshesJson.getJSONObject(i)
            val meshName = mesh.optString("name", "Mesh_$i")
            val prims = mesh.getJSONArray("primitives")
            for (p in 0 until prims.length()) {
                val prim = prims.getJSONObject(p)
                val attrs = prim.getJSONObject("attributes")
                val posIdx = attrs.getInt("POSITION")
                val normIdx = attrs.optInt("NORMAL", -1)
                val indIdx = prim.getInt("indices")
                val matIdx = prim.optInt("material", 0)

                val (posBuf, bounds) = readFloatVec3(posIdx)
                val normBuf = if (normIdx >= 0) readFloatVec3(normIdx).first else posBuf
                val (indBuf, count) = readIndices(indIdx)
                val mat = materials.getOrElse(matIdx) {
                    GlbMaterial("Default", floatArrayOf(0.5f, 0.5f, 0.5f, 1f), 0.5f, 0.5f, floatArrayOf(0f, 0f, 0f))
                }

                parts.add(
                    GlbMeshPart(
                        name = meshName,
                        positions = posBuf,
                        normals = normBuf,
                        indices = indBuf,
                        indexCount = count,
                        material = mat,
                        minBounds = bounds.first,
                        maxBounds = bounds.second
                    )
                )
            }
        }
        return GlbModel(parts)
    }
}

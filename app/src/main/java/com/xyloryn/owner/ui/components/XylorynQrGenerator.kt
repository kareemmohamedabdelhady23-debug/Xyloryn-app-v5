package com.xyloryn.owner.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

/**
 * Pure-Kotlin Version 3 (29x29) QR Code generator (Byte mode, Error Correction L)
 * producing a real scannable QR matrix with zero external dependencies.
 */
object XylorynQrGenerator {
    private const val SIZE = 29
    private const val DATA_BYTES = 55
    private const val EC_BYTES = 15

    private val gfExp = IntArray(512)
    private val gfLog = IntArray(256)

    init {
        var x = 1
        for (i in 0 until 255) {
            gfExp[i] = x
            gfLog[x] = i
            x = x shl 1
            if (x and 0x100 != 0) x = x xor 0x11d
        }
        for (i in 255 until 512) {
            gfExp[i] = gfExp[i - 255]
        }
    }

    private fun gfMul(a: Int, b: Int): Int {
        if (a == 0 || b == 0) return 0
        return gfExp[gfLog[a] + gfLog[b]]
    }

    private fun rsGeneratorPoly(degree: Int): IntArray {
        var poly = intArrayOf(1)
        for (i in 0 until degree) {
            val next = IntArray(poly.size + 1)
            val factor = gfExp[i]
            for (j in poly.indices) {
                next[j] = next[j] xor poly[j]
                next[j + 1] = next[j + 1] xor gfMul(poly[j], factor)
            }
            poly = next
        }
        return poly
    }

    private fun computeEcc(data: IntArray, ecLen: Int): IntArray {
        val gen = rsGeneratorPoly(ecLen)
        val res = IntArray(data.size + ecLen)
        data.copyInto(res)
        for (i in data.indices) {
            val coef = res[i]
            if (coef != 0) {
                for (j in 1 until gen.size) {
                    res[i + j] = res[i + j] xor gfMul(gen[j], coef)
                }
            }
        }
        return res.copyOfRange(data.size, res.size)
    }

    fun generateMatrix(text: String): Array<BooleanArray> {
        val bytes = text.toByteArray(Charsets.UTF_8).take(52)
        val bits = ArrayList<Int>(DATA_BYTES * 8)
        fun pushBits(value: Int, count: Int) {
            for (b in count - 1 downTo 0) bits.add((value shr b) and 1)
        }
        pushBits(0b0100, 4) // Byte mode
        pushBits(bytes.size, 8)
        bytes.forEach { pushBits(it.toInt() and 0xFF, 8) }
        val maxBits = DATA_BYTES * 8
        val term = minOf(4, maxBits - bits.size)
        repeat(term) { bits.add(0) }
        while (bits.size % 8 != 0) bits.add(0)
        var padByte = 0xEC
        while (bits.size < maxBits) {
            pushBits(padByte, 8)
            padByte = if (padByte == 0xEC) 0x11 else 0xEC
        }

        val dataCodewords = IntArray(DATA_BYTES) { idx ->
            var v = 0
            for (b in 0 until 8) v = (v shl 1) or bits[idx * 8 + b]
            v
        }
        val ecCodewords = computeEcc(dataCodewords, EC_BYTES)
        val allCodewords = dataCodewords + ecCodewords

        val matrix = Array(SIZE) { BooleanArray(SIZE) }
        val reserved = Array(SIZE) { BooleanArray(SIZE) }

        fun placeFinder(r: Int, c: Int) {
            for (dr in -1..7) {
                for (dc in -1..7) {
                    val rr = r + dr
                    val cc = c + dc
                    if (rr !in 0 until SIZE || cc !in 0 until SIZE) continue
                    reserved[rr][cc] = true
                    val isBorder = dr == -1 || dr == 7 || dc == -1 || dc == 7
                    val inBox = !isBorder && (dr == 0 || dr == 6 || dc == 0 || dc == 6 || (dr in 2..4 && dc in 2..4))
                    matrix[rr][cc] = inBox
                }
            }
        }
        placeFinder(0, 0)
        placeFinder(0, SIZE - 7)
        placeFinder(SIZE - 7, 0)

        // Alignment pattern at (22, 22) for Version 3
        for (dr in -2..2) {
            for (dc in -2..2) {
                val rr = 22 + dr
                val cc = 22 + dc
                reserved[rr][cc] = true
                matrix[rr][cc] = (dr == -2 || dr == 2 || dc == -2 || dc == 2 || (dr == 0 && dc == 0))
            }
        }

        // Timing patterns
        for (i in 8 until SIZE - 8) {
            reserved[6][i] = true
            reserved[i][6] = true
            val v = (i % 2 == 0)
            matrix[6][i] = v
            matrix[i][6] = v
        }

        // Dark module & format info reservation
        reserved[4 * 3 + 9][8] = true
        matrix[4 * 3 + 9][8] = true
        for (i in 0..8) {
            if (i != 6) {
                reserved[8][i] = true
                reserved[i][8] = true
            }
        }
        for (i in 0..7) {
            reserved[8][SIZE - 1 - i] = true
            reserved[SIZE - 1 - i][8] = true
        }

        // Place data bits zig-zag
        val allBits = IntArray(allCodewords.size * 8)
        for (i in allCodewords.indices) {
            for (b in 0 until 8) {
                allBits[i * 8 + b] = (allCodewords[i] shr (7 - b)) and 1
            }
        }
        var bitIdx = 0
        var up = true
        var col = SIZE - 1
        while (col > 0) {
            if (col == 6) col--
            for (step in 0 until SIZE) {
                val row = if (up) SIZE - 1 - step else step
                for (dc in 0..1) {
                    val c = col - dc
                    if (!reserved[row][c]) {
                        val bit = if (bitIdx < allBits.size) allBits[bitIdx++] else 0
                        val masked = if ((row + c) % 2 == 0) bit xor 1 else bit
                        matrix[row][c] = masked == 1
                    }
                }
            }
            up = !up
            col -= 2
        }

        // Format info for EC Level L (01) + Mask 0 (000) -> 0b111011111000100
        val fmt = 0b111011111000100
        for (i in 0..5) {
            val bit = ((fmt shr (14 - i)) and 1) == 1
            matrix[8][i] = bit
            matrix[SIZE - 1 - i][8] = bit
        }
        matrix[8][7] = ((fmt shr 8) and 1) == 1
        matrix[8][8] = ((fmt shr 7) and 1) == 1
        matrix[7][8] = ((fmt shr 6) and 1) == 1
        matrix[SIZE - 7][8] = ((fmt shr 8) and 1) == 1
        for (i in 0..5) {
            val bit = ((fmt shr (5 - i)) and 1) == 1
            matrix[5 - i][8] = bit
            matrix[8][SIZE - 6 + i] = bit
        }
        matrix[8][SIZE - 7] = ((fmt shr 7) and 1) == 1
        matrix[8][SIZE - 8] = ((fmt shr 6) and 1) == 1

        return matrix
    }
}

@Composable
fun XylorynQrCodeView(
    payload: String,
    moduleColor: Color,
    backgroundColor: Color,
    modifier: Modifier = Modifier
) {
    val matrix = remember(payload) { XylorynQrGenerator.generateMatrix(payload) }
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(backgroundColor)
            .padding(6.dp)
    ) {
        Canvas(modifier = Modifier.matchParentSize()) {
            val n = matrix.size
            val cell = size.width / n
            for (r in 0 until n) {
                for (c in 0 until n) {
                    if (matrix[r][c]) {
                        drawRect(
                            color = moduleColor,
                            topLeft = Offset(c * cell, r * cell),
                            size = Size(cell + 0.5f, cell + 0.5f)
                        )
                    }
                }
            }
        }
    }
}

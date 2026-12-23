package com.example.campuspass.ui.tickets

import com.google.zxing.BinaryBitmap
import com.google.zxing.RGBLuminanceSource
import com.google.zxing.common.BitMatrix
import com.google.zxing.common.HybridBinarizer
import com.google.zxing.qrcode.QRCodeReader
import org.junit.Assert.assertEquals
import org.junit.Test

class QrCodeTest {

    @Test
    fun qrDecodesBackToExactlyTheTicketCode() {
        val code = "A1B2C3D4E5F60718"
        val matrix = encodeQr(code, sizePx = 264)

        assertEquals(264, matrix.width)
        assertEquals(264, matrix.height)
        assertEquals(code, decode(matrix))
    }

    /** Reads the matrix back with ZXing's own decoder, like a scanner at the gate would. */
    private fun decode(matrix: BitMatrix): String {
        val pixels = IntArray(matrix.width * matrix.height) { i ->
            if (matrix.get(i % matrix.width, i / matrix.width)) 0xFF000000.toInt() else 0xFFFFFFFF.toInt()
        }
        val source = RGBLuminanceSource(matrix.width, matrix.height, pixels)
        return QRCodeReader().decode(BinaryBitmap(HybridBinarizer(source))).text
    }
}

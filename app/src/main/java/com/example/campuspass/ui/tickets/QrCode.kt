package com.example.campuspass.ui.tickets

import android.graphics.Bitmap
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import com.example.campuspass.R
import com.example.campuspass.ui.login.AuthColors
import com.google.zxing.BarcodeFormat
import com.google.zxing.EncodeHintType
import com.google.zxing.common.BitMatrix
import com.google.zxing.qrcode.QRCodeWriter
import com.google.zxing.qrcode.decoder.ErrorCorrectionLevel

/**
 * Step 3a: text -> BitMatrix (a grid of true/false "modules"). Pure ZXing, no Android,
 * so it can be unit-tested on the JVM.
 *
 * - Error correction M: still scans with ~15% of the code damaged or glared.
 * - Margin 1: the white card around it already gives scanners their quiet zone.
 */
fun encodeQr(content: String, sizePx: Int): BitMatrix =
    QRCodeWriter().encode(
        content,
        BarcodeFormat.QR_CODE,
        sizePx,
        sizePx,
        mapOf(
            EncodeHintType.ERROR_CORRECTION to ErrorCorrectionLevel.M,
            EncodeHintType.MARGIN to 1,
            EncodeHintType.CHARACTER_SET to "UTF-8",
        ),
    )

/**
 * Step 3b: BitMatrix -> Android Bitmap. Builds one IntArray and writes it with a single
 * setPixels() call, far faster than ~70,000 separate setPixel() calls.
 */
fun BitMatrix.toBitmap(darkColor: Int, lightColor: Int): Bitmap {
    val pixels = IntArray(width * height)
    for (y in 0 until height) {
        val row = y * width
        for (x in 0 until width) {
            pixels[row + x] = if (get(x, y)) darkColor else lightColor
        }
    }
    return Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888).apply {
        setPixels(pixels, 0, width, 0, 0, width, height)
    }
}

/** The whole pipeline: ticket code -> BitMatrix -> Bitmap -> Compose ImageBitmap. */
fun qrImageBitmap(content: String, sizePx: Int, dark: Color, light: Color): ImageBitmap =
    encodeQr(content, sizePx).toBitmap(dark.toArgb(), light.toArgb()).asImageBitmap()

/**
 * Step 4: the QR code in the card. The QR contains ONLY the ticket code (no name, no event),
 * so a photo of it reveals nothing; the gate looks the code up on the server.
 *
 * remember(code, sizePx) builds the bitmap once per code. Recompositions (state changes,
 * brightness, etc.) reuse it; only a different code or screen density builds a new one.
 */
@Composable
fun TicketQrCode(code: String, size: Dp = QrSize) {
    val sizePx = with(LocalDensity.current) { size.roundToPx() }
    val qr = remember(code, sizePx) {
        qrImageBitmap(code, sizePx, dark = AuthColors.Ink, light = Color.White)
    }
    Image(
        bitmap = qr,
        contentDescription = stringResource(R.string.ticket_qr_description),
        // Drawn at its exact pixel size; no smoothing, so the module edges stay crisp.
        filterQuality = FilterQuality.None,
        modifier = Modifier.size(size),
    )
}

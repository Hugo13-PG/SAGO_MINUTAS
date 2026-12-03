package com.sago.minutas.minutas.ui.detail

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test

/**
 * Regresion del bug de A2: Android enviaba el comodin de tipo y el backend respondia
 * `415 UNSUPPORTED_MEDIA_TYPE` porque solo acepta MIME raster exactos.
 */
class MimeFotoTest {

    private val png = byteArrayOf(0x89.toByte(), 0x50, 0x4E, 0x47, 0x0D, 0x0A, 0x1A, 0x0A)
    private val jpeg = byteArrayOf(0xFF.toByte(), 0xD8.toByte(), 0xFF.toByte(), 0xE0.toByte())
    private val gif = "GIF89a".toByteArray()
    private val webp = "RIFF".toByteArray() + ByteArray(4) + "WEBP".toByteArray()
    private val bmp = "BM".toByteArray() + ByteArray(10)

    @Test
    fun mime_del_proveedor_se_usa_tal_cual() {
        assertEquals("image/png" to "png", mimeDeFoto("image/png", ByteArray(0)))
        assertEquals("image/jpg" to "jpg", mimeDeFoto("image/jpg", ByteArray(0)))
        assertEquals("image/heic" to "heic", mimeDeFoto("IMAGE/HEIC", ByteArray(0)))
    }

    @Test
    fun comodin_del_proveedor_cae_a_la_firma() {
        assertEquals("image/png" to "png", mimeDeFoto("image/*", png))
    }

    @Test
    fun sin_mime_del_proveedor_detecta_la_firma() {
        assertEquals("image/png" to "png", mimeDeFoto(null, png))
        assertEquals("image/jpeg" to "jpg", mimeDeFoto(null, jpeg))
        assertEquals("image/gif" to "gif", mimeDeFoto("", gif))
        assertEquals("image/webp" to "webp", mimeDeFoto("image/*", webp))
        assertEquals("image/bmp" to "bmp", mimeDeFoto(null, bmp))
    }

    @Test
    fun el_resultado_nunca_es_un_comodin() {
        val casos = listOf("image/*", "IMAGE/*", "*/*", null, "")
        for (caso in casos) {
            val (mime, extension) = mimeDeFoto(caso, png)
            assertFalse("MIME comodin con proveedor '$caso': $mime", mime.contains("*"))
            assertFalse(extension.contains("*"))
        }
    }

    @Test
    fun bytes_desconocidos_caen_a_jpeg() {
        assertEquals("image/jpeg" to "jpg", mimeDeFoto(null, byteArrayOf(1, 2, 3)))
    }
}

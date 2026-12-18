package com.victorious.akbaracademy.location

import java.io.DataInputStream
import java.io.InputStream
import java.util.zip.GZIPInputStream

data class UsZipPlace internal constructor(val zip: String, val latitude: Double, val longitude: Double)

internal class UsZipIndex private constructor(
    private val codes: IntArray,
    private val latitude: IntArray,
    private val longitude: IntArray,
) {
    fun find(zip: String): UsZipPlace? {
        if (zip.length != 5 || zip.any { it !in '0'..'9' }) return null
        val i = codes.binarySearch(zip.toInt())
        if (i < 0) return null
        return UsZipPlace(zip, latitude[i] / 1_000_000.0, longitude[i] / 1_000_000.0)
    }

    companion object {
        const val ASSET = "location/us-zcta-2025.bin.gz"

        fun load(input: InputStream): UsZipIndex = DataInputStream(GZIPInputStream(input).buffered()).use { data ->
            val count = data.readInt()
            require(count == 33_791) { "Invalid US ZIP index size" }
            val codes = IntArray(count)
            val lat = IntArray(count)
            val lon = IntArray(count)
            for (i in 0 until count) {
                codes[i] = data.readInt()
                lat[i] = data.readInt()
                lon[i] = data.readInt()
                require(codes[i] in 0..99_999 && (i == 0 || codes[i] > codes[i - 1]))
                require(lat[i] in -90_000_000..90_000_000 && lon[i] in -180_000_000..180_000_000)
            }
            require(data.read() == -1)
            UsZipIndex(codes, lat, lon)
        }
    }
}

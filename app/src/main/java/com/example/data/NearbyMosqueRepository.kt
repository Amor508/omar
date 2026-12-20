package com.example.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.FormBody
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.util.concurrent.TimeUnit
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.pow
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.sqrt

data class NearbyMosqueResult(
    val id: String,
    val nameAr: String,
    val nameEn: String,
    val addressAr: String,
    val addressEn: String,
    val latitude: Double,
    val longitude: Double,
    val distanceKm: Float,
    val bearingDegrees: Float,
    val isLiveResult: Boolean = true
) {
    val walkingMinutes: Int
        get() = ((distanceKm / 4.8f) * 60f).roundToInt().coerceAtLeast(1)

    fun directionLabel(isArabic: Boolean): String {
        val dirsAr = listOf("شمال", "شمال شرق", "شرق", "جنوب شرق", "جنوب", "جنوب غرب", "غرب", "شمال غرب")
        val dirsEn = listOf("N", "NE", "E", "SE", "S", "SW", "W", "NW")
        val normalized = ((bearingDegrees % 360f) + 360f) % 360f
        val idx = (((normalized + 22.5f) / 45f).toInt()) % 8
        return if (isArabic) dirsAr[idx] else dirsEn[idx]
    }
}

sealed class MosqueFetchState {
    data object Loading : MosqueFetchState()
    data class Success(val mosques: List<NearbyMosqueResult>, val isOfflineFallback: Boolean = false) : MosqueFetchState()
    data class Error(val messageAr: String, val messageEn: String, val fallback: List<NearbyMosqueResult>) : MosqueFetchState()
}

object NearbyMosqueRepository {

    private val client = OkHttpClient.Builder()
        .connectTimeout(10, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .build()

    private val overpassEndpoints = listOf(
        "https://overpass-api.de/api/interpreter",
        "https://overpass.kumi.systems/api/interpreter"
    )

    suspend fun fetchNearbyMosques(
        latitude: Double,
        longitude: Double,
        radiusMeters: Int = 5000
    ): MosqueFetchState = withContext(Dispatchers.IO) {
        val safeRadius = radiusMeters.coerceIn(1000, 15000)
        val query = """
            [out:json][timeout:12];
            (
              node["amenity"="place_of_worship"]["religion"="muslim"](around:$safeRadius,$latitude,$longitude);
              way["amenity"="place_of_worship"]["religion"="muslim"](around:$safeRadius,$latitude,$longitude);
              relation["amenity"="place_of_worship"]["religion"="muslim"](around:$safeRadius,$latitude,$longitude);
            );
            out center 60;
        """.trimIndent()

        for (endpoint in overpassEndpoints) {
            try {
                val formBody = FormBody.Builder()
                    .add("data", query)
                    .build()

                val request = Request.Builder()
                    .url(endpoint)
                    .header("User-Agent", "OmarPrayerApp/1.8 (Android Islamic Companion)")
                    .post(formBody)
                    .build()

                client.newCall(request).execute().use { response ->
                    if (!response.isSuccessful) return@use
                    val bodyStr = response.body?.string() ?: return@use
                    val parsed = parseOverpassJson(bodyStr, latitude, longitude)
                    if (parsed.isNotEmpty()) {
                        return@withContext MosqueFetchState.Success(parsed, isOfflineFallback = false)
                    }
                }
            } catch (_: Exception) {
                // Try next mirror
            }
        }

        val fallback = buildFallbackMosques(latitude, longitude)
        MosqueFetchState.Error(
            messageAr = "تعذر الاتصال بخدمة الخرائط الحية الآن. يمكنك إعادة المحاولة أو فتح خرائط جوجل مباشرة.",
            messageEn = "Could not reach live map service right now. Retry or open Google Maps directly.",
            fallback = fallback
        )
    }

    private fun parseOverpassJson(
        jsonString: String,
        userLat: Double,
        userLng: Double
    ): List<NearbyMosqueResult> {
        val root = JSONObject(jsonString)
        val elements = root.optJSONArray("elements") ?: return emptyList()
        val seenKeys = HashSet<String>()
        val results = mutableListOf<NearbyMosqueResult>()

        for (i in 0 until elements.length()) {
            val el = elements.optJSONObject(i) ?: continue
            val tags = el.optJSONObject("tags") ?: continue

            val lat = when {
                el.has("lat") -> el.optDouble("lat", Double.NaN)
                el.has("center") -> el.optJSONObject("center")?.optDouble("lat", Double.NaN) ?: Double.NaN
                else -> Double.NaN
            }
            val lng = when {
                el.has("lon") -> el.optDouble("lon", Double.NaN)
                el.has("center") -> el.optJSONObject("center")?.optDouble("lon", Double.NaN) ?: Double.NaN
                else -> Double.NaN
            }
            if (lat.isNaN() || lng.isNaN()) continue

            val rawNameAr = tags.optString("name:ar").ifBlank { tags.optString("name") }
            val rawNameEn = tags.optString("name:en").ifBlank { tags.optString("name") }
            val nameAr = rawNameAr.ifBlank { "مسجد قريب" }
            val nameEn = rawNameEn.ifBlank { rawNameAr.ifBlank { "Nearby Mosque" } }

            val street = tags.optString("addr:street")
            val suburb = tags.optString("addr:suburb").ifBlank { tags.optString("addr:district") }
            val city = tags.optString("addr:city")
            val addressParts = listOf(street, suburb, city).filter { it.isNotBlank() }
            val addressAr = addressParts.joinToString("، ").ifBlank { "بالقرب من موقعك الحالي" }
            val addressEn = addressParts.joinToString(", ").ifBlank { "Near your current location" }

            val distKm = computeDistanceKm(userLat, userLng, lat, lng)
            val bearing = computeBearingDegrees(userLat, userLng, lat, lng)
            val dedupKey = "${nameAr.lowercase()}_${(lat * 1000).roundToInt()}_${(lng * 1000).roundToInt()}"
            if (seenKeys.add(dedupKey)) {
                results.add(
                    NearbyMosqueResult(
                        id = "${el.optString("type")}_${el.optLong("id")}",
                        nameAr = nameAr,
                        nameEn = nameEn,
                        addressAr = addressAr,
                        addressEn = addressEn,
                        latitude = lat,
                        longitude = lng,
                        distanceKm = (distKm * 100f).roundToInt() / 100f,
                        bearingDegrees = bearing,
                        isLiveResult = true
                    )
                )
            }
        }

        return results.sortedBy { it.distanceKm }
    }

    fun computeDistanceKm(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Float {
        val r = 6371.0
        val dLat = Math.toRadians(lat2 - lat1)
        val dLon = Math.toRadians(lon2 - lon1)
        val a = sin(dLat / 2).pow(2.0) +
            cos(Math.toRadians(lat1)) * cos(Math.toRadians(lat2)) * sin(dLon / 2).pow(2.0)
        val c = 2 * atan2(sqrt(a), sqrt((1.0 - a).coerceAtLeast(0.0)))
        return (r * c).toFloat()
    }

    fun computeBearingDegrees(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Float {
        val phi1 = Math.toRadians(lat1)
        val phi2 = Math.toRadians(lat2)
        val dLon = Math.toRadians(lon2 - lon1)
        val y = sin(dLon) * cos(phi2)
        val x = cos(phi1) * sin(phi2) - sin(phi1) * cos(phi2) * cos(dLon)
        return ((Math.toDegrees(atan2(y, x)) + 360.0) % 360.0).toFloat()
    }

    private fun buildFallbackMosques(userLat: Double, userLng: Double): List<NearbyMosqueResult> {
        val seeds = listOf(
            Triple("المسجد الحرام", "Masjid al-Haram", Pair(21.4225, 39.8262)),
            Triple("المسجد النبوي الشريف", "Al-Masjid an-Nabawi", Pair(24.4672, 39.6111)),
            Triple("الجامع الأزهر الشريف", "Al-Azhar Mosque", Pair(30.0457, 31.2627)),
            Triple("مسجد الإمام الحسين", "Al-Hussein Mosque", Pair(30.0477, 31.2630)),
            Triple("مسجد عمرو بن العاص", "Amr ibn al-Aas Mosque", Pair(30.0102, 31.2331)),
            Triple("مسجد مصطفى محمود", "Mustafa Mahmoud Mosque", Pair(30.0566, 31.2039))
        )
        return seeds.mapIndexed { idx, (ar, en, coords) ->
            val dist = computeDistanceKm(userLat, userLng, coords.first, coords.second)
            NearbyMosqueResult(
                id = "fallback_$idx",
                nameAr = ar,
                nameEn = en,
                addressAr = "مرجع محفوظ (وضع عدم الاتصال)",
                addressEn = "Saved landmark (Offline mode)",
                latitude = coords.first,
                longitude = coords.second,
                distanceKm = (dist * 10f).roundToInt() / 10f,
                bearingDegrees = computeBearingDegrees(userLat, userLng, coords.first, coords.second),
                isLiveResult = false
            )
        }.sortedBy { it.distanceKm }
    }
}

package com.example.data.remote

import com.example.data.model.BahawalpurGeo
import com.example.data.model.PoliceJurisdictionResult
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.FormBody
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject

private data class OsmStationHit(
    val name: String,
    val distanceKm: Double,
    val phone: String?
)

class PoliceJurisdictionService(private val client: OkHttpClient) {

    suspend fun resolveForLocation(lat: Double, lon: Double): PoliceJurisdictionResult =
        withContext(Dispatchers.IO) {
            var detectedArea = BahawalpurGeo.nearestAreaName(lat, lon)
            var nominatimAddress: String? = null
            var onlineSuccess = false
            val osmHits = mutableListOf<OsmStationHit>()

            // 1. Reverse geocode pinned coordinates via Nominatim
            try {
                val nomReq = Request.Builder()
                    .url("https://nominatim.openstreetmap.org/reverse?format=json&lat=$lat&lon=$lon&zoom=16&addressdetails=1")
                    .header("User-Agent", "BwpSaafSheharUniversityDemo/1.0")
                    .get()
                    .build()
                client.newCall(nomReq).execute().use { resp ->
                    if (resp.isSuccessful) {
                        val body = resp.body?.string()
                        if (!body.isNullOrBlank()) {
                            val json = JSONObject(body)
                            val addr = json.optJSONObject("address")
                            val sub = addr?.optString("suburb")?.takeIf { it.isNotBlank() }
                                ?: addr?.optString("neighbourhood")?.takeIf { it.isNotBlank() }
                                ?: addr?.optString("road")?.takeIf { it.isNotBlank() }
                                ?: addr?.optString("city_district")?.takeIf { it.isNotBlank() }
                            if (!sub.isNullOrBlank()) {
                                detectedArea = sub.trim()
                            }
                            nominatimAddress = json.optString("display_name").lowercase()
                            onlineSuccess = true
                        }
                    }
                }
            } catch (_: Exception) {
                // Offline or timeout fallback handled gracefully below
            }

            // 2. Query Overpass API for mapped police stations within 12 km of pin
            try {
                val query = "[out:json][timeout:10];" +
                    "(node[\"amenity\"=\"police\"](around:12000,$lat,$lon);" +
                    "way[\"amenity\"=\"police\"](around:12000,$lat,$lon););" +
                    "out center;"
                val formBody = FormBody.Builder().add("data", query).build()
                val overpassReq = Request.Builder()
                    .url("https://overpass-api.de/api/interpreter")
                    .header("User-Agent", "BwpSaafSheharUniversityDemo/1.0")
                    .post(formBody)
                    .build()
                client.newCall(overpassReq).execute().use { resp ->
                    if (resp.isSuccessful) {
                        val body = resp.body?.string()
                        if (!body.isNullOrBlank()) {
                            val json = JSONObject(body)
                            val elements = json.optJSONArray("elements")
                            if (elements != null) {
                                for (i in 0 until elements.length()) {
                                    val el = elements.optJSONObject(i) ?: continue
                                    val tags = el.optJSONObject("tags") ?: continue
                                    val rawName = tags.optString("name").trim()
                                    val center = el.optJSONObject("center")
                                    val elLat = if (el.has("lat")) el.optDouble("lat") else center?.optDouble("lat", Double.NaN) ?: Double.NaN
                                    val elLon = if (el.has("lon")) el.optDouble("lon") else center?.optDouble("lon", Double.NaN) ?: Double.NaN
                                    if (rawName.isNotEmpty() && !elLat.isNaN() && !elLon.isNaN()) {
                                        val dist = BahawalpurGeo.haversineKm(lat, lon, elLat, elLon)
                                        val phone = tags.optString("phone").takeIf { it.isNotBlank() }
                                        osmHits.add(OsmStationHit(rawName, dist, phone))
                                    }
                                }
                                if (osmHits.isNotEmpty()) {
                                    osmHits.sortBy { it.distanceKm }
                                    onlineSuccess = true
                                }
                            }
                        }
                    }
                }
            } catch (_: Exception) {
                // Fallback to local Bahawalpur station directory
            }

            // 3. Match nearest OSM station or reverse-geocoded area to Bahawalpur Police Directory
            val areaLower = "${detectedArea.lowercase()} ${nominatimAddress ?: ""}"
            val keywordMatched = BahawalpurGeo.policeStations.firstOrNull { st ->
                st.coverageKeywords.any { kw -> areaLower.contains(kw) }
            }

            val sortedStations = BahawalpurGeo.policeStations.sortedBy { st ->
                BahawalpurGeo.haversineKm(lat, lon, st.latitude, st.longitude)
            }
            val nearestDirectory = sortedStations.first()

            if (osmHits.isNotEmpty()) {
                val topHit = osmHits.first()
                val matchedDir = BahawalpurGeo.policeStations.firstOrNull { st ->
                    val hitLow = topHit.name.lowercase()
                    hitLow.contains(st.name.removePrefix("Police Station ").lowercase()) ||
                        st.coverageKeywords.any { k -> hitLow.contains(k) }
                }
                val chosen = matchedDir ?: keywordMatched ?: nearestDirectory
                val formattedHitName = if (topHit.name.contains("police", ignoreCase = true)) {
                    topHit.name
                } else {
                    "Police Station ${topHit.name}"
                }
                val options = linkedSetOf(formattedHitName)
                options.addAll(sortedStations.map { it.name })

                return@withContext PoliceJurisdictionResult(
                    stationName = matchedDir?.name ?: formattedHitName,
                    circle = chosen.circle,
                    phone = topHit.phone ?: chosen.phone,
                    detectedArea = detectedArea,
                    distanceKm = topHit.distanceKm,
                    isLiveOnlineLookup = true,
                    nearbyOptions = options.toList()
                )
            }

            val selected = keywordMatched ?: nearestDirectory
            val dist = BahawalpurGeo.haversineKm(lat, lon, selected.latitude, selected.longitude)
            PoliceJurisdictionResult(
                stationName = selected.name,
                circle = selected.circle,
                phone = selected.phone,
                detectedArea = detectedArea,
                distanceKm = dist,
                isLiveOnlineLookup = onlineSuccess,
                nearbyOptions = sortedStations.map { it.name }
            )
        }
}

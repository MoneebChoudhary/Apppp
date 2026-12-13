import 'dart:convert';
import 'package:http/http.dart' as http;
import '../models/app_models.dart';

/// Queries OpenStreetMap Overpass API (`amenity=police`) and Nominatim reverse geocoding
/// for the pinned coordinates, then matches against the Bahawalpur Thana directory
/// with official phone numbers and transparent fallback when offline.
class PoliceJurisdictionService {
  static Future<PoliceJurisdictionResult> resolveForLocation(double lat, double lon) async {
    String detectedArea = BahawalpurGeo.nearestAreaName(lat, lon);
    String? nominatimAddress;
    bool onlineSuccess = false;
    final List<_OsmStationHit> osmHits = [];

    // 1. Reverse geocode pinned coordinates via Nominatim
    try {
      final nomUri = Uri.parse(
        'https://nominatim.openstreetmap.org/reverse?format=json&lat=$lat&lon=$lon&zoom=16&addressdetails=1',
      );
      final nomRes = await http
          .get(nomUri, headers: {'User-Agent': 'BwpSaafSheharUniversityDemo/1.0'})
          .timeout(const Duration(seconds: 6));
      if (nomRes.statusCode == 200) {
        final data = jsonDecode(nomRes.body) as Map<String, dynamic>;
        final addr = data['address'] as Map<String, dynamic>?;
        final sub = addr?['suburb'] ?? addr?['neighbourhood'] ?? addr?['road'] ?? addr?['city_district'];
        if (sub is String && sub.trim().isNotEmpty) {
          detectedArea = sub.trim();
        }
        nominatimAddress = (data['display_name'] as String?)?.toLowerCase();
        onlineSuccess = true;
      }
    } catch (_) {}

    // 2. Query Overpass API for real mapped police stations within 12 km of pin
    try {
      final query = '[out:json][timeout:10];'
          '(node["amenity"="police"](around:12000,$lat,$lon);'
          'way["amenity"="police"](around:12000,$lat,$lon););'
          'out center;';
      final overpassUri = Uri.parse('https://overpass-api.de/api/interpreter');
      final res = await http
          .post(
            overpassUri,
            headers: {'User-Agent': 'BwpSaafSheharUniversityDemo/1.0'},
            body: {'data': query},
          )
          .timeout(const Duration(seconds: 8));
      if (res.statusCode == 200) {
        final body = jsonDecode(res.body) as Map<String, dynamic>;
        final elements = (body['elements'] as List?) ?? [];
        for (final el in elements) {
          if (el is! Map<String, dynamic>) continue;
          final tags = (el['tags'] as Map<String, dynamic>?) ?? {};
          final rawName = (tags['name'] as String?)?.trim();
          final elLat = (el['lat'] as num?)?.toDouble() ??
              ((el['center'] as Map<String, dynamic>?)?['lat'] as num?)?.toDouble();
          final elLon = (el['lon'] as num?)?.toDouble() ??
              ((el['center'] as Map<String, dynamic>?)?['lon'] as num?)?.toDouble();
          if (rawName != null && rawName.isNotEmpty && elLat != null && elLon != null) {
            final dist = BahawalpurGeo.haversineKm(lat, lon, elLat, elLon);
            osmHits.add(_OsmStationHit(rawName, dist, tags['phone'] as String?));
          }
        }
        if (osmHits.isNotEmpty) {
          osmHits.sort((a, b) => a.distanceKm.compareTo(b.distanceKm));
          onlineSuccess = true;
        }
      }
    } catch (_) {}

    // 3. Match nearest OSM station or reverse-geocoded area to Bahawalpur Police Directory
    final areaLower = '${detectedArea.toLowerCase()} ${nominatimAddress ?? ''}';
    PoliceStationInfo? keywordMatched;
    for (final st in BahawalpurGeo.policeStations) {
      if (st.coverageKeywords.any((kw) => areaLower.contains(kw))) {
        keywordMatched = st;
        break;
      }
    }

    // Distance-sorted local Bahawalpur stations
    final sortedStations = [...BahawalpurGeo.policeStations]
      ..sort((a, b) => BahawalpurGeo.haversineKm(lat, lon, a.latitude, a.longitude)
          .compareTo(BahawalpurGeo.haversineKm(lat, lon, b.latitude, b.longitude)));
    final nearestDirectory = sortedStations.first;

    // Prefer live OSM police hit if it corresponds to a named station, enriched with directory phone/circle
    if (osmHits.isNotEmpty) {
      final topHit = osmHits.first;
      final matchedDir = BahawalpurGeo.policeStations.where((st) {
        final hitLow = topHit.name.toLowerCase();
        return hitLow.contains(st.name.replaceFirst('Police Station ', '').toLowerCase()) ||
            st.coverageKeywords.any((k) => hitLow.contains(k));
      }).firstOrNull;

      final chosen = matchedDir ?? keywordMatched ?? nearestDirectory;
      final options = <String>{
        if (topHit.name.toLowerCase().contains('police')) topHit.name else 'Police Station ${topHit.name}',
        ...sortedStations.map((s) => s.name),
      }.toList();

      return PoliceJurisdictionResult(
        stationName: matchedDir?.name ?? topHit.name,
        circle: chosen.circle,
        phone: topHit.phone ?? chosen.phone,
        detectedArea: detectedArea,
        distanceKm: topHit.distanceKm,
        isLiveOnlineLookup: true,
        nearbyOptions: options,
      );
    }

    // Fallback to keyword/zone + Haversine nearest directory station
    final selected = keywordMatched ?? nearestDirectory;
    final dist = BahawalpurGeo.haversineKm(lat, lon, selected.latitude, selected.longitude);
    return PoliceJurisdictionResult(
      stationName: selected.name,
      circle: selected.circle,
      phone: selected.phone,
      detectedArea: detectedArea,
      distanceKm: dist,
      isLiveOnlineLookup: onlineSuccess,
      nearbyOptions: sortedStations.map((s) => s.name).toList(),
    );
  }
}

class _OsmStationHit {
  final String name;
  final double distanceKm;
  final String? phone;

  _OsmStationHit(this.name, this.distanceKm, this.phone);
}

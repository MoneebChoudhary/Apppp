import 'dart:convert';
import 'package:http/http.dart' as http;
import 'package:intl/intl.dart';
import '../models/app_models.dart';

class AqiService {
  static Future<AqiSnapshot> fetchBahawalpurAqi() async {
    try {
      final aqiUri = Uri.parse(
        'https://air-quality-api.open-meteo.com/v1/air-quality'
        '?latitude=${BahawalpurGeo.centerLat}&longitude=${BahawalpurGeo.centerLon}'
        '&current=pm2_5,pm10,us_aqi,european_aqi&hourly=pm2_5,us_aqi'
        '&timezone=Asia%2FKarachi&forecast_days=1',
      );
      final weatherUri = Uri.parse(
        'https://api.open-meteo.com/v1/forecast'
        '?latitude=${BahawalpurGeo.centerLat}&longitude=${BahawalpurGeo.centerLon}'
        '&current=temperature_2m,relative_humidity_2m&timezone=Asia%2FKarachi',
      );

      final aqiRes = await http.get(aqiUri).timeout(const Duration(seconds: 7));
      final weatherRes = await http.get(weatherUri).timeout(const Duration(seconds: 7));

      if (aqiRes.statusCode != 200) throw Exception('AQI HTTP ${aqiRes.statusCode}');
      final aqiJson = jsonDecode(aqiRes.body) as Map<String, dynamic>;
      final current = (aqiJson['current'] as Map<String, dynamic>?) ?? {};
      final hourly = (aqiJson['hourly'] as Map<String, dynamic>?) ?? {};

      double temp = 25.4;
      int humidity = 44;
      if (weatherRes.statusCode == 200) {
        final wJson = jsonDecode(weatherRes.body) as Map<String, dynamic>;
        final wCur = (wJson['current'] as Map<String, dynamic>?) ?? {};
        temp = (wCur['temperature_2m'] as num?)?.toDouble() ?? temp;
        humidity = (wCur['relative_humidity_2m'] as num?)?.toInt() ?? humidity;
      }

      final usAqi = (current['us_aqi'] as num?)?.toInt() ?? 118;
      final euAqi = (current['european_aqi'] as num?)?.toInt() ?? 58;
      final pm25 = (current['pm2_5'] as num?)?.toDouble() ?? 42.5;
      final pm10 = (current['pm10'] as num?)?.toDouble() ?? 78.0;

      final times = (hourly['time'] as List?) ?? [];
      final hAqi = (hourly['us_aqi'] as List?) ?? [];
      final hPm25 = (hourly['pm2_5'] as List?) ?? [];

      final List<AqiHourlyPoint> points = [];
      for (int i = 0; i < times.length && points.length < 8; i += 3) {
        final raw = times[i].toString();
        final label = raw.contains('T') ? raw.split('T').last.substring(0, 5) : raw;
        final valAqi = (i < hAqi.length ? (hAqi[i] as num?)?.toInt() : null) ?? usAqi;
        final valPm = (i < hPm25.length ? (hPm25[i] as num?)?.toDouble() : null) ?? pm25;
        points.add(AqiHourlyPoint(label, valAqi, valPm));
      }

      final info = _classify(usAqi);
      final stamp = DateFormat('dd MMM yyyy, hh:mm a').format(DateTime.now());
      return AqiSnapshot(
        usAqi: usAqi,
        europeanAqi: euAqi,
        pm25: pm25,
        pm10: pm10,
        temperatureC: temp,
        humidityPercent: humidity,
        classification: info.$1,
        healthRecommendation: info.$2,
        lastUpdatedLabel: stamp,
        isLiveApi: true,
        hourlyPoints: points.isEmpty ? _defaultPoints() : points,
      );
    } catch (_) {
      final info = _classify(128);
      return AqiSnapshot(
        usAqi: 128,
        europeanAqi: 64,
        pm25: 46.8,
        pm10: 89.2,
        temperatureC: 24.5,
        humidityPercent: 42,
        classification: info.$1,
        healthRecommendation: info.$2,
        lastUpdatedLabel: 'Sample Baseline (Offline Fallback)',
        isLiveApi: false,
        hourlyPoints: _defaultPoints(),
      );
    }
  }

  static List<AqiHourlyPoint> _defaultPoints() => const [
        AqiHourlyPoint('00:00', 136, 49.2),
        AqiHourlyPoint('03:00', 142, 52.0),
        AqiHourlyPoint('06:00', 148, 54.5),
        AqiHourlyPoint('09:00', 132, 47.8),
        AqiHourlyPoint('12:00', 116, 41.2),
        AqiHourlyPoint('15:00', 112, 39.6),
        AqiHourlyPoint('18:00', 124, 44.5),
        AqiHourlyPoint('21:00', 131, 47.0),
      ];

  static (String, String) _classify(int usAqi) {
    if (usAqi <= 50) {
      return ('Good', 'Air quality is satisfactory for outdoor civic and athletic activities.');
    }
    if (usAqi <= 100) {
      return ('Moderate', 'Acceptable air quality; unusually sensitive individuals should reduce prolonged exertion.');
    }
    if (usAqi <= 150) {
      return (
        'Unhealthy for Sensitive Groups',
        'Children, elderly citizens, and respiratory patients should limit heavy outdoor exertion and wear masks near busy roads.'
      );
    }
    if (usAqi <= 200) {
      return ('Unhealthy', 'Everyone should reduce prolonged outdoor activity; keep windows closed during peak traffic dust hours.');
    }
    return ('Very Unhealthy', 'Avoid outdoor exertion, use N95 filtration outdoors, and monitor municipal advisories.');
  }
}

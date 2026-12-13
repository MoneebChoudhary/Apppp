import 'package:flutter/material.dart';
import 'package:provider/provider.dart';
import '../models/app_models.dart';
import '../providers/app_provider.dart';
import '../theme/app_theme.dart';
import '../widgets/common_widgets.dart';

class TransparencyStatsScreen extends StatelessWidget {
  const TransparencyStatsScreen({super.key});

  @override
  Widget build(BuildContext context) {
    final p = context.watch<AppProvider>();
    final total = p.theftReports.length;
    final verified = p.theftReports.where((t) => t.isOfficiallyVerified).length;
    final active = p.activeTheftReports;
    final recovered = p.theftReports
        .where((t) => t.status == TheftStatusStage.propertyRecovered || t.status == TheftStatusStage.caseClosed)
        .length;

    final catMap = <String, int>{};
    for (final t in p.theftReports) {
      catMap[t.category.label] = (catMap[t.category.label] ?? 0) + 1;
    }
    final catItems = catMap.entries.toList()..sort((a, b) => b.value.compareTo(a.value));

    final areaMap = <String, int>{};
    for (final t in p.theftReports) {
      areaMap[t.lastKnownArea] = (areaMap[t.lastKnownArea] ?? 0) + 1;
    }
    for (final c in p.complaints) {
      areaMap[c.areaName] = (areaMap[c.areaName] ?? 0) + 1;
    }
    final areaItems = (areaMap.entries.toList()..sort((a, b) => b.value.compareTo(a.value))).take(6).toList();

    return Scaffold(
      appBar: AppBar(title: const Text('Public Safety Statistics')),
      body: Center(
        child: ConstrainedBox(
          constraints: const BoxConstraints(maxWidth: 840),
          child: ListView(
            padding: const EdgeInsets.all(16),
            children: [
              Container(
                padding: const EdgeInsets.all(12),
                decoration: BoxDecoration(
                  color: BwpColors.amberContainer,
                  borderRadius: BorderRadius.circular(12),
                ),
                child: const Text(
                  'Demonstration Statistics: Sample dataset shown until connected to an operational municipal or police database.',
                  style: TextStyle(fontSize: 12.5, color: BwpColors.amberOnContainer),
                ),
              ),
              const SizedBox(height: 12),
              Row(
                children: [
                  _MetricBox('Submitted', '$total', BwpColors.slateSecondary),
                  const SizedBox(width: 8),
                  _MetricBox('Verified', '$verified', BwpColors.emeraldPrimary),
                  const SizedBox(width: 8),
                  _MetricBox('Active', '$active', BwpColors.amberAlert),
                  const SizedBox(width: 8),
                  _MetricBox('Recovered', '$recovered', BwpColors.emeraldPrimary),
                ],
              ),
              const SizedBox(height: 14),
              Card(
                child: Padding(
                  padding: const EdgeInsets.all(16),
                  child: Column(
                    crossAxisAlignment: CrossAxisAlignment.start,
                    children: [
                      const Text('Theft Reports by Category (Demo)', style: TextStyle(fontSize: 16, fontWeight: FontWeight.w700)),
                      const SizedBox(height: 12),
                      SimpleHorizontalBarChart(items: catItems, barColor: BwpColors.slateSecondary),
                    ],
                  ),
                ),
              ),
              const SizedBox(height: 12),
              Card(
                child: Padding(
                  padding: const EdgeInsets.all(16),
                  child: Column(
                    crossAxisAlignment: CrossAxisAlignment.start,
                    children: [
                      const Text('Activity by Bahawalpur Area (Demo)', style: TextStyle(fontSize: 16, fontWeight: FontWeight.w700)),
                      const SizedBox(height: 12),
                      SimpleHorizontalBarChart(items: areaItems, barColor: BwpColors.emeraldPrimary),
                    ],
                  ),
                ),
              ),
              const SizedBox(height: 12),
              Card(
                child: Padding(
                  padding: const EdgeInsets.all(16),
                  child: Column(
                    crossAxisAlignment: CrossAxisAlignment.start,
                    children: [
                      const Text('Monthly Stolen Property Trend (Demo)', style: TextStyle(fontSize: 16, fontWeight: FontWeight.w700)),
                      const SizedBox(height: 12),
                      SimpleTrendLineChart(
                        labels: const ['Jul', 'Aug', 'Sep', 'Oct', 'Nov', 'Dec'],
                        values: [14, 18, 15, 19, 13, total],
                        lineColor: BwpColors.crimsonEmergency,
                      ),
                    ],
                  ),
                ),
              ),
            ],
          ),
        ),
      ),
    );
  }
}

class _MetricBox extends StatelessWidget {
  final String label;
  final String val;
  final Color color;
  const _MetricBox(this.label, this.val, this.color);

  @override
  Widget build(BuildContext context) {
    return Expanded(
      child: Card(
        child: Padding(
          padding: const EdgeInsets.symmetric(vertical: 12, horizontal: 6),
          child: Column(
            children: [
              Text(val, style: TextStyle(fontSize: 20, fontWeight: FontWeight.w800, color: color)),
              Text(label, style: const TextStyle(fontSize: 11.5, color: BwpColors.civicTextSecondary)),
            ],
          ),
        ),
      ),
    );
  }
}

class AqiDashboardScreen extends StatelessWidget {
  const AqiDashboardScreen({super.key});

  @override
  Widget build(BuildContext context) {
    final p = context.watch<AppProvider>();
    final snap = p.aqiSnapshot;

    return Scaffold(
      appBar: AppBar(
        title: const Text('Bahawalpur Air Quality'),
        actions: [
          IconButton(onPressed: p.refreshAqi, icon: const Icon(Icons.refresh)),
        ],
      ),
      body: p.aqiLoading || snap == null
          ? const Center(child: CircularProgressIndicator())
          : Center(
              child: ConstrainedBox(
                constraints: const BoxConstraints(maxWidth: 760),
                child: ListView(
                  padding: const EdgeInsets.all(16),
                  children: [
                    Card(
                      child: Padding(
                        padding: const EdgeInsets.all(16),
                        child: Column(
                          crossAxisAlignment: CrossAxisAlignment.start,
                          children: [
                            StatusPill(
                              text: snap.isLiveApi ? 'LIVE OPEN-METEO API' : 'SAMPLE FALLBACK DATA (OFFLINE)',
                              containerColor: snap.isLiveApi ? BwpColors.emeraldContainer : BwpColors.amberContainer,
                              contentColor: snap.isLiveApi ? BwpColors.emeraldOnContainer : BwpColors.amberOnContainer,
                            ),
                            const SizedBox(height: 10),
                            const Text('Bahawalpur Air Quality Index', style: TextStyle(fontSize: 18, fontWeight: FontWeight.w700)),
                            Row(
                              crossAxisAlignment: CrossAxisAlignment.end,
                              children: [
                                Text(
                                  '${snap.usAqi}',
                                  style: TextStyle(
                                    fontSize: 40,
                                    fontWeight: FontWeight.w800,
                                    color: snap.usAqi <= 100 ? BwpColors.emeraldPrimary : BwpColors.amberAlert,
                                  ),
                                ),
                                const SizedBox(width: 12),
                                Expanded(
                                  child: Column(
                                    crossAxisAlignment: CrossAxisAlignment.start,
                                    children: [
                                      Text(snap.classification, style: const TextStyle(fontWeight: FontWeight.w700)),
                                      Text('US AQI • EU AQI: ${snap.europeanAqi}', style: const TextStyle(fontFamily: 'monospace', fontSize: 12)),
                                    ],
                                  ),
                                ),
                              ],
                            ),
                            const SizedBox(height: 6),
                            Text('Updated: ${snap.lastUpdatedLabel}', style: const TextStyle(fontSize: 12, color: BwpColors.civicTextSecondary)),
                          ],
                        ),
                      ),
                    ),
                    const SizedBox(height: 10),
                    Row(
                      children: [
                        Expanded(child: _AqiStatCard('PM2.5', '${snap.pm25} µg/m³', Icons.air)),
                        const SizedBox(width: 8),
                        Expanded(child: _AqiStatCard('PM10', '${snap.pm10} µg/m³', Icons.air)),
                      ],
                    ),
                    const SizedBox(height: 8),
                    Row(
                      children: [
                        Expanded(child: _AqiStatCard('Temperature', '${snap.temperatureC} °C', Icons.thermostat)),
                        const SizedBox(width: 8),
                        Expanded(child: _AqiStatCard('Humidity', '${snap.humidityPercent}%', Icons.water_drop)),
                      ],
                    ),
                    const SizedBox(height: 10),
                    Card(
                      child: Padding(
                        padding: const EdgeInsets.all(16),
                        child: Column(
                          crossAxisAlignment: CrossAxisAlignment.start,
                          children: [
                            const Text('Health Recommendation', style: TextStyle(fontSize: 16, fontWeight: FontWeight.w700)),
                            const SizedBox(height: 6),
                            Text(snap.healthRecommendation),
                          ],
                        ),
                      ),
                    ),
                    const SizedBox(height: 10),
                    Card(
                      child: Padding(
                        padding: const EdgeInsets.all(16),
                        child: Column(
                          crossAxisAlignment: CrossAxisAlignment.start,
                          children: [
                            Text(snap.isLiveApi ? '24-Hour US AQI Forecast (Open-Meteo)' : 'Sample AQI Trend (Offline)',
                                style: const TextStyle(fontSize: 16, fontWeight: FontWeight.w700)),
                            const SizedBox(height: 10),
                            SimpleTrendLineChart(
                              labels: snap.hourlyPoints.map((e) => e.hourLabel).toList(),
                              values: snap.hourlyPoints.map((e) => e.usAqi).toList(),
                              lineColor: BwpColors.amberAlert,
                            ),
                          ],
                        ),
                      ),
                    ),
                  ],
                ),
              ),
            ),
    );
  }
}

class _AqiStatCard extends StatelessWidget {
  final String label;
  final String val;
  final IconData icon;
  const _AqiStatCard(this.label, this.val, this.icon);

  @override
  Widget build(BuildContext context) {
    return Card(
      child: Padding(
        padding: const EdgeInsets.all(14),
        child: Row(
          children: [
            Icon(icon, color: BwpColors.emeraldPrimary),
            const SizedBox(width: 10),
            Column(
              crossAxisAlignment: CrossAxisAlignment.start,
              children: [
                Text(label, style: const TextStyle(fontSize: 11.5, color: BwpColors.civicTextSecondary)),
                Text(val, style: const TextStyle(fontSize: 15, fontWeight: FontWeight.w700)),
              ],
            ),
          ],
        ),
      ),
    );
  }
}

import 'package:flutter/material.dart';
import 'package:flutter_map/flutter_map.dart';
import 'package:latlong2/latlong.dart';
import 'package:provider/provider.dart';
import '../models/app_models.dart';
import '../providers/app_provider.dart';
import '../theme/app_theme.dart';
import '../widgets/common_widgets.dart';

class BahawalpurMapScreen extends StatefulWidget {
  final String initialMode;
  final void Function(String trackingId) onOpenComplaintDetail;
  final void Function(String caseId) onOpenTheftDetail;

  const BahawalpurMapScreen({
    super.key,
    required this.initialMode,
    required this.onOpenComplaintDetail,
    required this.onOpenTheftDetail,
  });

  @override
  State<BahawalpurMapScreen> createState() => _BahawalpurMapScreenState();
}

class _BahawalpurMapScreenState extends State<BahawalpurMapScreen> {
  final MapController _mapController = MapController();
  late bool _isSafetyMode;
  String _search = '';
  String _selectedArea = 'All Areas';
  int? _maxAgeDays;
  ComplaintModel? _selectedComplaint;
  PublicTheftAlert? _selectedAlert;

  @override
  void initState() {
    super.initState();
    _isSafetyMode = widget.initialMode == 'SAFETY';
  }

  @override
  Widget build(BuildContext context) {
    final p = context.watch<AppProvider>();
    final now = DateTime.now().millisecondsSinceEpoch;

    final filteredComplaints = p.complaints.where((c) {
      final areaOk = _selectedArea == 'All Areas' || c.areaName == _selectedArea;
      final dateOk = _maxAgeDays == null || (now - c.createdAt) <= _maxAgeDays! * 86400000;
      final q = _search.toLowerCase();
      final qOk = q.isEmpty ||
          c.trackingId.toLowerCase().contains(q) ||
          c.title.toLowerCase().contains(q) ||
          c.areaName.toLowerCase().contains(q);
      return areaOk && dateOk && qOk;
    }).toList();

    final filteredAlerts = p.publicAlerts.where((a) {
      final areaOk = _selectedArea == 'All Areas' || a.lastKnownArea == _selectedArea;
      final dateOk = _maxAgeDays == null || (now - a.updatedAt) <= _maxAgeDays! * 86400000;
      final q = _search.toLowerCase();
      final qOk = q.isEmpty ||
          a.caseId.toLowerCase().contains(q) ||
          a.itemTitle.toLowerCase().contains(q) ||
          a.lastKnownArea.toLowerCase().contains(q);
      return areaOk && dateOk && qOk;
    }).toList();

    return Column(
      children: [
        Container(
          color: BwpColors.civicSurface,
          padding: const EdgeInsets.fromLTRB(12, 8, 12, 10),
          child: Column(
            children: [
              SegmentedButton<bool>(
                segments: const [
                  ButtonSegment(value: false, label: Text('Civic Issues Map')),
                  ButtonSegment(value: true, label: Text('Public Safety & Theft')),
                ],
                selected: {_isSafetyMode},
                onSelectionChanged: (s) {
                  setState(() {
                    _isSafetyMode = s.first;
                    _selectedComplaint = null;
                    _selectedAlert = null;
                  });
                },
              ),
              const SizedBox(height: 8),
              TextField(
                onChanged: (v) => setState(() => _search = v),
                decoration: const InputDecoration(
                  hintText: 'Search area, category, or tracking ID',
                  prefixIcon: Icon(Icons.search),
                  isDense: true,
                ),
              ),
              const SizedBox(height: 8),
              SizedBox(
                height: 36,
                child: ListView(
                  scrollDirection: Axis.horizontal,
                  children: [
                    Padding(
                      padding: const EdgeInsets.only(right: 6),
                      child: FilterChip(
                        selected: _selectedArea == 'All Areas',
                        label: const Text('All Areas'),
                        onSelected: (_) => setState(() => _selectedArea = 'All Areas'),
                      ),
                    ),
                    ...BahawalpurGeo.areas.take(8).map((area) => Padding(
                          padding: const EdgeInsets.only(right: 6),
                          child: FilterChip(
                            selected: _selectedArea == area.name,
                            label: Text(area.name),
                            onSelected: (_) {
                              setState(() => _selectedArea = area.name);
                              _mapController.move(LatLng(area.latitude, area.longitude), 14.2);
                            },
                          ),
                        )),
                  ],
                ),
              ),
              const SizedBox(height: 6),
              SizedBox(
                height: 34,
                child: ListView(
                  scrollDirection: Axis.horizontal,
                  children: [null, 1, 3, 7].map((days) {
                    final label = days == null ? 'All Dates' : '$days Day${days > 1 ? "s" : ""}';
                    return Padding(
                      padding: const EdgeInsets.only(right: 6),
                      child: FilterChip(
                        selected: _maxAgeDays == days,
                        label: Text(label),
                        onSelected: (_) => setState(() => _maxAgeDays = days),
                      ),
                    );
                  }).toList(),
                ),
              ),
            ],
          ),
        ),
        Expanded(
          child: Stack(
            children: [
              FlutterMap(
                mapController: _mapController,
                options: const MapOptions(
                  initialCenter: LatLng(BahawalpurGeo.centerLat, BahawalpurGeo.centerLon),
                  initialZoom: 13.5,
                  minZoom: 11,
                  maxZoom: 18,
                ),
                children: [
                  TileLayer(
                    urlTemplate: 'https://tile.openstreetmap.org/{z}/{x}/{y}.png',
                    userAgentPackageName: 'com.aistudio.bwpsaafshehar.flutter',
                  ),
                  CircleLayer(
                    circles: BahawalpurGeo.areas
                        .map((a) => CircleMarker(
                              point: LatLng(a.latitude, a.longitude),
                              radius: a.approxRadiusMeters,
                              useRadiusInMeter: true,
                              color: (_isSafetyMode ? BwpColors.slateSecondary : BwpColors.emeraldPrimary).withValues(alpha: 0.08),
                              borderColor: (_isSafetyMode ? BwpColors.slateSecondary : BwpColors.emeraldPrimary).withValues(alpha: 0.32),
                              borderStrokeWidth: 1.5,
                            ))
                        .toList(),
                  ),
                  MarkerLayer(
                    markers: _isSafetyMode
                        ? filteredAlerts
                            .map((a) => Marker(
                                  point: LatLng(a.latitude, a.longitude),
                                  width: 40,
                                  height: 40,
                                  child: GestureDetector(
                                    onTap: () => setState(() {
                                      _selectedAlert = a;
                                      _selectedComplaint = null;
                                    }),
                                    child: _MapPin(
                                      color: a.status.stageNumber >= 7
                                          ? BwpColors.emeraldPrimary
                                          : a.status.stageNumber == 6
                                              ? BwpColors.amberAlert
                                              : BwpColors.crimsonEmergency,
                                      icon: Icons.security,
                                    ),
                                  ),
                                ))
                            .toList()
                        : filteredComplaints
                            .map((c) => Marker(
                                  point: LatLng(c.latitude, c.longitude),
                                  width: 40,
                                  height: 40,
                                  child: GestureDetector(
                                    onTap: () => setState(() {
                                      _selectedComplaint = c;
                                      _selectedAlert = null;
                                    }),
                                    child: _MapPin(
                                      color: c.status.isResolved
                                          ? BwpColors.emeraldPrimary
                                          : c.status.isActiveWork
                                              ? BwpColors.slateSecondary
                                              : c.status.isUnderReview
                                                  ? BwpColors.amberAlert
                                                  : BwpColors.crimsonEmergency,
                                      icon: Icons.location_on,
                                    ),
                                  ),
                                ))
                            .toList(),
                  ),
                ],
              ),

              // Coverage Disclaimer Pill
              Positioned(
                top: 10,
                left: 12,
                right: 12,
                child: Container(
                  padding: const EdgeInsets.symmetric(horizontal: 10, vertical: 6),
                  decoration: BoxDecoration(
                    color: BwpColors.civicSurface.withValues(alpha: 0.94),
                    borderRadius: BorderRadius.circular(12),
                    boxShadow: const [BoxShadow(color: Colors.black12, blurRadius: 4)],
                  ),
                  child: Text(
                    '${_isSafetyMode ? filteredAlerts.length : filteredComplaints.length} pins shown • Circles show approximate Bahawalpur zones (not official boundaries)',
                    style: const TextStyle(fontSize: 11.5, color: BwpColors.civicTextSecondary),
                    textAlign: TextAlign.center,
                  ),
                ),
              ),

              Positioned(
                top: 52,
                right: 12,
                child: FloatingActionButton.small(
                  heroTag: 'recenter_map',
                  backgroundColor: BwpColors.civicSurface,
                  onPressed: () => _mapController.move(const LatLng(BahawalpurGeo.centerLat, BahawalpurGeo.centerLon), 13.5),
                  child: const Icon(Icons.my_location, color: BwpColors.emeraldPrimary),
                ),
              ),

              if (_selectedComplaint != null)
                Positioned(
                  left: 12,
                  right: 12,
                  bottom: 12,
                  child: Card(
                    elevation: 6,
                    child: Padding(
                      padding: const EdgeInsets.all(14),
                      child: Column(
                        mainAxisSize: MainAxisSize.min,
                        crossAxisAlignment: CrossAxisAlignment.start,
                        children: [
                          Row(
                            mainAxisAlignment: MainAxisAlignment.spaceBetween,
                            children: [
                              MonoTrackingPill(_selectedComplaint!.trackingId),
                              Row(
                                children: [
                                  ComplaintStatusBadge(_selectedComplaint!.status),
                                  IconButton(
                                    onPressed: () => setState(() => _selectedComplaint = null),
                                    icon: const Icon(Icons.close, size: 18),
                                  ),
                                ],
                              ),
                            ],
                          ),
                          Text(_selectedComplaint!.title, style: const TextStyle(fontWeight: FontWeight.w700, fontSize: 15)),
                          Text(
                            '${_selectedComplaint!.category.label} • ${_selectedComplaint!.areaName} • ${_selectedComplaint!.assignedDepartment}',
                            style: const TextStyle(fontSize: 12.5, color: BwpColors.civicTextSecondary),
                          ),
                          const SizedBox(height: 10),
                          SizedBox(
                            width: double.infinity,
                            child: FilledButton(
                              onPressed: () => widget.onOpenComplaintDetail(_selectedComplaint!.trackingId),
                              child: Text('View 9-Stage Timeline (${_selectedComplaint!.progressPercent}%)'),
                            ),
                          ),
                        ],
                      ),
                    ),
                  ),
                ),

              if (_selectedAlert != null)
                Positioned(
                  left: 12,
                  right: 12,
                  bottom: 12,
                  child: Card(
                    elevation: 6,
                    child: Padding(
                      padding: const EdgeInsets.all(14),
                      child: Column(
                        mainAxisSize: MainAxisSize.min,
                        crossAxisAlignment: CrossAxisAlignment.start,
                        children: [
                          Row(
                            mainAxisAlignment: MainAxisAlignment.spaceBetween,
                            children: [
                              MonoTrackingPill(_selectedAlert!.caseId),
                              Row(
                                children: [
                                  TheftStatusBadge(_selectedAlert!.status),
                                  IconButton(
                                    onPressed: () => setState(() => _selectedAlert = null),
                                    icon: const Icon(Icons.close, size: 18),
                                  ),
                                ],
                              ),
                            ],
                          ),
                          Text(
                            'STOLEN ${_selectedAlert!.category.label.toUpperCase()}: ${_selectedAlert!.itemTitle}',
                            style: const TextStyle(fontWeight: FontWeight.w700, color: BwpColors.crimsonEmergency),
                          ),
                          Text(
                            'Last area: ${_selectedAlert!.lastKnownArea} • ${_selectedAlert!.policeStation}',
                            style: const TextStyle(fontSize: 12.5, color: BwpColors.civicTextSecondary),
                          ),
                          const SizedBox(height: 10),
                          SizedBox(
                            width: double.infinity,
                            child: FilledButton(
                              style: FilledButton.styleFrom(backgroundColor: BwpColors.slateSecondary),
                              onPressed: () => widget.onOpenTheftDetail(_selectedAlert!.caseId),
                              child: const Text('View Case & Report a Possible Sighting'),
                            ),
                          ),
                        ],
                      ),
                    ),
                  ),
                ),
            ],
          ),
        ),
      ],
    );
  }
}

class _MapPin extends StatelessWidget {
  final Color color;
  final IconData icon;
  const _MapPin({required this.color, required this.icon});

  @override
  Widget build(BuildContext context) {
    return Container(
      decoration: BoxDecoration(
        color: color,
        shape: BoxShape.circle,
        border: Border.all(color: Colors.white, width: 2.5),
        boxShadow: const [BoxShadow(color: Colors.black26, blurRadius: 4)],
      ),
      child: Icon(icon, color: Colors.white, size: 20),
    );
  }
}

class MapPinPickerDialog extends StatefulWidget {
  final double initialLat;
  final double initialLon;
  final void Function(double lat, double lon, String areaName) onConfirm;

  const MapPinPickerDialog({
    super.key,
    required this.initialLat,
    required this.initialLon,
    required this.onConfirm,
  });

  @override
  State<MapPinPickerDialog> createState() => _MapPinPickerDialogState();
}

class _MapPinPickerDialogState extends State<MapPinPickerDialog> {
  late double _lat;
  late double _lon;

  @override
  void initState() {
    super.initState();
    _lat = widget.initialLat;
    _lon = widget.initialLon;
  }

  @override
  Widget build(BuildContext context) {
    final nearest = BahawalpurGeo.nearestAreaName(_lat, _lon);
    return AlertDialog(
      title: const Text('Tap Map to Pin Exact Location'),
      content: SizedBox(
        width: 360,
        height: 320,
        child: Column(
          crossAxisAlignment: CrossAxisAlignment.start,
          children: [
            Text(
              'Nearest Zone: $nearest (${_lat.toStringAsFixed(4)}, ${_lon.toStringAsFixed(4)})',
              style: const TextStyle(fontSize: 12.5, fontWeight: FontWeight.w600, color: BwpColors.emeraldPrimary),
            ),
            const SizedBox(height: 8),
            Expanded(
              child: ClipRRect(
                borderRadius: BorderRadius.circular(12),
                child: FlutterMap(
                  options: MapOptions(
                    initialCenter: LatLng(_lat, _lon),
                    initialZoom: 14.0,
                    onTap: (_, point) {
                      setState(() {
                        _lat = point.latitude;
                        _lon = point.longitude;
                      });
                    },
                  ),
                  children: [
                    TileLayer(
                      urlTemplate: 'https://tile.openstreetmap.org/{z}/{x}/{y}.png',
                      userAgentPackageName: 'com.aistudio.bwpsaafshehar.flutter',
                    ),
                    MarkerLayer(
                      markers: [
                        Marker(
                          point: LatLng(_lat, _lon),
                          width: 38,
                          height: 38,
                          child: const _MapPin(color: BwpColors.emeraldPrimary, icon: Icons.my_location),
                        ),
                      ],
                    ),
                  ],
                ),
              ),
            ),
          ],
        ),
      ),
      actions: [
        TextButton(onPressed: () => Navigator.pop(context), child: const Text('Cancel')),
        FilledButton(
          onPressed: () {
            widget.onConfirm(_lat, _lon, nearest);
            Navigator.pop(context);
          },
          child: const Text('Use Pin'),
        ),
      ],
    );
  }
}

import 'package:flutter/material.dart';
import 'package:geolocator/geolocator.dart';
import 'package:image_picker/image_picker.dart';
import 'package:intl/intl.dart';
import 'package:provider/provider.dart';
import '../models/app_models.dart';
import '../providers/app_provider.dart';
import '../theme/app_theme.dart';
import '../widgets/common_widgets.dart';
import 'map_screen.dart';

class AlertsHubScreen extends StatefulWidget {
  final VoidCallback onOpenReportTheft;
  final void Function(String caseId) onOpenTheftDetail;

  const AlertsHubScreen({
    super.key,
    required this.onOpenReportTheft,
    required this.onOpenTheftDetail,
  });

  @override
  State<AlertsHubScreen> createState() => _AlertsHubScreenState();
}

class _AlertsHubScreenState extends State<AlertsHubScreen> {
  String _search = '';
  String _categoryFilter = 'ALL';

  @override
  Widget build(BuildContext context) {
    final p = context.watch<AppProvider>();
    final df = DateFormat('dd MMM, hh:mm a');
    final filtered = p.publicAlerts.where((a) {
      final catOk = switch (_categoryFilter) {
        'MOTORCYCLES' => a.category == TheftCategory.motorcycles,
        'CARS' => a.category == TheftCategory.cars,
        'MOBILE_PHONES' => a.category == TheftCategory.mobilePhones,
        'OTHER' => a.category != TheftCategory.motorcycles &&
            a.category != TheftCategory.cars &&
            a.category != TheftCategory.mobilePhones,
        _ => true,
      };
      final q = _search.toLowerCase();
      final qOk = q.isEmpty ||
          a.caseId.toLowerCase().contains(q) ||
          a.itemTitle.toLowerCase().contains(q) ||
          a.lastKnownArea.toLowerCase().contains(q) ||
          a.registrationNumber.toLowerCase().contains(q);
      return catOk && qOk;
    }).toList();

    return Scaffold(
      floatingActionButton: FloatingActionButton(
        onPressed: widget.onOpenReportTheft,
        backgroundColor: BwpColors.amberAlert,
        foregroundColor: Colors.white,
        child: const Icon(Icons.add_alert),
      ),
      body: Center(
        child: ConstrainedBox(
          constraints: const BoxConstraints(maxWidth: 840),
          child: ListView(
            padding: const EdgeInsets.fromLTRB(16, 12, 16, 84),
            children: [
              const SafetyWarningBanner(),
              const SizedBox(height: 10),
              const BorrowedDeviceInstructionCard(),
              const SizedBox(height: 10),
              SizedBox(
                height: 48,
                child: FilledButton.icon(
                  style: FilledButton.styleFrom(backgroundColor: BwpColors.slateSecondary),
                  onPressed: widget.onOpenReportTheft,
                  icon: const Icon(Icons.security),
                  label: const Text('Report Stolen Property (Auto Police Station Lookup)'),
                ),
              ),
              const SizedBox(height: 12),
              TextField(
                onChanged: (v) => setState(() => _search = v),
                decoration: const InputDecoration(
                  hintText: 'Search Case ID (BWP-TH-0001), plate, area, or item',
                  prefixIcon: Icon(Icons.search),
                ),
              ),
              const SizedBox(height: 8),
              SizedBox(
                height: 36,
                child: ListView(
                  scrollDirection: Axis.horizontal,
                  children: [
                    ('ALL', 'All Alerts (${p.publicAlerts.length})'),
                    ('MOTORCYCLES', 'Motorcycles'),
                    ('CARS', 'Cars'),
                    ('MOBILE_PHONES', 'Mobile Phones'),
                    ('OTHER', 'Other Property'),
                  ].map((e) => Padding(
                        padding: const EdgeInsets.only(right: 8),
                        child: FilterChip(
                          selected: _categoryFilter == e.$1,
                          label: Text(e.$2),
                          onSelected: (_) => setState(() => _categoryFilter = e.$1),
                        ),
                      )).toList(),
                ),
              ),
              const SizedBox(height: 10),
              if (filtered.isEmpty)
                const Padding(
                  padding: EdgeInsets.all(24),
                  child: Center(child: Text('No stolen property alerts match this filter.')),
                )
              else
                ...filtered.map((alert) => Card(
                      margin: const EdgeInsets.only(bottom: 12),
                      child: InkWell(
                        borderRadius: BorderRadius.circular(18),
                        onTap: () => widget.onOpenTheftDetail(alert.caseId),
                        child: Padding(
                          padding: const EdgeInsets.all(14),
                          child: Column(
                            crossAxisAlignment: CrossAxisAlignment.start,
                            children: [
                              Row(
                                mainAxisAlignment: MainAxisAlignment.spaceBetween,
                                children: [MonoTrackingPill(alert.caseId), TheftStatusBadge(alert.status)],
                              ),
                              const SizedBox(height: 8),
                              Text(
                                'STOLEN ${alert.category.label.toUpperCase()} ALERT',
                                style: const TextStyle(fontSize: 11.5, fontWeight: FontWeight.w800, color: BwpColors.crimsonEmergency),
                              ),
                              Text(alert.itemTitle, style: const TextStyle(fontSize: 16, fontWeight: FontWeight.w700)),
                              if (alert.registrationNumber.isNotEmpty || alert.color.isNotEmpty)
                                Text(
                                  [
                                    if (alert.color.isNotEmpty) 'Color: ${alert.color}',
                                    if (alert.registrationNumber.isNotEmpty) 'Reg: ${alert.registrationNumber}',
                                  ].join(' • '),
                                  style: const TextStyle(fontSize: 12.5, fontWeight: FontWeight.w600),
                                ),
                              Text(
                                'Last area: ${alert.lastKnownArea} • ${alert.policeStation}',
                                style: const TextStyle(fontSize: 12.5, color: BwpColors.civicTextSecondary),
                              ),
                              const SizedBox(height: 6),
                              Wrap(
                                spacing: 8,
                                crossAxisAlignment: WrapCrossAlignment.center,
                                children: [
                                  StatusPill(
                                    text: alert.isOfficiallyVerified ? 'Verified Demo Case' : 'Citizen Report (Unverified)',
                                    containerColor: alert.isOfficiallyVerified ? BwpColors.emeraldContainer : BwpColors.amberContainer,
                                    contentColor: alert.isOfficiallyVerified ? BwpColors.emeraldOnContainer : BwpColors.amberOnContainer,
                                  ),
                                  Text(
                                    'Updated ${df.format(DateTime.fromMillisecondsSinceEpoch(alert.updatedAt))}',
                                    style: const TextStyle(fontSize: 11.5, color: BwpColors.civicTextSecondary),
                                  ),
                                ],
                              ),
                              const SizedBox(height: 10),
                              Row(
                                children: [
                                  Expanded(
                                    child: OutlinedButton(
                                      onPressed: () => widget.onOpenTheftDetail(alert.caseId),
                                      child: const Text('Case Details'),
                                    ),
                                  ),
                                  const SizedBox(width: 8),
                                  Expanded(
                                    child: FilledButton.icon(
                                      style: FilledButton.styleFrom(backgroundColor: BwpColors.slateSecondary),
                                      onPressed: () => showReportSightingDialog(context, alert),
                                      icon: const Icon(Icons.visibility, size: 16),
                                      label: const Text('Report Sighting'),
                                    ),
                                  ),
                                ],
                              ),
                            ],
                          ),
                        ),
                      ),
                    )),
            ],
          ),
        ),
      ),
    );
  }
}

void showReportSightingDialog(BuildContext context, PublicTheftAlert alert) {
  final provider = context.read<AppProvider>();
  final areaCtrl = TextEditingController(text: alert.lastKnownArea);
  final dtCtrl = TextEditingController(text: DateFormat('dd MMM yyyy, hh:mm a').format(DateTime.now()));
  final descCtrl = TextEditingController();
  double lat = alert.latitude;
  double lon = alert.longitude;
  String? photoPath;
  String? error;

  showDialog(
    context: context,
    builder: (ctx) => StatefulBuilder(
      builder: (ctx, setState) => AlertDialog(
        title: Text('Report Sighting (${alert.caseId})'),
        content: SingleChildScrollView(
          child: Column(
            mainAxisSize: MainAxisSize.min,
            children: [
              Container(
                padding: const EdgeInsets.all(8),
                decoration: BoxDecoration(color: BwpColors.crimsonContainer, borderRadius: BorderRadius.circular(8)),
                child: const Text(
                  'Safety First: Never confront suspects. Sightings are routed exclusively to authorized police officers.',
                  style: TextStyle(fontSize: 12, color: BwpColors.crimsonOnContainer),
                ),
              ),
              const SizedBox(height: 8),
              TextField(controller: areaCtrl, decoration: const InputDecoration(labelText: 'Observed Area *')),
              const SizedBox(height: 6),
              OutlinedButton.icon(
                onPressed: () {
                  showDialog(
                    context: ctx,
                    builder: (_) => MapPinPickerDialog(
                      initialLat: lat,
                      initialLon: lon,
                      onConfirm: (nLat, nLon, nArea) => setState(() {
                        lat = nLat;
                        lon = nLon;
                        areaCtrl.text = nArea;
                      }),
                    ),
                  );
                },
                icon: const Icon(Icons.map),
                label: const Text('Pin Observed Location'),
              ),
              const SizedBox(height: 6),
              TextField(controller: dtCtrl, decoration: const InputDecoration(labelText: 'Observation Date & Time *')),
              const SizedBox(height: 6),
              TextField(controller: descCtrl, maxLines: 3, decoration: const InputDecoration(labelText: 'Description *')),
              const SizedBox(height: 6),
              OutlinedButton.icon(
                onPressed: () async {
                  final img = await ImagePicker().pickImage(source: ImageSource.gallery, imageQuality: 80);
                  if (img != null) setState(() => photoPath = img.path);
                },
                icon: const Icon(Icons.photo_camera),
                label: Text(photoPath == null ? 'Attach Safe Photo (Optional)' : 'Photo Attached'),
              ),
              if (error != null) Text(error!, style: const TextStyle(color: BwpColors.crimsonEmergency, fontSize: 12)),
            ],
          ),
        ),
        actions: [
          TextButton(onPressed: () => Navigator.pop(ctx), child: const Text('Cancel')),
          FilledButton(
            onPressed: () async {
              if (areaCtrl.text.trim().isEmpty || descCtrl.text.trim().isEmpty) {
                setState(() => error = 'Enter area and description.');
                return;
              }
              await provider.submitSighting(
                theftCaseId: alert.caseId,
                observedArea: areaCtrl.text,
                latitude: lat,
                longitude: lon,
                observedDateTime: dtCtrl.text,
                description: descCtrl.text,
                photoUri: photoPath,
              );
              if (ctx.mounted) Navigator.pop(ctx);
              if (context.mounted) {
                ScaffoldMessenger.of(context).showSnackBar(
                  const SnackBar(content: Text('Sighting sent securely to Police Safety Cell.')),
                );
              }
            },
            child: const Text('Send to Police'),
          ),
        ],
      ),
    ),
  );
}

class ReportTheftScreen extends StatefulWidget {
  final void Function(String caseId) onSubmitted;
  const ReportTheftScreen({super.key, required this.onSubmitted});

  @override
  State<ReportTheftScreen> createState() => _ReportTheftScreenState();
}

class _ReportTheftScreenState extends State<ReportTheftScreen> {
  bool _borrowedDevice = false;
  bool _cnicConfirmed = true;
  TheftCategory _category = TheftCategory.motorcycles;

  final _titleCtrl = TextEditingController();
  final _colorCtrl = TextEditingController();
  final _dateCtrl = TextEditingController(text: DateFormat('dd MMM yyyy, hh:mm a').format(DateTime.now()));
  final _landmarkCtrl = TextEditingController();
  final _descCtrl = TextEditingController();
  final _altContactCtrl = TextEditingController();
  final _evidenceCtrl = TextEditingController();
  final _witnessCtrl = TextEditingController();
  final _firCtrl = TextEditingController();
  final _marksCtrl = TextEditingController();

  // Mobile fields
  final _mBrandCtrl = TextEditingController();
  final _mModelCtrl = TextEditingController();
  final _imei1Ctrl = TextEditingController();
  final _imei2Ctrl = TextEditingController();
  final _simCtrl = TextEditingController();
  final _serialCtrl = TextEditingController();

  // Vehicle fields
  final _vTypeCtrl = TextEditingController(text: 'Motorcycle');
  final _vMakeCtrl = TextEditingController();
  final _regCtrl = TextEditingController();
  final _yearCtrl = TextEditingController();
  final _chassisCtrl = TextEditingController();
  final _engineCtrl = TextEditingController();

  String _selectedArea = BahawalpurGeo.areas.first.name;
  double _lat = BahawalpurGeo.areas.first.latitude;
  double _lon = BahawalpurGeo.areas.first.longitude;
  String _selectedPoliceStation = BahawalpurGeo.areas.first.defaultPoliceStation;
  PoliceJurisdictionResult? _jurisdiction;
  bool _loadingStation = false;
  String? _photoPath;
  String? _error;

  @override
  void initState() {
    super.initState();
    _detectPoliceStation(_lat, _lon);
  }

  Future<void> _detectPoliceStation(double lat, double lon) async {
    setState(() => _loadingStation = true);
    final res = await context.read<AppProvider>().resolvePoliceStationForPin(lat, lon);
    if (!mounted) return;
    setState(() {
      _jurisdiction = res;
      _selectedPoliceStation = res.stationName;
      _loadingStation = false;
    });
  }

  Future<void> _useGps() async {
    try {
      LocationPermission perm = await Geolocator.checkPermission();
      if (perm == LocationPermission.denied) perm = await Geolocator.requestPermission();
      if (perm == LocationPermission.denied || perm == LocationPermission.deniedForever) return;
      final pos = await Geolocator.getCurrentPosition();
      setState(() {
        _lat = pos.latitude;
        _lon = pos.longitude;
        _selectedArea = BahawalpurGeo.nearestAreaName(_lat, _lon);
      });
      await _detectPoliceStation(_lat, _lon);
    } catch (_) {}
  }

  @override
  void dispose() {
    _titleCtrl.dispose();
    _colorCtrl.dispose();
    _dateCtrl.dispose();
    _landmarkCtrl.dispose();
    _descCtrl.dispose();
    _altContactCtrl.dispose();
    _evidenceCtrl.dispose();
    _witnessCtrl.dispose();
    _firCtrl.dispose();
    _marksCtrl.dispose();
    _mBrandCtrl.dispose();
    _mModelCtrl.dispose();
    _imei1Ctrl.dispose();
    _imei2Ctrl.dispose();
    _simCtrl.dispose();
    _serialCtrl.dispose();
    _vTypeCtrl.dispose();
    _vMakeCtrl.dispose();
    _regCtrl.dispose();
    _yearCtrl.dispose();
    _chassisCtrl.dispose();
    _engineCtrl.dispose();
    super.dispose();
  }

  @override
  Widget build(BuildContext context) {
    final p = context.watch<AppProvider>();
    final user = p.currentUser!;
    final stationOptions = <String>{
      _selectedPoliceStation,
      if (_jurisdiction != null) ..._jurisdiction!.nearbyOptions,
      ...BahawalpurGeo.policeStations.map((e) => e.name),
    }.toList();

    return Scaffold(
      appBar: AppBar(title: const Text('Report Stolen Property')),
      body: Center(
        child: ConstrainedBox(
          constraints: const BoxConstraints(maxWidth: 760),
          child: ListView(
            padding: const EdgeInsets.all(16),
            children: [
              const BorrowedDeviceInstructionCard(),
              const SizedBox(height: 10),

              Card(
                child: CheckboxListTile(
                  value: _borrowedDevice,
                  onChanged: (v) => setState(() => _borrowedDevice = v ?? false),
                  title: const Text('Submitting from someone else\'s borrowed phone', style: TextStyle(fontWeight: FontWeight.w600)),
                  subtitle: Text('Report binds strictly to victim account: ${user.fullName} (${user.phoneNumber})'),
                ),
              ),
              const SizedBox(height: 8),

              Container(
                padding: const EdgeInsets.all(12),
                decoration: BoxDecoration(color: BwpColors.slateContainer, borderRadius: BorderRadius.circular(12)),
                child: Column(
                  crossAxisAlignment: CrossAxisAlignment.start,
                  children: [
                    const Text('Authenticated Victim Record (Private — Never Published)', style: TextStyle(fontWeight: FontWeight.w700, color: BwpColors.slateOnContainer)),
                    Text('Name: ${user.fullName} • Phone: ${user.phoneNumber} • CNIC: ${user.maskedCnic}',
                        style: const TextStyle(fontSize: 12.5, color: BwpColors.slateOnContainer)),
                  ],
                ),
              ),
              CheckboxListTile(
                value: _cnicConfirmed,
                onChanged: (v) => setState(() => _cnicConfirmed = v ?? false),
                title: Text('Simulated CNIC Verification Confirmed (${user.maskedCnic})', style: const TextStyle(fontSize: 13)),
              ),

              const Text('1. Stolen Property Category *', style: TextStyle(fontWeight: FontWeight.w700)),
              const SizedBox(height: 6),
              Wrap(
                spacing: 8,
                runSpacing: 6,
                children: TheftCategory.values.map((cat) => FilterChip(
                      selected: _category == cat,
                      label: Text(cat.label),
                      onSelected: (_) => setState(() {
                        _category = cat;
                        if (cat == TheftCategory.motorcycles) _vTypeCtrl.text = 'Motorcycle';
                        if (cat == TheftCategory.cars) _vTypeCtrl.text = 'Car';
                      }),
                    )).toList(),
              ),
              const SizedBox(height: 10),

              TextField(controller: _titleCtrl, decoration: const InputDecoration(labelText: 'Item Summary Title *')),
              const SizedBox(height: 8),
              TextField(controller: _colorCtrl, decoration: const InputDecoration(labelText: 'Color')),
              const SizedBox(height: 10),

              if (_category.isMobile) ...[
                Container(
                  padding: const EdgeInsets.all(12),
                  decoration: BoxDecoration(color: BwpColors.civicSurfaceVariant.withValues(alpha: 0.45), borderRadius: BorderRadius.circular(14)),
                  child: Column(
                    crossAxisAlignment: CrossAxisAlignment.start,
                    children: [
                      const Text('Mobile Phone Identification Details', style: TextStyle(fontWeight: FontWeight.w700)),
                      const SizedBox(height: 8),
                      Row(
                        children: [
                          Expanded(child: TextField(controller: _mBrandCtrl, decoration: const InputDecoration(labelText: 'Brand *'))),
                          const SizedBox(width: 8),
                          Expanded(child: TextField(controller: _mModelCtrl, decoration: const InputDecoration(labelText: 'Model *'))),
                        ],
                      ),
                      const SizedBox(height: 8),
                      TextField(controller: _imei1Ctrl, decoration: const InputDecoration(labelText: 'IMEI 1 (15 digits)')),
                      const SizedBox(height: 8),
                      TextField(controller: _imei2Ctrl, decoration: const InputDecoration(labelText: 'IMEI 2 (Optional)')),
                      const SizedBox(height: 8),
                      TextField(controller: _simCtrl, decoration: const InputDecoration(labelText: 'SIM / Phone Number in Stolen Device (Private)')),
                      const SizedBox(height: 8),
                      TextField(controller: _serialCtrl, decoration: const InputDecoration(labelText: 'Serial Number')),
                    ],
                  ),
                ),
                const SizedBox(height: 10),
              ],

              if (_category.isVehicle) ...[
                Container(
                  padding: const EdgeInsets.all(12),
                  decoration: BoxDecoration(color: BwpColors.civicSurfaceVariant.withValues(alpha: 0.45), borderRadius: BorderRadius.circular(14)),
                  child: Column(
                    crossAxisAlignment: CrossAxisAlignment.start,
                    children: [
                      const Text('Vehicle Identification Details', style: TextStyle(fontWeight: FontWeight.w700)),
                      const SizedBox(height: 8),
                      Row(
                        children: [
                          Expanded(child: TextField(controller: _vTypeCtrl, decoration: const InputDecoration(labelText: 'Vehicle Type'))),
                          const SizedBox(width: 8),
                          Expanded(child: TextField(controller: _yearCtrl, decoration: const InputDecoration(labelText: 'Model Year'))),
                        ],
                      ),
                      const SizedBox(height: 8),
                      TextField(controller: _vMakeCtrl, decoration: const InputDecoration(labelText: 'Make & Model * (e.g. Honda CG 125)')),
                      const SizedBox(height: 8),
                      TextField(controller: _regCtrl, decoration: const InputDecoration(labelText: 'Registration / Plate Number *')),
                      const SizedBox(height: 8),
                      Row(
                        children: [
                          Expanded(child: TextField(controller: _chassisCtrl, decoration: const InputDecoration(labelText: 'Chassis Number'))),
                          const SizedBox(width: 8),
                          Expanded(child: TextField(controller: _engineCtrl, decoration: const InputDecoration(labelText: 'Engine Number'))),
                        ],
                      ),
                    ],
                  ),
                ),
                const SizedBox(height: 10),
              ],

              if (!_category.isMobile && !_category.isVehicle) ...[
                TextField(controller: _serialCtrl, decoration: const InputDecoration(labelText: 'Serial / Asset Tag Number')),
                const SizedBox(height: 8),
              ],

              TextField(controller: _marksCtrl, decoration: const InputDecoration(labelText: 'Identifying Marks / Distinguishing Features')),
              const SizedBox(height: 14),

              // LOCATION PIN + ONLINE POLICE STATION AUTO-DETECTION
              const Text('2. Pin Theft Location & Auto-Select Police Station *', style: TextStyle(fontWeight: FontWeight.w700)),
              const SizedBox(height: 6),
              SizedBox(
                height: 36,
                child: ListView(
                  scrollDirection: Axis.horizontal,
                  children: BahawalpurGeo.areas.map((a) => Padding(
                        padding: const EdgeInsets.only(right: 6),
                        child: FilterChip(
                          selected: _selectedArea == a.name,
                          label: Text(a.name),
                          onSelected: (_) {
                            setState(() {
                              _selectedArea = a.name;
                              _lat = a.latitude;
                              _lon = a.longitude;
                            });
                            _detectPoliceStation(_lat, _lon);
                          },
                        ),
                      )).toList(),
                ),
              ),
              const SizedBox(height: 8),
              Row(
                children: [
                  Expanded(
                    child: OutlinedButton.icon(
                      onPressed: () {
                        showDialog(
                          context: context,
                          builder: (_) => MapPinPickerDialog(
                            initialLat: _lat,
                            initialLon: _lon,
                            onConfirm: (nLat, nLon, nArea) {
                              setState(() {
                                _lat = nLat;
                                _lon = nLon;
                                _selectedArea = nArea;
                              });
                              _detectPoliceStation(nLat, nLon);
                            },
                          ),
                        );
                      },
                      icon: const Icon(Icons.map),
                      label: const Text('Pin Theft Spot on Map'),
                    ),
                  ),
                  const SizedBox(width: 8),
                  Expanded(
                    child: OutlinedButton.icon(
                      onPressed: _useGps,
                      icon: const Icon(Icons.gps_fixed),
                      label: const Text('Use GPS'),
                    ),
                  ),
                ],
              ),
              const SizedBox(height: 10),

              // Auto-Detected Police Station Card
              Container(
                padding: const EdgeInsets.all(14),
                decoration: BoxDecoration(
                  color: BwpColors.emeraldContainer.withValues(alpha: 0.45),
                  borderRadius: BorderRadius.circular(14),
                  border: Border.all(color: BwpColors.emeraldPrimary.withValues(alpha: 0.45)),
                ),
                child: Column(
                  crossAxisAlignment: CrossAxisAlignment.start,
                  children: [
                    Row(
                      mainAxisAlignment: MainAxisAlignment.spaceBetween,
                      children: [
                        const Text('Auto-Detected Police Station (Hadood Helper)', style: TextStyle(fontWeight: FontWeight.w700, color: BwpColors.emeraldOnContainer)),
                        if (_loadingStation)
                          const SizedBox(width: 16, height: 16, child: CircularProgressIndicator(strokeWidth: 2))
                        else if (_jurisdiction != null)
                          StatusPill(
                            text: _jurisdiction!.isLiveOnlineLookup ? 'LIVE OSM ONLINE' : 'DIRECTORY FALLBACK',
                            containerColor: _jurisdiction!.isLiveOnlineLookup ? BwpColors.emeraldPrimary : BwpColors.amberAlert,
                            contentColor: Colors.white,
                          ),
                      ],
                    ),
                    const SizedBox(height: 6),
                    if (_jurisdiction != null) ...[
                      Text(
                        '${_jurisdiction!.stationName} (${_jurisdiction!.distanceKm.toStringAsFixed(1)} km from pin)',
                        style: const TextStyle(fontWeight: FontWeight.w700, fontSize: 15, color: BwpColors.emeraldOnContainer),
                      ),
                      Text(
                        'Area: ${_jurisdiction!.detectedArea} • ${_jurisdiction!.circle} • Station Phone: ${_jurisdiction!.phone}',
                        style: const TextStyle(fontSize: 12.5, color: BwpColors.emeraldOnContainer),
                      ),
                      const SizedBox(height: 6),
                      const Text(
                        'If a station disputes jurisdiction (hadood), quote the pinned coordinates & distance or call Police Control 15 / IGP Complaint 1787. Note: OSM proximity suggests the nearest Thana; official boundaries are verified by Police 15.',
                        style: TextStyle(fontSize: 11.5, color: BwpColors.civicTextSecondary),
                      ),
                    ],
                    const SizedBox(height: 8),
                    DropdownButtonFormField<String>(
                      value: _selectedPoliceStation,
                      isExpanded: true,
                      decoration: const InputDecoration(labelText: 'Assigned Police Station (Auto-Selected)'),
                      items: stationOptions.map((s) => DropdownMenuItem(value: s, child: Text(s))).toList(),
                      onChanged: (v) {
                        if (v != null) setState(() => _selectedPoliceStation = v);
                      },
                    ),
                  ],
                ),
              ),
              const SizedBox(height: 10),

              TextField(controller: _landmarkCtrl, decoration: const InputDecoration(labelText: 'Exact Street / Landmark (Private for Police Only)')),
              const SizedBox(height: 8),
              TextField(controller: _dateCtrl, decoration: const InputDecoration(labelText: 'Theft Date & Approximate Time *')),
              const SizedBox(height: 8),
              TextField(controller: _descCtrl, maxLines: 3, decoration: const InputDecoration(labelText: 'Description of Incident *')),
              const SizedBox(height: 12),

              const Text('3. Photos, Evidence & Police Reference', style: TextStyle(fontWeight: FontWeight.w700)),
              const SizedBox(height: 6),
              EvidencePhotoPreview(label: 'Photograph of Stolen Property', photoUri: _photoPath),
              const SizedBox(height: 8),
              OutlinedButton.icon(
                onPressed: () async {
                  final img = await ImagePicker().pickImage(source: ImageSource.gallery, imageQuality: 80);
                  if (img != null) setState(() => _photoPath = img.path);
                },
                icon: const Icon(Icons.photo_camera),
                label: Text(_photoPath == null ? 'Attach Property Photo' : 'Change Photo'),
              ),
              const SizedBox(height: 8),
              TextField(controller: _altContactCtrl, decoration: const InputDecoration(labelText: 'Alternative Contact Number (Private)')),
              const SizedBox(height: 8),
              TextField(controller: _evidenceCtrl, decoration: const InputDecoration(labelText: 'Additional Evidence Notes (Invoice, CCTV, etc.)')),
              const SizedBox(height: 8),
              TextField(controller: _witnessCtrl, decoration: const InputDecoration(labelText: 'Optional Witness Info (Private)')),
              const SizedBox(height: 8),
              TextField(controller: _firCtrl, decoration: const InputDecoration(labelText: 'Existing FIR / Report Number (If Already Filed)')),
              const SizedBox(height: 10),

              Container(
                padding: const EdgeInsets.all(10),
                decoration: BoxDecoration(color: BwpColors.amberContainer, borderRadius: BorderRadius.circular(10)),
                child: const Text(
                  'Notice: Citizen-submitted reports await police verification and do not automatically register an official FIR.',
                  style: TextStyle(fontSize: 12, color: BwpColors.amberOnContainer),
                ),
              ),
              if (_error != null)
                Padding(
                  padding: const EdgeInsets.only(top: 8),
                  child: Text(_error!, style: const TextStyle(color: BwpColors.crimsonEmergency)),
                ),
              const SizedBox(height: 14),
              SizedBox(
                height: 52,
                child: FilledButton(
                  style: FilledButton.styleFrom(backgroundColor: BwpColors.slateSecondary),
                  onPressed: () async {
                    final computedTitle = _titleCtrl.text.trim().isNotEmpty
                        ? _titleCtrl.text.trim()
                        : _category.isMobile && (_mBrandCtrl.text.isNotEmpty || _mModelCtrl.text.isNotEmpty)
                            ? '${_mBrandCtrl.text} ${_mModelCtrl.text}'.trim()
                            : _category.isVehicle && _vMakeCtrl.text.isNotEmpty
                                ? '${_vMakeCtrl.text} (${_regCtrl.text})'.trim()
                                : '';
                    if (computedTitle.isEmpty || _descCtrl.text.trim().isEmpty || !_cnicConfirmed) {
                      setState(() => _error = 'Enter item details, incident description, and confirm simulated CNIC.');
                      return;
                    }
                    final draft = TheftReportModel(
                      caseId: '',
                      victimUserId: user.id,
                      victimFullNamePrivate: user.fullName,
                      victimPhonePrivate: user.phoneNumber,
                      altContactPrivate: _altContactCtrl.text,
                      cnicVerifiedDemo: _cnicConfirmed,
                      submittedFromBorrowedDevice: _borrowedDevice,
                      category: _category,
                      itemTitle: computedTitle,
                      theftDateTimeDisplay: _dateCtrl.text,
                      lastKnownArea: _selectedArea,
                      lastKnownLandmarkPrivate: _landmarkCtrl.text,
                      latitude: _lat,
                      longitude: _lon,
                      incidentDescription: _descCtrl.text,
                      photoUri: _photoPath,
                      evidenceNotes: _evidenceCtrl.text,
                      witnessInfoPrivate: _witnessCtrl.text,
                      policeStation: _selectedPoliceStation,
                      existingFirNumber: _firCtrl.text,
                      mobileBrand: _mBrandCtrl.text,
                      mobileModel: _mModelCtrl.text,
                      itemColor: _colorCtrl.text,
                      imei1: _imei1Ctrl.text,
                      imei2: _imei2Ctrl.text,
                      simNumberPrivate: _simCtrl.text,
                      serialNumber: _serialCtrl.text,
                      identifyingMarks: _marksCtrl.text,
                      vehicleType: _vTypeCtrl.text,
                      vehicleMakeModel: _vMakeCtrl.text,
                      registrationNumber: _regCtrl.text,
                      modelYear: _yearCtrl.text,
                      chassisNumber: _chassisCtrl.text,
                      engineNumber: _engineCtrl.text,
                      status: TheftStatusStage.awaitingVerification,
                      isOfficiallyVerified: false,
                      latestPublicUpdate: 'Awaiting verification',
                      createdAt: 0,
                      updatedAt: 0,
                    );
                    final id = await p.submitTheftReport(draft);
                    if (mounted) widget.onSubmitted(id);
                  },
                  child: const Text('Submit Stolen Property Report'),
                ),
              ),
            ],
          ),
        ),
      ),
    );
  }
}

class TheftDetailScreen extends StatelessWidget {
  final String caseId;
  const TheftDetailScreen({super.key, required this.caseId});

  @override
  Widget build(BuildContext context) {
    final p = context.watch<AppProvider>();
    final user = p.currentUser!;
    final report = p.theftReports.where((r) => r.caseId == caseId).firstOrNull;
    if (report == null) {
      return Scaffold(appBar: AppBar(title: const Text('Case')), body: const Center(child: Text('Not found')));
    }

    final isAuthorized = report.victimUserId == user.id || user.role.isPoliceStaff || user.role.isSuperAdmin;
    final caseSightings = p.sightings.where((s) => s.theftCaseId == caseId).toList();
    final df = DateFormat('dd MMM yyyy, hh:mm a');

    return Scaffold(
      appBar: AppBar(title: Text(report.caseId)),
      body: FutureBuilder<List<TheftTimelineEntry>>(
        future: p.getTheftTimeline(caseId),
        builder: (context, snapshot) {
          final timeline = snapshot.data ?? [];
          return Center(
            child: ConstrainedBox(
              constraints: const BoxConstraints(maxWidth: 760),
              child: ListView(
                padding: const EdgeInsets.all(16),
                children: [
                  const SafetyWarningBanner(),
                  const SizedBox(height: 12),
                  Card(
                    child: Padding(
                      padding: const EdgeInsets.all(16),
                      child: Column(
                        crossAxisAlignment: CrossAxisAlignment.start,
                        children: [
                          Row(
                            mainAxisAlignment: MainAxisAlignment.spaceBetween,
                            children: [MonoTrackingPill(report.caseId), TheftStatusBadge(report.status)],
                          ),
                          const SizedBox(height: 8),
                          Text(report.itemTitle, style: const TextStyle(fontSize: 18, fontWeight: FontWeight.w700)),
                          const SizedBox(height: 6),
                          Wrap(
                            spacing: 8,
                            children: [
                              StatusPill(
                                text: report.isOfficiallyVerified ? 'Officially Verified Police Record' : 'Citizen-Submitted (Not Official FIR)',
                                containerColor: report.isOfficiallyVerified ? BwpColors.emeraldContainer : BwpColors.amberContainer,
                                contentColor: report.isOfficiallyVerified ? BwpColors.emeraldOnContainer : BwpColors.amberOnContainer,
                              ),
                              if (report.submittedFromBorrowedDevice)
                                const StatusPill(text: 'Borrowed Device Filing', containerColor: BwpColors.slateContainer, contentColor: BwpColors.slateOnContainer),
                            ],
                          ),
                          const SizedBox(height: 8),
                          Text('${report.category.label} • Area: ${report.lastKnownArea}', style: const TextStyle(color: BwpColors.emeraldPrimary, fontWeight: FontWeight.w600)),
                          const SizedBox(height: 6),
                          Text(report.incidentDescription),
                          const Divider(height: 20),
                          _kv('Police Station (Jurisdiction)', report.policeStation),
                          _kv('Theft Date & Time', report.theftDateTimeDisplay),
                          if (report.itemColor.isNotEmpty) _kv('Color', report.itemColor),
                          if (report.registrationNumber.isNotEmpty) _kv('Registration', report.registrationNumber),
                          if (isAuthorized && report.imei1.isNotEmpty) _kv('IMEI 1 (Protected)', report.imei1),
                          if (isAuthorized && report.chassisNumber.isNotEmpty) _kv('Chassis / Engine', '${report.chassisNumber} / ${report.engineNumber}'),
                          _kv('Assigned Officer', report.assignedOfficerName ?? 'Awaiting Assignment'),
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
                          const Text('Identity & Investigation Privacy', style: TextStyle(fontSize: 16, fontWeight: FontWeight.w700)),
                          const SizedBox(height: 6),
                          if (isAuthorized) ...[
                            _kv('Victim Name (Private)', report.victimFullNamePrivate),
                            _kv('Victim Phone (Private)', report.victimPhonePrivate),
                            if (report.lastKnownLandmarkPrivate.isNotEmpty) _kv('Exact Landmark (Private)', report.lastKnownLandmarkPrivate),
                            if ((user.role.isPoliceStaff || user.role.isSuperAdmin) && report.privateInvestigationNotes.isNotEmpty)
                              Container(
                                margin: const EdgeInsets.only(top: 6),
                                padding: const EdgeInsets.all(10),
                                decoration: BoxDecoration(color: BwpColors.slateContainer, borderRadius: BorderRadius.circular(10)),
                                child: Text('Private Police Notes: ${report.privateInvestigationNotes}',
                                    style: const TextStyle(fontSize: 12.5, color: BwpColors.slateOnContainer)),
                              ),
                          ] else
                            const Text(
                              'Victim CNIC, phone numbers, exact residential address, and private police notes are hidden for citizen privacy.',
                              style: TextStyle(fontSize: 12.5, color: BwpColors.civicTextSecondary),
                            ),
                        ],
                      ),
                    ),
                  ),
                  const SizedBox(height: 12),
                  EvidencePhotoPreview(label: 'Reported Item Photo', photoUri: report.photoUri),
                  if (report.recoveredPhotoUri != null) ...[
                    const SizedBox(height: 8),
                    EvidencePhotoPreview(label: 'Recovered Property Photo', photoUri: report.recoveredPhotoUri),
                  ],
                  const SizedBox(height: 12),
                  SizedBox(
                    height: 48,
                    child: FilledButton.icon(
                      style: FilledButton.styleFrom(backgroundColor: BwpColors.slateSecondary),
                      onPressed: () => showReportSightingDialog(context, report.toPublicAlert()),
                      icon: const Icon(Icons.visibility),
                      label: const Text('Report a Possible Sighting to Police'),
                    ),
                  ),
                  const SizedBox(height: 12),
                  Card(
                    child: Padding(
                      padding: const EdgeInsets.all(16),
                      child: Column(
                        crossAxisAlignment: CrossAxisAlignment.start,
                        children: [
                          const Text('8-Stage Police Case Timeline', style: TextStyle(fontSize: 16, fontWeight: FontWeight.w700)),
                          const SizedBox(height: 10),
                          ...TheftStatusStage.values.map((st) {
                            final reached = report.status.stageNumber >= st.stageNumber;
                            final ev = timeline.where((e) => e.stage == st).lastOrNull;
                            return Padding(
                              padding: const EdgeInsets.only(bottom: 10),
                              child: Row(
                                crossAxisAlignment: CrossAxisAlignment.start,
                                children: [
                                  Icon(
                                    reached ? Icons.check_circle : Icons.radio_button_unchecked,
                                    size: 20,
                                    color: reached ? BwpColors.emeraldPrimary : BwpColors.civicOutline,
                                  ),
                                  const SizedBox(width: 10),
                                  Expanded(
                                    child: Column(
                                      crossAxisAlignment: CrossAxisAlignment.start,
                                      children: [
                                        Text('${st.stageNumber}. ${st.label}', style: const TextStyle(fontWeight: FontWeight.w600)),
                                        if (ev != null)
                                          Text(
                                            '${ev.note} (${ev.actorDisplay} • ${df.format(DateTime.fromMillisecondsSinceEpoch(ev.timestamp))})',
                                            style: const TextStyle(fontSize: 12, color: BwpColors.civicTextSecondary),
                                          ),
                                      ],
                                    ),
                                  ),
                                ],
                              ),
                            );
                          }),
                        ],
                      ),
                    ),
                  ),
                  if ((user.role.isPoliceStaff || user.role.isSuperAdmin) && caseSightings.isNotEmpty) ...[
                    const SizedBox(height: 12),
                    Card(
                      child: Padding(
                        padding: const EdgeInsets.all(16),
                        child: Column(
                          crossAxisAlignment: CrossAxisAlignment.start,
                          children: [
                            Text('Reported Sightings (${caseSightings.length})', style: const TextStyle(fontSize: 16, fontWeight: FontWeight.w700)),
                            ...caseSightings.map((s) => ListTile(
                                  contentPadding: EdgeInsets.zero,
                                  title: Text('${s.observedArea} • ${s.observedDateTime}', style: const TextStyle(fontWeight: FontWeight.w600, fontSize: 13.5)),
                                  subtitle: Text('${s.description}\nStatus: ${s.verificationStatus.label}', style: const TextStyle(fontSize: 12.5)),
                                )),
                          ],
                        ),
                      ),
                    ),
                  ],
                ],
              ),
            ),
          );
        },
      ),
    );
  }

  Widget _kv(String k, String v) => Padding(
        padding: const EdgeInsets.only(bottom: 5),
        child: Row(
          crossAxisAlignment: CrossAxisAlignment.start,
          children: [
            Expanded(flex: 4, child: Text(k, style: const TextStyle(fontSize: 12.5, color: BwpColors.civicTextSecondary))),
            Expanded(flex: 6, child: Text(v, style: const TextStyle(fontSize: 12.5, fontWeight: FontWeight.w600))),
          ],
        ),
      );
}

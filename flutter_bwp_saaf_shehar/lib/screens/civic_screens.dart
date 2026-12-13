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

class CivicListScreen extends StatefulWidget {
  final void Function(String trackingId) onOpenDetail;
  final VoidCallback onOpenSubmit;

  const CivicListScreen({super.key, required this.onOpenDetail, required this.onOpenSubmit});

  @override
  State<CivicListScreen> createState() => _CivicListScreenState();
}

class _CivicListScreenState extends State<CivicListScreen> {
  String _search = '';
  String _tab = 'ALL';

  @override
  Widget build(BuildContext context) {
    final p = context.watch<AppProvider>();
    final user = p.currentUser!;
    final filtered = p.complaints.where((c) {
      final tabOk = switch (_tab) {
        'MINE' => c.reporterUserId == user.id,
        'PENDING' => c.status.isPending || c.status.isUnderReview,
        'WORK' => c.status.isActiveWork,
        'RESOLVED' => c.status.isResolved,
        _ => true,
      };
      final q = _search.toLowerCase();
      final qOk = q.isEmpty ||
          c.trackingId.toLowerCase().contains(q) ||
          c.title.toLowerCase().contains(q) ||
          c.areaName.toLowerCase().contains(q) ||
          c.category.label.toLowerCase().contains(q);
      return tabOk && qOk;
    }).toList();

    return Scaffold(
      floatingActionButton: FloatingActionButton(
        onPressed: widget.onOpenSubmit,
        backgroundColor: BwpColors.emeraldPrimary,
        foregroundColor: Colors.white,
        child: const Icon(Icons.add),
      ),
      body: Center(
        child: ConstrainedBox(
          constraints: const BoxConstraints(maxWidth: 840),
          child: Column(
            children: [
              Padding(
                padding: const EdgeInsets.fromLTRB(16, 12, 16, 8),
                child: TextField(
                  onChanged: (v) => setState(() => _search = v),
                  decoration: const InputDecoration(
                    hintText: 'Search Tracking ID (BWP-CMP-...) or Bahawalpur area',
                    prefixIcon: Icon(Icons.search),
                  ),
                ),
              ),
              SizedBox(
                height: 38,
                child: ListView(
                  scrollDirection: Axis.horizontal,
                  padding: const EdgeInsets.symmetric(horizontal: 16),
                  children: [
                    ('ALL', 'All (${p.complaints.length})'),
                    ('MINE', 'My Complaints'),
                    ('PENDING', 'Pending / Review'),
                    ('WORK', 'Active Work'),
                    ('RESOLVED', 'Resolved'),
                  ].map((entry) => Padding(
                        padding: const EdgeInsets.only(right: 8),
                        child: FilterChip(
                          selected: _tab == entry.$1,
                          label: Text(entry.$2),
                          onSelected: (_) => setState(() => _tab = entry.$1),
                        ),
                      )).toList(),
                ),
              ),
              const SizedBox(height: 8),
              Expanded(
                child: filtered.isEmpty
                    ? const Center(child: Text('No civic complaints match your filter.'))
                    : ListView.separated(
                        padding: const EdgeInsets.fromLTRB(16, 4, 16, 84),
                        itemCount: filtered.length,
                        separatorBuilder: (_, __) => const SizedBox(height: 10),
                        itemBuilder: (_, idx) {
                          final cmp = filtered[idx];
                          return Card(
                            child: InkWell(
                              borderRadius: BorderRadius.circular(18),
                              onTap: () => widget.onOpenDetail(cmp.trackingId),
                              child: Padding(
                                padding: const EdgeInsets.all(14),
                                child: Column(
                                  crossAxisAlignment: CrossAxisAlignment.start,
                                  children: [
                                    Row(
                                      mainAxisAlignment: MainAxisAlignment.spaceBetween,
                                      children: [MonoTrackingPill(cmp.trackingId), ComplaintStatusBadge(cmp.status)],
                                    ),
                                    const SizedBox(height: 6),
                                    Text(cmp.title, style: const TextStyle(fontWeight: FontWeight.w700)),
                                    Text(
                                      '${cmp.category.label} • ${cmp.areaName}',
                                      style: const TextStyle(fontSize: 12.5, color: BwpColors.civicTextSecondary),
                                    ),
                                    const SizedBox(height: 8),
                                    ClipRRect(
                                      borderRadius: BorderRadius.circular(6),
                                      child: LinearProgressIndicator(value: cmp.progressPercent / 100, minHeight: 6),
                                    ),
                                    const SizedBox(height: 6),
                                    Row(
                                      mainAxisAlignment: MainAxisAlignment.spaceBetween,
                                      children: [
                                        Text(cmp.assignedDepartment, style: const TextStyle(fontSize: 11.5, color: BwpColors.emeraldPrimary, fontWeight: FontWeight.w600)),
                                        Text(
                                          '${cmp.progressPercent}% • ${cmp.confirmedCompletionDate ?? cmp.estimatedCompletionDate ?? "Est. TBD"}',
                                          style: const TextStyle(fontSize: 11.5, color: BwpColors.civicTextSecondary),
                                        ),
                                      ],
                                    ),
                                  ],
                                ),
                              ),
                            ),
                          );
                        },
                      ),
              ),
            ],
          ),
        ),
      ),
    );
  }
}

class SubmitComplaintScreen extends StatefulWidget {
  final void Function(String trackingId) onSubmitted;
  const SubmitComplaintScreen({super.key, required this.onSubmitted});

  @override
  State<SubmitComplaintScreen> createState() => _SubmitComplaintScreenState();
}

class _SubmitComplaintScreenState extends State<SubmitComplaintScreen> {
  final _titleCtrl = TextEditingController();
  final _descCtrl = TextEditingController();
  ComplaintCategory _category = ComplaintCategory.missingManholeCover;
  String _areaName = BahawalpurGeo.areas.first.name;
  double _lat = BahawalpurGeo.areas.first.latitude;
  double _lon = BahawalpurGeo.areas.first.longitude;
  String? _photoPath;
  String? _gpsMessage;
  String? _error;

  @override
  void dispose() {
    _titleCtrl.dispose();
    _descCtrl.dispose();
    super.dispose();
  }

  Future<void> _pickPhoto() async {
    final picker = ImagePicker();
    final img = await picker.pickImage(source: ImageSource.gallery, imageQuality: 80);
    if (img != null) setState(() => _photoPath = img.path);
  }

  Future<void> _useGps() async {
    try {
      LocationPermission perm = await Geolocator.checkPermission();
      if (perm == LocationPermission.denied) {
        perm = await Geolocator.requestPermission();
      }
      if (perm == LocationPermission.denied || perm == LocationPermission.deniedForever) {
        setState(() => _gpsMessage = 'Location permission denied; please pin on map.');
        return;
      }
      final pos = await Geolocator.getCurrentPosition();
      setState(() {
        _lat = pos.latitude;
        _lon = pos.longitude;
        _areaName = BahawalpurGeo.nearestAreaName(_lat, _lon);
        _gpsMessage = 'GPS lock: $_areaName (${_lat.toStringAsFixed(4)}, ${_lon.toStringAsFixed(4)})';
      });
    } catch (_) {
      setState(() => _gpsMessage = 'GPS unavailable; using selected Bahawalpur zone ($_areaName).');
    }
  }

  @override
  Widget build(BuildContext context) {
    final p = context.read<AppProvider>();
    return Scaffold(
      appBar: AppBar(title: const Text('Submit Civic Complaint')),
      body: Center(
        child: ConstrainedBox(
          constraints: const BoxConstraints(maxWidth: 720),
          child: ListView(
            padding: const EdgeInsets.all(16),
            children: [
              Container(
                padding: const EdgeInsets.all(12),
                decoration: BoxDecoration(color: BwpColors.emeraldContainer, borderRadius: BorderRadius.circular(12)),
                child: const Text(
                  'Your citizen identity stays hidden from public tracking pages while you receive full updates and a unique tracking ID.',
                  style: TextStyle(fontSize: 12.5, color: BwpColors.emeraldOnContainer),
                ),
              ),
              const SizedBox(height: 12),
              TextField(
                controller: _titleCtrl,
                decoration: const InputDecoration(labelText: 'Complaint Title *'),
              ),
              const SizedBox(height: 12),
              const Text('Select Civic Category *', style: TextStyle(fontWeight: FontWeight.w700)),
              const SizedBox(height: 6),
              Wrap(
                spacing: 8,
                runSpacing: 6,
                children: ComplaintCategory.values.map((c) => FilterChip(
                      selected: _category == c,
                      label: Text(c.label),
                      onSelected: (_) => setState(() => _category = c),
                    )).toList(),
              ),
              const SizedBox(height: 12),
              TextField(
                controller: _descCtrl,
                maxLines: 3,
                decoration: const InputDecoration(labelText: 'Detailed Description *'),
              ),
              const SizedBox(height: 12),
              const Text('Photograph Evidence', style: TextStyle(fontWeight: FontWeight.w700)),
              const SizedBox(height: 6),
              EvidencePhotoPreview(label: 'Before-Work Photo', photoUri: _photoPath),
              const SizedBox(height: 8),
              OutlinedButton.icon(
                onPressed: _pickPhoto,
                icon: const Icon(Icons.photo_camera),
                label: Text(_photoPath == null ? 'Attach Photo' : 'Change Photo'),
              ),
              const SizedBox(height: 12),
              const Text('Bahawalpur Location & GPS *', style: TextStyle(fontWeight: FontWeight.w700)),
              const SizedBox(height: 6),
              SizedBox(
                height: 36,
                child: ListView(
                  scrollDirection: Axis.horizontal,
                  children: BahawalpurGeo.areas.map((a) => Padding(
                        padding: const EdgeInsets.only(right: 6),
                        child: FilterChip(
                          selected: _areaName == a.name,
                          label: Text(a.name),
                          onSelected: (_) => setState(() {
                            _areaName = a.name;
                            _lat = a.latitude;
                            _lon = a.longitude;
                          }),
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
                            onConfirm: (nLat, nLon, nArea) => setState(() {
                              _lat = nLat;
                              _lon = nLon;
                              _areaName = nArea;
                            }),
                          ),
                        );
                      },
                      icon: const Icon(Icons.map),
                      label: const Text('Pin on Map'),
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
              const SizedBox(height: 6),
              Text(
                _gpsMessage ?? 'Selected pin: $_areaName (${_lat.toStringAsFixed(4)}, ${_lon.toStringAsFixed(4)})',
                style: const TextStyle(fontSize: 12.5, color: BwpColors.emeraldPrimary),
              ),
              if (_error != null)
                Padding(
                  padding: const EdgeInsets.only(top: 8),
                  child: Text(_error!, style: const TextStyle(color: BwpColors.crimsonEmergency)),
                ),
              const SizedBox(height: 16),
              SizedBox(
                height: 50,
                child: FilledButton(
                  onPressed: () async {
                    if (_titleCtrl.text.trim().isEmpty || _descCtrl.text.trim().isEmpty) {
                      setState(() => _error = 'Enter complaint title and description.');
                      return;
                    }
                    final id = await p.submitComplaint(
                      title: _titleCtrl.text,
                      category: _category,
                      description: _descCtrl.text,
                      areaName: _areaName,
                      latitude: _lat,
                      longitude: _lon,
                      photoUri: _photoPath,
                    );
                    if (mounted) widget.onSubmitted(id);
                  },
                  child: const Text('Submit Civic Complaint'),
                ),
              ),
            ],
          ),
        ),
      ),
    );
  }
}

class ComplaintDetailScreen extends StatelessWidget {
  final String trackingId;
  const ComplaintDetailScreen({super.key, required this.trackingId});

  @override
  Widget build(BuildContext context) {
    final p = context.watch<AppProvider>();
    final cmp = p.complaints.where((c) => c.trackingId == trackingId).firstOrNull;
    if (cmp == null) {
      return Scaffold(appBar: AppBar(title: const Text('Complaint')), body: const Center(child: Text('Not found')));
    }

    return Scaffold(
      appBar: AppBar(title: Text(cmp.trackingId)),
      body: FutureBuilder<List<ComplaintTimelineEntry>>(
        future: p.getComplaintTimeline(trackingId),
        builder: (context, snapshot) {
          final timeline = snapshot.data ?? [];
          final df = DateFormat('dd MMM yyyy, hh:mm a');
          return Center(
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
                          Row(
                            mainAxisAlignment: MainAxisAlignment.spaceBetween,
                            children: [MonoTrackingPill(cmp.trackingId), ComplaintStatusBadge(cmp.status)],
                          ),
                          const SizedBox(height: 8),
                          Text(cmp.title, style: const TextStyle(fontSize: 18, fontWeight: FontWeight.w700)),
                          Text('${cmp.category.label} • ${cmp.areaName}', style: const TextStyle(color: BwpColors.emeraldPrimary, fontWeight: FontWeight.w600)),
                          const SizedBox(height: 8),
                          Text(cmp.description),
                          const Divider(height: 20),
                          Row(
                            mainAxisAlignment: MainAxisAlignment.spaceBetween,
                            children: [
                              const Text('Overall Progress', style: TextStyle(fontWeight: FontWeight.w600)),
                              Text('${cmp.progressPercent}%', style: const TextStyle(fontWeight: FontWeight.w700, color: BwpColors.emeraldPrimary)),
                            ],
                          ),
                          const SizedBox(height: 6),
                          LinearProgressIndicator(value: cmp.progressPercent / 100, minHeight: 8),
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
                          const Text('Department & Supervisor Accountability', style: TextStyle(fontSize: 16, fontWeight: FontWeight.w700)),
                          const SizedBox(height: 8),
                          _kv('Assigned Department', cmp.assignedDepartment),
                          _kv('Supervisor / Contractor', cmp.supervisorDisplayName),
                          _kv('Work Start Date', cmp.workStartDate ?? 'Not started yet'),
                          _kv('Estimated Completion', cmp.estimatedCompletionDate ?? 'Pending estimate'),
                          _kv('Confirmed Completion', cmp.confirmedCompletionDate ?? 'Not yet verified complete'),
                          _kv('Latest Update', cmp.latestUpdate),
                          const SizedBox(height: 8),
                          Container(
                            padding: const EdgeInsets.all(10),
                            decoration: BoxDecoration(color: BwpColors.slateContainer, borderRadius: BorderRadius.circular(10)),
                            child: const Text(
                              'Complainant Privacy Protected: Reporter name, CNIC, and phone number are hidden from public tracking.',
                              style: TextStyle(fontSize: 12, color: BwpColors.slateOnContainer),
                            ),
                          ),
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
                          const Text('Before & After Photos', style: TextStyle(fontSize: 16, fontWeight: FontWeight.w700)),
                          const SizedBox(height: 8),
                          EvidencePhotoPreview(label: 'Before Work (Citizen)', photoUri: cmp.beforePhotoUri),
                          const SizedBox(height: 8),
                          EvidencePhotoPreview(label: 'After Work (Verified)', photoUri: cmp.afterPhotoUri),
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
                          const Text('9-Stage Resolution Timeline', style: TextStyle(fontSize: 16, fontWeight: FontWeight.w700)),
                          const SizedBox(height: 10),
                          ...ComplaintStatusStage.values.map((st) {
                            final reached = cmp.status.stageNumber >= st.stageNumber;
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
                ],
              ),
            ),
          );
        },
      ),
    );
  }

  Widget _kv(String k, String v) => Padding(
        padding: const EdgeInsets.only(bottom: 6),
        child: Row(
          crossAxisAlignment: CrossAxisAlignment.start,
          children: [
            Expanded(flex: 4, child: Text(k, style: const TextStyle(fontSize: 12.5, color: BwpColors.civicTextSecondary))),
            Expanded(flex: 6, child: Text(v, style: const TextStyle(fontSize: 12.5, fontWeight: FontWeight.w600))),
          ],
        ),
      );
}

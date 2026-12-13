import 'package:flutter/material.dart';
import 'package:image_picker/image_picker.dart';
import 'package:intl/intl.dart';
import 'package:provider/provider.dart';
import '../models/app_models.dart';
import '../providers/app_provider.dart';
import '../theme/app_theme.dart';
import '../widgets/common_widgets.dart';

class OperationsConsoleScreen extends StatefulWidget {
  final void Function(String trackingId) onOpenComplaintDetail;
  final void Function(String caseId) onOpenTheftDetail;
  final VoidCallback onOpenRoleSwitcher;

  const OperationsConsoleScreen({
    super.key,
    required this.onOpenComplaintDetail,
    required this.onOpenTheftDetail,
    required this.onOpenRoleSwitcher,
  });

  @override
  State<OperationsConsoleScreen> createState() => _OperationsConsoleScreenState();
}

class _OperationsConsoleScreenState extends State<OperationsConsoleScreen> {
  String _policeFilter = 'ALL';

  @override
  Widget build(BuildContext context) {
    final p = context.watch<AppProvider>();
    final user = p.currentUser!;
    final canMuni = user.role.isMunicipalStaff || user.role.isSuperAdmin;
    final canPolice = user.role.isPoliceStaff || user.role.isSuperAdmin;

    if (!canMuni && !canPolice) {
      return Center(
        child: Padding(
          padding: const EdgeInsets.all(24),
          child: Card(
            child: Padding(
              padding: const EdgeInsets.all(24),
              child: Column(
                mainAxisSize: MainAxisSize.min,
                children: [
                  const Icon(Icons.security, size: 42, color: BwpColors.emeraldPrimary),
                  const SizedBox(height: 10),
                  const Text('Official Operations Console', style: TextStyle(fontSize: 18, fontWeight: FontWeight.w700)),
                  const SizedBox(height: 6),
                  const Text(
                    'Switch to a Municipal Admin, Field Supervisor, Police Admin, or Police Officer demo role to access administrative workflows.',
                    textAlign: TextAlign.center,
                  ),
                  const SizedBox(height: 14),
                  FilledButton.icon(
                    onPressed: widget.onOpenRoleSwitcher,
                    icon: const Icon(Icons.swap_horiz),
                    label: const Text('Switch Demo Role'),
                  ),
                ],
              ),
            ),
          ),
        ),
      );
    }

    final tabs = <String>[
      if (canMuni) 'Municipal',
      if (canPolice) 'Police Cases',
      if (canPolice) 'Sightings',
      'Audit Log',
    ];

    final scopedComplaints = user.role == UserRole.departmentOfficer
        ? p.complaints.where((c) => c.assignedDepartment.toLowerCase().contains('wasa')).toList()
        : p.complaints;

    final roleThefts = user.role == UserRole.policeOfficer
        ? p.theftReports.where((t) => t.assignedOfficerId == user.id).toList()
        : p.theftReports;

    final filteredThefts = roleThefts.where((r) {
      return switch (_policeFilter) {
        'MOBILE' => r.category == TheftCategory.mobilePhones,
        'MOTORCYCLE' => r.category == TheftCategory.motorcycles,
        'CAR' => r.category == TheftCategory.cars,
        'PENDING' => !r.isOfficiallyVerified && !r.isFlagged,
        'INVESTIGATION' => r.status == TheftStatusStage.investigationInProgress,
        'MATCH' => r.status == TheftStatusStage.potentialMatchFound,
        'RECOVERED' => r.status == TheftStatusStage.propertyRecovered || r.status == TheftStatusStage.caseClosed,
        _ => true,
      };
    }).toList();

    return DefaultTabController(
      length: tabs.length,
      child: Center(
        child: ConstrainedBox(
          constraints: const BoxConstraints(maxWidth: 860),
          child: Column(
            children: [
              TabBar(tabs: tabs.map((t) => Tab(text: t)).toList()),
              Expanded(
                child: TabBarView(
                  children: [
                    if (canMuni)
                      ListView.separated(
                        padding: const EdgeInsets.all(16),
                        itemCount: scopedComplaints.length,
                        separatorBuilder: (_, __) => const SizedBox(height: 10),
                        itemBuilder: (_, idx) {
                          final cmp = scopedComplaints[idx];
                          return Card(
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
                                  Text('${cmp.areaName} • ${cmp.assignedDepartment} • ${cmp.supervisorDisplayName}',
                                      style: const TextStyle(fontSize: 12.5, color: BwpColors.civicTextSecondary)),
                                  const SizedBox(height: 8),
                                  Row(
                                    children: [
                                      Expanded(
                                        child: OutlinedButton(
                                          onPressed: () => widget.onOpenComplaintDetail(cmp.trackingId),
                                          child: const Text('Inspect'),
                                        ),
                                      ),
                                      const SizedBox(width: 8),
                                      Expanded(
                                        child: FilledButton(
                                          onPressed: () => _showUpdateComplaintDialog(context, p, cmp),
                                          child: const Text('Update'),
                                        ),
                                      ),
                                    ],
                                  ),
                                ],
                              ),
                            ),
                          );
                        },
                      ),
                    if (canPolice)
                      ListView(
                        padding: const EdgeInsets.all(16),
                        children: [
                          SizedBox(
                            height: 36,
                            child: ListView(
                              scrollDirection: Axis.horizontal,
                              children: [
                                ('ALL', 'All'),
                                ('MOBILE', 'Mobile'),
                                ('MOTORCYCLE', 'Motorcycle'),
                                ('CAR', 'Car'),
                                ('PENDING', 'Pending Verify'),
                                ('INVESTIGATION', 'Investigation'),
                                ('MATCH', 'Match'),
                                ('RECOVERED', 'Recovered'),
                              ].map((f) => Padding(
                                    padding: const EdgeInsets.only(right: 6),
                                    child: FilterChip(
                                      selected: _policeFilter == f.$1,
                                      label: Text(f.$2),
                                      onSelected: (_) => setState(() => _policeFilter = f.$1),
                                    ),
                                  )).toList(),
                            ),
                          ),
                          const SizedBox(height: 10),
                          ...filteredThefts.map((r) => Card(
                                margin: const EdgeInsets.only(bottom: 10),
                                child: Padding(
                                  padding: const EdgeInsets.all(14),
                                  child: Column(
                                    crossAxisAlignment: CrossAxisAlignment.start,
                                    children: [
                                      Row(
                                        mainAxisAlignment: MainAxisAlignment.spaceBetween,
                                        children: [MonoTrackingPill(r.caseId), TheftStatusBadge(r.status)],
                                      ),
                                      const SizedBox(height: 6),
                                      Text(r.itemTitle, style: const TextStyle(fontWeight: FontWeight.w700)),
                                      Text('Victim: ${r.victimFullNamePrivate} • Area: ${r.lastKnownArea} • ${r.policeStation}',
                                          style: const TextStyle(fontSize: 12.5, color: BwpColors.civicTextSecondary)),
                                      const SizedBox(height: 8),
                                      Row(
                                        children: [
                                          Expanded(
                                            child: OutlinedButton(
                                              onPressed: () => widget.onOpenTheftDetail(r.caseId),
                                              child: const Text('Case File'),
                                            ),
                                          ),
                                          const SizedBox(width: 8),
                                          Expanded(
                                            child: FilledButton(
                                              style: FilledButton.styleFrom(backgroundColor: BwpColors.slateSecondary),
                                              onPressed: () => _showUpdateTheftDialog(context, p, r),
                                              child: const Text('Verify / Update'),
                                            ),
                                          ),
                                        ],
                                      ),
                                    ],
                                  ),
                                ),
                              )),
                        ],
                      ),
                    if (canPolice)
                      ListView.separated(
                        padding: const EdgeInsets.all(16),
                        itemCount: p.sightings.length,
                        separatorBuilder: (_, __) => const SizedBox(height: 10),
                        itemBuilder: (_, idx) {
                          final s = p.sightings[idx];
                          return Card(
                            child: Padding(
                              padding: const EdgeInsets.all(14),
                              child: Column(
                                crossAxisAlignment: CrossAxisAlignment.start,
                                children: [
                                  Row(
                                    mainAxisAlignment: MainAxisAlignment.spaceBetween,
                                    children: [
                                      MonoTrackingPill(s.theftCaseId),
                                      StatusPill(
                                        text: s.verificationStatus.label,
                                        containerColor: s.verificationStatus == SightingVerificationStatus.verifiedLead
                                            ? BwpColors.emeraldContainer
                                            : BwpColors.amberContainer,
                                        contentColor: s.verificationStatus == SightingVerificationStatus.verifiedLead
                                            ? BwpColors.emeraldOnContainer
                                            : BwpColors.amberOnContainer,
                                      ),
                                    ],
                                  ),
                                  const SizedBox(height: 6),
                                  Text('${s.observedArea} • ${s.observedDateTime}', style: const TextStyle(fontWeight: FontWeight.w600)),
                                  Text(s.description, style: const TextStyle(fontSize: 12.5)),
                                  const SizedBox(height: 8),
                                  SizedBox(
                                    width: double.infinity,
                                    child: FilledButton(
                                      style: FilledButton.styleFrom(backgroundColor: BwpColors.slateSecondary),
                                      onPressed: () => _showReviewSightingDialog(context, p, s),
                                      child: const Text('Review Sighting Lead'),
                                    ),
                                  ),
                                ],
                              ),
                            ),
                          );
                        },
                      ),
                    // Audit Log
                    ListView.separated(
                      padding: const EdgeInsets.all(16),
                      itemCount: p.auditLogs.length,
                      separatorBuilder: (_, __) => const SizedBox(height: 8),
                      itemBuilder: (_, idx) {
                        final log = p.auditLogs[idx];
                        final df = DateFormat('dd MMM, hh:mm a');
                        return Card(
                          child: Padding(
                            padding: const EdgeInsets.all(12),
                            child: Column(
                              crossAxisAlignment: CrossAxisAlignment.start,
                              children: [
                                Row(
                                  mainAxisAlignment: MainAxisAlignment.spaceBetween,
                                  children: [
                                    Text(log.action, style: const TextStyle(fontWeight: FontWeight.w700, color: BwpColors.emeraldPrimary)),
                                    Text(df.format(DateTime.fromMillisecondsSinceEpoch(log.timestamp)),
                                        style: const TextStyle(fontSize: 11.5, color: BwpColors.civicTextSecondary)),
                                  ],
                                ),
                                Text('${log.actorName} (${log.actorRole.shortBadge}) • Target: ${log.targetId}',
                                    style: const TextStyle(fontSize: 12.5, fontWeight: FontWeight.w600)),
                                Text(log.details, style: const TextStyle(fontSize: 12, color: BwpColors.civicTextSecondary)),
                              ],
                            ),
                          ),
                        );
                      },
                    ),
                  ],
                ),
              ),
            ],
          ),
        ),
      ),
    );
  }

  void _showUpdateComplaintDialog(BuildContext context, AppProvider p, ComplaintModel cmp) {
    ComplaintStatusStage stage = cmp.status;
    final deptCtrl = TextEditingController(text: cmp.assignedDepartment);
    final supCtrl = TextEditingController(text: cmp.supervisorDisplayName);
    final estCtrl = TextEditingController(text: cmp.estimatedCompletionDate ?? '');
    final noteCtrl = TextEditingController();
    String? afterPhoto = cmp.afterPhotoUri;

    showDialog(
      context: context,
      builder: (ctx) => StatefulBuilder(
        builder: (ctx, setState) => AlertDialog(
          title: Text('Update ${cmp.trackingId}'),
          content: SingleChildScrollView(
            child: Column(
              mainAxisSize: MainAxisSize.min,
              children: [
                DropdownButtonFormField<ComplaintStatusStage>(
                  value: stage,
                  isExpanded: true,
                  decoration: const InputDecoration(labelText: '9-Stage Status'),
                  items: ComplaintStatusStage.values
                      .map((s) => DropdownMenuItem(value: s, child: Text('${s.stageNumber}. ${s.label} (${s.defaultProgress}%)')))
                      .toList(),
                  onChanged: (v) {
                    if (v != null) setState(() => stage = v);
                  },
                ),
                const SizedBox(height: 8),
                TextField(controller: deptCtrl, decoration: const InputDecoration(labelText: 'Assigned Department')),
                const SizedBox(height: 8),
                TextField(controller: supCtrl, decoration: const InputDecoration(labelText: 'Supervisor / Contractor')),
                const SizedBox(height: 8),
                TextField(controller: estCtrl, decoration: const InputDecoration(labelText: 'Estimated Date')),
                const SizedBox(height: 8),
                TextField(controller: noteCtrl, maxLines: 2, decoration: const InputDecoration(labelText: 'Progress Update Note')),
                const SizedBox(height: 8),
                OutlinedButton.icon(
                  onPressed: () async {
                    final img = await ImagePicker().pickImage(source: ImageSource.gallery, imageQuality: 80);
                    if (img != null) setState(() => afterPhoto = img.path);
                  },
                  icon: const Icon(Icons.photo_camera),
                  label: Text(afterPhoto == null ? 'Attach After-Work Photo' : 'After Photo Attached'),
                ),
              ],
            ),
          ),
          actions: [
            TextButton(onPressed: () => Navigator.pop(ctx), child: const Text('Cancel')),
            FilledButton(
              onPressed: () async {
                await p.updateComplaintStatus(
                  trackingId: cmp.trackingId,
                  newStage: stage,
                  department: deptCtrl.text,
                  supervisorName: supCtrl.text,
                  estimatedDate: estCtrl.text.trim().isEmpty ? null : estCtrl.text.trim(),
                  afterPhotoUri: afterPhoto,
                  updateNote: noteCtrl.text,
                );
                if (ctx.mounted) Navigator.pop(ctx);
              },
              child: const Text('Save'),
            ),
          ],
        ),
      ),
    );
  }

  void _showUpdateTheftDialog(BuildContext context, AppProvider p, TheftReportModel r) {
    TheftStatusStage stage = r.status;
    bool verified = r.isOfficiallyVerified;
    bool flagged = r.isFlagged;
    final officers = p.demoUsers.where((u) => u.role == UserRole.policeOfficer || u.role == UserRole.policeAdmin).toList();
    UserModel? officer = officers.where((o) => o.id == r.assignedOfficerId).firstOrNull ?? officers.firstOrNull;
    final privNoteCtrl = TextEditingController(text: r.privateInvestigationNotes);
    final pubNoteCtrl = TextEditingController();
    String? recPhoto = r.recoveredPhotoUri;

    showDialog(
      context: context,
      builder: (ctx) => StatefulBuilder(
        builder: (ctx, setState) => AlertDialog(
          title: Text('Police Case (${r.caseId})'),
          content: SingleChildScrollView(
            child: Column(
              mainAxisSize: MainAxisSize.min,
              children: [
                CheckboxListTile(
                  value: verified,
                  onChanged: (v) => setState(() => verified = v ?? false),
                  title: const Text('Officially Verify Report'),
                ),
                CheckboxListTile(
                  value: flagged,
                  onChanged: (v) => setState(() => flagged = v ?? false),
                  title: const Text('Flag Duplicate / Invalid'),
                ),
                DropdownButtonFormField<TheftStatusStage>(
                  value: stage,
                  isExpanded: true,
                  decoration: const InputDecoration(labelText: 'Case Stage'),
                  items: TheftStatusStage.values.map((s) => DropdownMenuItem(value: s, child: Text('${s.stageNumber}. ${s.label}'))).toList(),
                  onChanged: (v) {
                    if (v != null) setState(() => stage = v);
                  },
                ),
                const SizedBox(height: 8),
                if (officers.isNotEmpty)
                  DropdownButtonFormField<UserModel>(
                    value: officer,
                    isExpanded: true,
                    decoration: const InputDecoration(labelText: 'Assign Officer'),
                    items: officers.map((o) => DropdownMenuItem(value: o, child: Text(o.publicDisplayName))).toList(),
                    onChanged: (v) => setState(() => officer = v),
                  ),
                const SizedBox(height: 8),
                TextField(controller: privNoteCtrl, maxLines: 2, decoration: const InputDecoration(labelText: 'Private Investigation Notes')),
                const SizedBox(height: 8),
                TextField(controller: pubNoteCtrl, maxLines: 2, decoration: const InputDecoration(labelText: 'Public / Victim Update')),
                const SizedBox(height: 8),
                OutlinedButton.icon(
                  onPressed: () async {
                    final img = await ImagePicker().pickImage(source: ImageSource.gallery, imageQuality: 80);
                    if (img != null) setState(() => recPhoto = img.path);
                  },
                  icon: const Icon(Icons.photo_camera),
                  label: Text(recPhoto == null ? 'Upload Recovered Photo' : 'Recovered Photo Attached'),
                ),
              ],
            ),
          ),
          actions: [
            TextButton(onPressed: () => Navigator.pop(ctx), child: const Text('Cancel')),
            FilledButton(
              onPressed: () async {
                await p.updateTheftByPolice(
                  caseId: r.caseId,
                  newStage: stage,
                  verified: verified,
                  flagged: flagged,
                  assignedOfficerId: officer?.id,
                  assignedOfficerName: officer?.publicDisplayName,
                  privateNote: privNoteCtrl.text,
                  publicUpdate: pubNoteCtrl.text,
                  recoveredPhotoUri: recPhoto,
                );
                if (ctx.mounted) Navigator.pop(ctx);
              },
              child: const Text('Apply Update'),
            ),
          ],
        ),
      ),
    );
  }

  void _showReviewSightingDialog(BuildContext context, AppProvider p, SightingModel s) {
    SightingVerificationStatus status = s.verificationStatus;
    final noteCtrl = TextEditingController(text: s.officerNote);
    showDialog(
      context: context,
      builder: (ctx) => StatefulBuilder(
        builder: (ctx, setState) => AlertDialog(
          title: Text('Review Sighting (${s.theftCaseId})'),
          content: Column(
            mainAxisSize: MainAxisSize.min,
            children: [
              DropdownButtonFormField<SightingVerificationStatus>(
                value: status,
                isExpanded: true,
                items: SightingVerificationStatus.values.map((v) => DropdownMenuItem(value: v, child: Text(v.label))).toList(),
                onChanged: (v) {
                  if (v != null) setState(() => status = v);
                },
              ),
              const SizedBox(height: 8),
              TextField(controller: noteCtrl, maxLines: 2, decoration: const InputDecoration(labelText: 'Officer Note')),
            ],
          ),
          actions: [
            TextButton(onPressed: () => Navigator.pop(ctx), child: const Text('Cancel')),
            FilledButton(
              onPressed: () async {
                if (s.id != null) {
                  await p.reviewSighting(sightingId: s.id!, status: status, officerNote: noteCtrl.text);
                }
                if (ctx.mounted) Navigator.pop(ctx);
              },
              child: const Text('Save'),
            ),
          ],
        ),
      ),
    );
  }
}

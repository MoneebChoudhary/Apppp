import 'package:flutter/material.dart';
import 'package:provider/provider.dart';
import '../providers/app_provider.dart';
import '../theme/app_theme.dart';
import '../widgets/common_widgets.dart';

class HomeScreen extends StatefulWidget {
  final VoidCallback onOpenSubmitComplaint;
  final VoidCallback onOpenCivicList;
  final VoidCallback onOpenReportTheft;
  final VoidCallback onOpenAlertsHub;
  final void Function(String mode) onOpenMap;
  final VoidCallback onOpenAqi;
  final VoidCallback onOpenStats;
  final VoidCallback onOpenOperationsConsole;
  final void Function(String trackingId) onOpenComplaintDetail;
  final void Function(String caseId) onOpenTheftDetail;
  final VoidCallback onOpenNotifications;

  const HomeScreen({
    super.key,
    required this.onOpenSubmitComplaint,
    required this.onOpenCivicList,
    required this.onOpenReportTheft,
    required this.onOpenAlertsHub,
    required this.onOpenMap,
    required this.onOpenAqi,
    required this.onOpenStats,
    required this.onOpenOperationsConsole,
    required this.onOpenComplaintDetail,
    required this.onOpenTheftDetail,
    required this.onOpenNotifications,
  });

  @override
  State<HomeScreen> createState() => _HomeScreenState();
}

class _HomeScreenState extends State<HomeScreen> {
  final _trackCtrl = TextEditingController();
  String? _lookupError;

  @override
  void dispose() {
    _trackCtrl.dispose();
    super.dispose();
  }

  @override
  Widget build(BuildContext context) {
    final p = context.watch<AppProvider>();
    final user = p.currentUser!;

    return Center(
      child: ConstrainedBox(
        constraints: const BoxConstraints(maxWidth: 840),
        child: ListView(
          padding: const EdgeInsets.all(16),
          children: [
            Row(
              children: [
                Expanded(
                  child: Column(
                    crossAxisAlignment: CrossAxisAlignment.start,
                    children: [
                      Text(
                        'Assalam-o-Alaikum, ${user.fullName.split(' (').first}',
                        style: const TextStyle(fontSize: 20, fontWeight: FontWeight.w700),
                      ),
                      Text(
                        'Bahawalpur Civic & Public Safety Portal • ${user.role.displayName}',
                        style: const TextStyle(fontSize: 12.5, color: BwpColors.civicTextSecondary),
                      ),
                    ],
                  ),
                ),
                if (user.role.isMunicipalStaff || user.role.isPoliceStaff || user.role.isSuperAdmin)
                  OutlinedButton.icon(
                    onPressed: widget.onOpenOperationsConsole,
                    icon: const Icon(Icons.admin_panel_settings, size: 18),
                    label: const Text('Console'),
                  ),
              ],
            ),
            const SizedBox(height: 12),

            // Quick Tracking Search
            Row(
              children: [
                Expanded(
                  child: TextField(
                    controller: _trackCtrl,
                    onChanged: (_) => setState(() => _lookupError = null),
                    decoration: const InputDecoration(
                      hintText: 'Track ID (e.g. BWP-CMP-1001 or BWP-TH-0001)',
                      prefixIcon: Icon(Icons.search),
                    ),
                  ),
                ),
                const SizedBox(width: 8),
                SizedBox(
                  height: 52,
                  child: FilledButton(
                    onPressed: () {
                      final code = _trackCtrl.text.trim().toUpperCase();
                      if (code.startsWith('BWP-CMP-') && p.complaints.any((c) => c.trackingId == code)) {
                        widget.onOpenComplaintDetail(code);
                      } else if (code.startsWith('BWP-TH-') && p.publicAlerts.any((a) => a.caseId == code)) {
                        widget.onOpenTheftDetail(code);
                      } else {
                        setState(() => _lookupError = "No record found for '$code'. Try BWP-CMP-1001 or BWP-TH-0001.");
                      }
                    },
                    child: const Text('Track'),
                  ),
                ),
              ],
            ),
            if (_lookupError != null)
              Padding(
                padding: const EdgeInsets.only(top: 6),
                child: Text(_lookupError!, style: const TextStyle(color: BwpColors.crimsonEmergency, fontSize: 12.5)),
              ),
            const SizedBox(height: 18),

            const Text('Core City Platforms', style: TextStyle(fontSize: 16, fontWeight: FontWeight.w700)),
            const SizedBox(height: 8),

            // System A Card
            Container(
              padding: const EdgeInsets.all(16),
              decoration: BoxDecoration(
                borderRadius: BorderRadius.circular(20),
                gradient: const LinearGradient(colors: [Color(0xFF04522B), BwpColors.emeraldPrimary]),
              ),
              child: Column(
                crossAxisAlignment: CrossAxisAlignment.start,
                children: [
                  const StatusPill(
                    text: 'SYSTEM A • MUNICIPAL SERVICES',
                    containerColor: Color(0x33FFFFFF),
                    contentColor: Colors.white,
                  ),
                  const SizedBox(height: 8),
                  const Text('Civic Services & Complaints', style: TextStyle(fontSize: 19, fontWeight: FontWeight.w700, color: Colors.white)),
                  const Text(
                    'Report manhole covers, sewage, roads, streetlights & track 9-stage repairs.',
                    style: TextStyle(fontSize: 12.5, color: Colors.white70),
                  ),
                  const SizedBox(height: 12),
                  Wrap(
                    spacing: 8,
                    runSpacing: 8,
                    children: [
                      FilledButton.icon(
                        style: FilledButton.styleFrom(backgroundColor: Colors.white, foregroundColor: BwpColors.emeraldPrimary),
                        onPressed: widget.onOpenSubmitComplaint,
                        icon: const Icon(Icons.add_circle, size: 17),
                        label: const Text('New Complaint'),
                      ),
                      OutlinedButton(
                        style: OutlinedButton.styleFrom(
                          foregroundColor: Colors.white,
                          side: const BorderSide(color: Colors.white54),
                        ),
                        onPressed: widget.onOpenCivicList,
                        child: Text('Track All (${p.totalComplaints})'),
                      ),
                    ],
                  ),
                ],
              ),
            ),
            const SizedBox(height: 12),

            // System B Card
            Container(
              padding: const EdgeInsets.all(16),
              decoration: BoxDecoration(
                borderRadius: BorderRadius.circular(20),
                gradient: const LinearGradient(colors: [Color(0xFF102542), BwpColors.slateSecondary]),
              ),
              child: Column(
                crossAxisAlignment: CrossAxisAlignment.start,
                children: [
                  const StatusPill(
                    text: 'SYSTEM B • PUBLIC SAFETY & AUTO POLICE STATION',
                    containerColor: Color(0x44F59E0B),
                    contentColor: Color(0xFFFDE68A),
                  ),
                  const SizedBox(height: 8),
                  const Text('Public Safety & Theft Reporting', style: TextStyle(fontSize: 19, fontWeight: FontWeight.w700, color: Colors.white)),
                  const Text(
                    'Report stolen vehicles/phones (even from a borrowed phone) with online Police Station auto-selection.',
                    style: TextStyle(fontSize: 12.5, color: Colors.white70),
                  ),
                  const SizedBox(height: 12),
                  Wrap(
                    spacing: 8,
                    runSpacing: 8,
                    children: [
                      FilledButton.icon(
                        style: FilledButton.styleFrom(backgroundColor: BwpColors.amberAlert, foregroundColor: Colors.white),
                        onPressed: widget.onOpenReportTheft,
                        icon: const Icon(Icons.security, size: 17),
                        label: const Text('Report Stolen Property'),
                      ),
                      OutlinedButton(
                        style: OutlinedButton.styleFrom(
                          foregroundColor: Colors.white,
                          side: const BorderSide(color: Colors.white54),
                        ),
                        onPressed: widget.onOpenAlertsHub,
                        child: Text('Alerts (${p.activeTheftReports})'),
                      ),
                    ],
                  ),
                ],
              ),
            ),
            const SizedBox(height: 16),

            // Dashboard Stats Row
            const Text('Bahawalpur Live Operations Summary (Demo Data)', style: TextStyle(fontSize: 16, fontWeight: FontWeight.w700)),
            const SizedBox(height: 8),
            SizedBox(
              height: 102,
              child: ListView(
                scrollDirection: Axis.horizontal,
                children: [
                  _StatTile('Total Complaints', '${p.totalComplaints}', Icons.assignment, BwpColors.emeraldPrimary),
                  _StatTile('Pending', '${p.pendingComplaints}', Icons.report_problem, BwpColors.crimsonEmergency),
                  _StatTile('Under Review', '${p.underReviewComplaints}', Icons.campaign, BwpColors.amberAlert),
                  _StatTile('Active Work', '${p.activeWorkComplaints}', Icons.engineering, BwpColors.slateSecondary),
                  _StatTile('Resolved', '${p.resolvedComplaints}', Icons.check_circle, BwpColors.emeraldPrimary),
                  _StatTile('Active Theft Cases', '${p.activeTheftReports}', Icons.two_wheeler, BwpColors.crimsonEmergency),
                ],
              ),
            ),
            const SizedBox(height: 14),

            // Quick Shortcuts
            Row(
              children: [
                Expanded(
                  child: _ShortcutTile(
                    title: 'City Map',
                    subtitle: 'OSM Pins',
                    icon: Icons.map,
                    bg: BwpColors.emeraldContainer,
                    fg: BwpColors.emeraldOnContainer,
                    onTap: () => widget.onOpenMap('CIVIC'),
                  ),
                ),
                const SizedBox(width: 8),
                Expanded(
                  child: _ShortcutTile(
                    title: 'Bahawalpur AQI',
                    subtitle: p.aqiLoading
                        ? 'Loading...'
                        : 'AQI ${p.aqiSnapshot?.usAqi ?? 128} • ${p.aqiSnapshot?.isLiveApi == true ? "Live" : "Sample"}',
                    icon: Icons.air,
                    bg: BwpColors.slateContainer,
                    fg: BwpColors.slateOnContainer,
                    onTap: widget.onOpenAqi,
                  ),
                ),
                const SizedBox(width: 8),
                Expanded(
                  child: _ShortcutTile(
                    title: 'Public Stats',
                    subtitle: 'Transparency',
                    icon: Icons.analytics,
                    bg: BwpColors.amberContainer,
                    fg: BwpColors.amberOnContainer,
                    onTap: widget.onOpenStats,
                  ),
                ),
              ],
            ),
            const SizedBox(height: 18),

            // Alerts Preview
            Row(
              mainAxisAlignment: MainAxisAlignment.spaceBetween,
              children: [
                const Text('Nearby Stolen Property Alerts', style: TextStyle(fontSize: 16, fontWeight: FontWeight.w700)),
                TextButton(onPressed: widget.onOpenAlertsHub, child: const Text('View All')),
              ],
            ),
            ...p.publicAlerts.take(2).map((alert) => Card(
                  margin: const EdgeInsets.only(bottom: 10),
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
                          const SizedBox(height: 6),
                          Text(
                            'STOLEN ${alert.category.label.toUpperCase()}: ${alert.itemTitle}',
                            style: const TextStyle(fontWeight: FontWeight.w700, color: BwpColors.crimsonEmergency),
                          ),
                          const SizedBox(height: 2),
                          Text(
                            'Area: ${alert.lastKnownArea} • ${alert.policeStation}',
                            style: const TextStyle(fontSize: 12.5, color: BwpColors.civicTextSecondary),
                          ),
                        ],
                      ),
                    ),
                  ),
                )),

            // Recent Civic Complaints
            Row(
              mainAxisAlignment: MainAxisAlignment.spaceBetween,
              children: [
                const Text('Recently Updated Civic Cases', style: TextStyle(fontSize: 16, fontWeight: FontWeight.w700)),
                TextButton(onPressed: widget.onOpenCivicList, child: const Text('All Issues')),
              ],
            ),
            ...p.complaints.take(3).map((cmp) => Card(
                  margin: const EdgeInsets.only(bottom: 10),
                  child: InkWell(
                    borderRadius: BorderRadius.circular(18),
                    onTap: () => widget.onOpenComplaintDetail(cmp.trackingId),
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
                          Text(cmp.title, style: const TextStyle(fontWeight: FontWeight.w600)),
                          Text(
                            '${cmp.areaName} • ${cmp.assignedDepartment} • ${cmp.progressPercent}%',
                            style: const TextStyle(fontSize: 12.5, color: BwpColors.civicTextSecondary),
                          ),
                        ],
                      ),
                    ),
                  ),
                )),

            if (p.visibleNotifications.isNotEmpty) ...[
              Row(
                mainAxisAlignment: MainAxisAlignment.spaceBetween,
                children: [
                  const Text('Recent Notifications', style: TextStyle(fontSize: 16, fontWeight: FontWeight.w700)),
                  TextButton(onPressed: widget.onOpenNotifications, child: const Text('Open Inbox')),
                ],
              ),
              ...p.visibleNotifications.take(2).map((n) => Card(
                    margin: const EdgeInsets.only(bottom: 8),
                    child: ListTile(
                      leading: Icon(
                        Icons.notifications_active,
                        color: n.isRead ? BwpColors.civicTextSecondary : BwpColors.emeraldPrimary,
                      ),
                      title: Text(n.title, maxLines: 1, overflow: TextOverflow.ellipsis, style: const TextStyle(fontWeight: FontWeight.w600, fontSize: 13.5)),
                      subtitle: Text(n.message, maxLines: 2, overflow: TextOverflow.ellipsis, style: const TextStyle(fontSize: 12)),
                      onTap: widget.onOpenNotifications,
                    ),
                  )),
            ],
          ],
        ),
      ),
    );
  }
}

class _StatTile extends StatelessWidget {
  final String label;
  final String value;
  final IconData icon;
  final Color color;

  const _StatTile(this.label, this.value, this.icon, this.color);

  @override
  Widget build(BuildContext context) {
    return Container(
      width: 132,
      margin: const EdgeInsets.only(right: 10),
      padding: const EdgeInsets.all(12),
      decoration: BoxDecoration(
        color: BwpColors.civicSurface,
        borderRadius: BorderRadius.circular(16),
        border: Border.all(color: BwpColors.civicOutline.withValues(alpha: 0.45)),
      ),
      child: Column(
        crossAxisAlignment: CrossAxisAlignment.start,
        mainAxisAlignment: MainAxisAlignment.spaceBetween,
        children: [
          Icon(icon, color: color, size: 20),
          Text(value, style: TextStyle(fontSize: 22, fontWeight: FontWeight.w800, color: color)),
          Text(label, maxLines: 1, overflow: TextOverflow.ellipsis, style: const TextStyle(fontSize: 11.5, color: BwpColors.civicTextSecondary)),
        ],
      ),
    );
  }
}

class _ShortcutTile extends StatelessWidget {
  final String title;
  final String subtitle;
  final IconData icon;
  final Color bg;
  final Color fg;
  final VoidCallback onTap;

  const _ShortcutTile({
    required this.title,
    required this.subtitle,
    required this.icon,
    required this.bg,
    required this.fg,
    required this.onTap,
  });

  @override
  Widget build(BuildContext context) {
    return InkWell(
      borderRadius: BorderRadius.circular(16),
      onTap: onTap,
      child: Container(
        padding: const EdgeInsets.all(12),
        decoration: BoxDecoration(color: bg, borderRadius: BorderRadius.circular(16)),
        child: Column(
          crossAxisAlignment: CrossAxisAlignment.start,
          children: [
            Icon(icon, color: fg, size: 22),
            const SizedBox(height: 8),
            Text(title, maxLines: 1, overflow: TextOverflow.ellipsis, style: TextStyle(fontWeight: FontWeight.w700, color: fg, fontSize: 13.5)),
            Text(subtitle, maxLines: 1, overflow: TextOverflow.ellipsis, style: TextStyle(color: fg.withValues(alpha: 0.85), fontSize: 11)),
          ],
        ),
      ),
    );
  }
}

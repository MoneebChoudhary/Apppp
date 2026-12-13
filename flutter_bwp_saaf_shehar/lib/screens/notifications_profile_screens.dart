import 'package:flutter/material.dart';
import 'package:intl/intl.dart';
import 'package:provider/provider.dart';
import '../providers/app_provider.dart';
import '../theme/app_theme.dart';
import '../widgets/common_widgets.dart';

class NotificationsScreen extends StatelessWidget {
  final void Function(String trackingId) onOpenComplaint;
  final void Function(String caseId) onOpenTheft;

  const NotificationsScreen({
    super.key,
    required this.onOpenComplaint,
    required this.onOpenTheft,
  });

  @override
  Widget build(BuildContext context) {
    final p = context.watch<AppProvider>();
    final items = p.visibleNotifications;
    final df = DateFormat('dd MMM, hh:mm a');

    return Scaffold(
      appBar: AppBar(
        title: Text('Notifications (${items.length})'),
        actions: [
          if (items.any((n) => !n.isRead))
            TextButton.icon(
              onPressed: p.markAllNotificationsRead,
              icon: const Icon(Icons.done_all, size: 18),
              label: const Text('Mark all read'),
            ),
        ],
      ),
      body: items.isEmpty
          ? const Center(child: Text('No notifications yet.'))
          : Center(
              child: ConstrainedBox(
                constraints: const BoxConstraints(maxWidth: 760),
                child: ListView.separated(
                  padding: const EdgeInsets.all(16),
                  itemCount: items.length,
                  separatorBuilder: (_, __) => const SizedBox(height: 8),
                  itemBuilder: (_, idx) {
                    final n = items[idx];
                    return Card(
                      color: n.isRead ? BwpColors.civicSurface : BwpColors.emeraldContainer.withValues(alpha: 0.35),
                      child: ListTile(
                        leading: Icon(
                          n.categoryTag == 'ALERT'
                              ? Icons.campaign
                              : n.categoryTag == 'THEFT'
                                  ? Icons.security
                                  : Icons.notifications,
                          color: n.categoryTag == 'ALERT' ? BwpColors.crimsonEmergency : BwpColors.emeraldPrimary,
                        ),
                        title: Text(n.title, style: TextStyle(fontWeight: n.isRead ? FontWeight.w600 : FontWeight.w800, fontSize: 14)),
                        subtitle: Text('${n.message}\n${df.format(DateTime.fromMillisecondsSinceEpoch(n.createdAt))}',
                            style: const TextStyle(fontSize: 12)),
                        isThreeLine: true,
                        onTap: () {
                          if (n.id != null) p.markNotificationRead(n.id!);
                          final ref = n.referenceId;
                          if (ref != null) {
                            if (ref.startsWith('BWP-CMP-')) onOpenComplaint(ref);
                            if (ref.startsWith('BWP-TH-')) onOpenTheft(ref);
                          }
                        },
                      ),
                    );
                  },
                ),
              ),
            ),
    );
  }
}

class AccountProfileScreen extends StatelessWidget {
  final VoidCallback onOpenStats;
  final VoidCallback onOpenAqi;
  final VoidCallback onOpenRoleSwitcher;

  const AccountProfileScreen({
    super.key,
    required this.onOpenStats,
    required this.onOpenAqi,
    required this.onOpenRoleSwitcher,
  });

  @override
  Widget build(BuildContext context) {
    final p = context.watch<AppProvider>();
    final user = p.currentUser!;

    return Center(
      child: ConstrainedBox(
        constraints: const BoxConstraints(maxWidth: 640),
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
                      children: [
                        Container(
                          width: 48,
                          height: 48,
                          decoration: BoxDecoration(color: BwpColors.emeraldContainer, borderRadius: BorderRadius.circular(14)),
                          child: const Icon(Icons.person, color: BwpColors.emeraldOnContainer),
                        ),
                        const SizedBox(width: 12),
                        Expanded(
                          child: Column(
                            crossAxisAlignment: CrossAxisAlignment.start,
                            children: [
                              Text(user.fullName, style: const TextStyle(fontSize: 17, fontWeight: FontWeight.w700)),
                              Text(user.role.displayName, style: const TextStyle(color: BwpColors.emeraldPrimary, fontWeight: FontWeight.w600)),
                            ],
                          ),
                        ),
                      ],
                    ),
                    const Divider(height: 20),
                    _kv('Station / Affiliation', user.departmentOrStation),
                    _kv('Masked Demo CNIC', user.maskedCnic),
                    _kv('Mobile Number (Private)', user.phoneNumber),
                    _kv('Public Display Label', user.publicDisplayName),
                  ],
                ),
              ),
            ),
            const SizedBox(height: 12),
            SizedBox(
              height: 48,
              child: FilledButton.icon(
                onPressed: onOpenRoleSwitcher,
                icon: const Icon(Icons.swap_horiz),
                label: const Text('Switch Active Demo Role'),
              ),
            ),
            const SizedBox(height: 10),
            Row(
              children: [
                Expanded(child: OutlinedButton(onPressed: onOpenStats, child: const Text('Public Safety Stats'))),
                const SizedBox(width: 8),
                Expanded(child: OutlinedButton(onPressed: onOpenAqi, child: const Text('Bahawalpur AQI'))),
              ],
            ),
            const SizedBox(height: 10),
            SizedBox(
              height: 48,
              child: OutlinedButton.icon(
                style: OutlinedButton.styleFrom(foregroundColor: BwpColors.crimsonEmergency),
                onPressed: p.logout,
                icon: const Icon(Icons.logout),
                label: const Text('Sign Out'),
              ),
            ),
          ],
        ),
      ),
    );
  }

  Widget _kv(String k, String v) => Padding(
        padding: const EdgeInsets.only(bottom: 6),
        child: Row(
          children: [
            Expanded(flex: 4, child: Text(k, style: const TextStyle(fontSize: 12.5, color: BwpColors.civicTextSecondary))),
            Expanded(flex: 6, child: Text(v, style: const TextStyle(fontSize: 12.5, fontWeight: FontWeight.w600))),
          ],
        ),
      );
}

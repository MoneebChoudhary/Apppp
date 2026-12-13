import 'dart:io';
import 'package:flutter/material.dart';
import 'package:provider/provider.dart';
import '../models/app_models.dart';
import '../providers/app_provider.dart';
import '../theme/app_theme.dart';

class StatusPill extends StatelessWidget {
  final String text;
  final Color containerColor;
  final Color contentColor;

  const StatusPill({
    super.key,
    required this.text,
    required this.containerColor,
    required this.contentColor,
  });

  @override
  Widget build(BuildContext context) {
    return Container(
      padding: const EdgeInsets.symmetric(horizontal: 10, vertical: 4),
      decoration: BoxDecoration(
        color: containerColor,
        borderRadius: BorderRadius.circular(50),
      ),
      child: Text(
        text,
        maxLines: 1,
        overflow: TextOverflow.ellipsis,
        style: TextStyle(
          fontSize: 11,
          fontWeight: FontWeight.w600,
          color: contentColor,
        ),
      ),
    );
  }
}

class MonoTrackingPill extends StatelessWidget {
  final String id;
  const MonoTrackingPill(this.id, {super.key});

  @override
  Widget build(BuildContext context) {
    return Container(
      padding: const EdgeInsets.symmetric(horizontal: 8, vertical: 4),
      decoration: BoxDecoration(
        color: BwpColors.civicSurfaceVariant,
        borderRadius: BorderRadius.circular(8),
      ),
      child: Text(
        id,
        style: const TextStyle(
          fontFamily: 'monospace',
          fontSize: 12,
          fontWeight: FontWeight.w700,
          color: BwpColors.civicTextSecondary,
        ),
      ),
    );
  }
}

class ComplaintStatusBadge extends StatelessWidget {
  final ComplaintStatusStage stage;
  const ComplaintStatusBadge(this.stage, {super.key});

  @override
  Widget build(BuildContext context) {
    Color bg = BwpColors.crimsonContainer;
    Color fg = BwpColors.crimsonOnContainer;
    if (stage.isResolved) {
      bg = BwpColors.emeraldContainer;
      fg = BwpColors.emeraldOnContainer;
    } else if (stage.isActiveWork) {
      bg = BwpColors.slateContainer;
      fg = BwpColors.slateOnContainer;
    } else if (stage.isUnderReview) {
      bg = BwpColors.amberContainer;
      fg = BwpColors.amberOnContainer;
    }
    return StatusPill(text: stage.label, containerColor: bg, contentColor: fg);
  }
}

class TheftStatusBadge extends StatelessWidget {
  final TheftStatusStage stage;
  const TheftStatusBadge(this.stage, {super.key});

  @override
  Widget build(BuildContext context) {
    Color bg = BwpColors.crimsonContainer;
    Color fg = BwpColors.crimsonOnContainer;
    if (stage == TheftStatusStage.propertyRecovered || stage == TheftStatusStage.caseClosed) {
      bg = BwpColors.emeraldContainer;
      fg = BwpColors.emeraldOnContainer;
    } else if (stage == TheftStatusStage.potentialMatchFound) {
      bg = BwpColors.amberContainer;
      fg = BwpColors.amberOnContainer;
    } else if (stage == TheftStatusStage.investigationInProgress ||
        stage == TheftStatusStage.verified ||
        stage == TheftStatusStage.forwardedToPolice) {
      bg = BwpColors.slateContainer;
      fg = BwpColors.slateOnContainer;
    }
    return StatusPill(text: stage.label, containerColor: bg, contentColor: fg);
  }
}

class SafetyWarningBanner extends StatelessWidget {
  const SafetyWarningBanner({super.key});

  @override
  Widget build(BuildContext context) {
    return Container(
      padding: const EdgeInsets.all(14),
      decoration: BoxDecoration(
        color: BwpColors.crimsonContainer,
        borderRadius: BorderRadius.circular(14),
        border: Border.all(color: BwpColors.crimsonEmergency.withValues(alpha: 0.35)),
      ),
      child: const Row(
        crossAxisAlignment: CrossAxisAlignment.start,
        children: [
          Icon(Icons.warning_amber_rounded, color: BwpColors.crimsonEmergency),
          SizedBox(width: 10),
          Expanded(
            child: Column(
              crossAxisAlignment: CrossAxisAlignment.start,
              children: [
                Text(
                  'Public Safety Rule — Contact Police (15)',
                  style: TextStyle(fontWeight: FontWeight.w700, color: BwpColors.crimsonOnContainer),
                ),
                SizedBox(height: 2),
                Text(
                  'Never chase, confront, detain, or physically approach suspected individuals. Observe safely and report sightings to authorized officers.',
                  style: TextStyle(fontSize: 12.5, color: BwpColors.crimsonOnContainer),
                ),
              ],
            ),
          ),
        ],
      ),
    );
  }
}

class BorrowedDeviceInstructionCard extends StatelessWidget {
  const BorrowedDeviceInstructionCard({super.key});

  @override
  Widget build(BuildContext context) {
    return Container(
      padding: const EdgeInsets.all(14),
      decoration: BoxDecoration(
        color: BwpColors.slateContainer,
        borderRadius: BorderRadius.circular(14),
        border: Border.all(color: BwpColors.slateSecondary.withValues(alpha: 0.3)),
      ),
      child: const Row(
        crossAxisAlignment: CrossAxisAlignment.start,
        children: [
          Icon(Icons.phone_android, color: BwpColors.slateSecondary),
          SizedBox(width: 10),
          Expanded(
            child: Column(
              crossAxisAlignment: CrossAxisAlignment.start,
              children: [
                Text(
                  'Reporting From Someone Else\'s Phone?',
                  style: TextStyle(fontWeight: FontWeight.w700, color: BwpColors.slateOnContainer),
                ),
                SizedBox(height: 2),
                Text(
                  'If your mobile phone has been stolen, you can use another person\'s phone to access your account and submit a report. Your personal information will remain associated with your own account, not the borrowed device.',
                  style: TextStyle(fontSize: 12.5, color: BwpColors.slateOnContainer),
                ),
              ],
            ),
          ),
        ],
      ),
    );
  }
}

class EvidencePhotoPreview extends StatelessWidget {
  final String label;
  final String? photoUri;

  const EvidencePhotoPreview({super.key, required this.label, required this.photoUri});

  @override
  Widget build(BuildContext context) {
    return Container(
      width: double.infinity,
      padding: const EdgeInsets.all(12),
      decoration: BoxDecoration(
        color: BwpColors.civicSurfaceVariant.withValues(alpha: 0.55),
        borderRadius: BorderRadius.circular(12),
        border: Border.all(color: BwpColors.civicOutline),
      ),
      child: photoUri == null
          ? Row(
              children: [
                const Icon(Icons.photo_camera_outlined, color: BwpColors.civicTextSecondary),
                const SizedBox(width: 10),
                Text('$label — No photo attached', style: const TextStyle(fontSize: 13, color: BwpColors.civicTextSecondary)),
              ],
            )
          : photoUri!.startsWith('demo_')
              ? Row(
                  children: [
                    Container(
                      width: 44,
                      height: 44,
                      decoration: BoxDecoration(
                        color: photoUri!.contains('after') ? BwpColors.emeraldContainer : BwpColors.amberContainer,
                        borderRadius: BorderRadius.circular(10),
                      ),
                      child: Icon(
                        Icons.photo_camera,
                        color: photoUri!.contains('after') ? BwpColors.emeraldOnContainer : BwpColors.amberOnContainer,
                      ),
                    ),
                    const SizedBox(width: 12),
                    Expanded(
                      child: Column(
                        crossAxisAlignment: CrossAxisAlignment.start,
                        children: [
                          Text(label, style: const TextStyle(fontWeight: FontWeight.w600, fontSize: 13)),
                          Text(
                            photoUri!.contains('after')
                                ? 'Demo After Photo: Verified Site Cleared'
                                : 'Demo Before Photo: Field Evidence Attached',
                            style: const TextStyle(fontSize: 12, color: BwpColors.civicTextSecondary),
                          ),
                        ],
                      ),
                    ),
                  ],
                )
              : Column(
                  crossAxisAlignment: CrossAxisAlignment.start,
                  children: [
                    Text(label, style: const TextStyle(fontWeight: FontWeight.w600, fontSize: 13)),
                    const SizedBox(height: 8),
                    ClipRRect(
                      borderRadius: BorderRadius.circular(10),
                      child: Image.file(
                        File(photoUri!),
                        height: 160,
                        width: double.infinity,
                        fit: BoxFit.cover,
                        errorBuilder: (_, __, ___) => const Text('Photo saved on device'),
                      ),
                    ),
                  ],
                ),
    );
  }
}

void showQuickRoleSwitcherSheet(BuildContext context, {required VoidCallback onOpenProfile}) {
  final provider = context.read<AppProvider>();
  showModalBottomSheet(
    context: context,
    isScrollControlled: true,
    builder: (ctx) {
      return SafeArea(
        child: Padding(
          padding: const EdgeInsets.fromLTRB(16, 16, 16, 20),
          child: Column(
            mainAxisSize: MainAxisSize.min,
            crossAxisAlignment: CrossAxisAlignment.start,
            children: [
              Row(
                mainAxisAlignment: MainAxisAlignment.spaceBetween,
                children: [
                  const Text('Quick Role Switcher', style: TextStyle(fontSize: 18, fontWeight: FontWeight.w700)),
                  Row(
                    children: [
                      TextButton(
                        onPressed: () {
                          Navigator.pop(ctx);
                          onOpenProfile();
                        },
                        child: const Text('Profile'),
                      ),
                      TextButton(
                        onPressed: () {
                          Navigator.pop(ctx);
                          provider.logout();
                        },
                        child: const Text('Sign Out', style: TextStyle(color: BwpColors.crimsonEmergency)),
                      ),
                    ],
                  ),
                ],
              ),
              const Text(
                'Switch instantly between Citizen, Municipal, and Police demo accounts.',
                style: TextStyle(fontSize: 12.5, color: BwpColors.civicTextSecondary),
              ),
              const SizedBox(height: 12),
              Flexible(
                child: ListView.separated(
                  shrinkWrap: true,
                  itemCount: provider.demoUsers.length,
                  separatorBuilder: (_, __) => const SizedBox(height: 8),
                  itemBuilder: (_, idx) {
                    final u = provider.demoUsers[idx];
                    final selected = provider.currentUser?.id == u.id;
                    return ListTile(
                      shape: RoundedRectangleBorder(
                        borderRadius: BorderRadius.circular(14),
                        side: BorderSide(
                          color: selected ? BwpColors.emeraldPrimary : BwpColors.civicOutline,
                          width: selected ? 1.5 : 1,
                        ),
                      ),
                      tileColor: selected ? BwpColors.emeraldContainer.withValues(alpha: 0.45) : null,
                      leading: Icon(
                        u.role.isPoliceStaff
                            ? Icons.security
                            : u.role.isMunicipalStaff
                                ? Icons.badge
                                : Icons.person,
                        color: selected ? BwpColors.emeraldPrimary : BwpColors.civicTextSecondary,
                      ),
                      title: Text(u.role.displayName, style: const TextStyle(fontWeight: FontWeight.w600)),
                      subtitle: Text('${u.fullName} • ${u.departmentOrStation}', style: const TextStyle(fontSize: 12)),
                      trailing: selected ? const Icon(Icons.check_circle, color: BwpColors.emeraldPrimary) : null,
                      onTap: () {
                        provider.quickLogin(u);
                        Navigator.pop(ctx);
                      },
                    );
                  },
                ),
              ),
            ],
          ),
        ),
      );
    },
  );
}

void showDemoBoundaryDialog(BuildContext context) {
  showDialog(
    context: context,
    builder: (ctx) => AlertDialog(
      title: const Text('Demonstration Mode & Boundaries'),
      content: const SingleChildScrollView(
        child: Column(
          crossAxisAlignment: CrossAxisAlignment.start,
          mainAxisSize: MainAxisSize.min,
          children: [
            Text('Working in Demonstration Mode', style: TextStyle(fontWeight: FontWeight.w700, color: BwpColors.emeraldPrimary)),
            SizedBox(height: 4),
            Text('SQLite persistence, 7 user roles, 14 civic categories, 9-stage repair timelines, borrowed-device theft reporting, sightings, and audit logs.', style: TextStyle(fontSize: 13)),
            SizedBox(height: 12),
            Text('Live Online Integrations', style: TextStyle(fontWeight: FontWeight.w700, color: BwpColors.emeraldPrimary)),
            SizedBox(height: 4),
            Text('OpenStreetMap tiles, Overpass API + Nominatim Police Station auto-selection for pinned theft locations, and Open-Meteo Bahawalpur AQI with offline fallback.', style: TextStyle(fontSize: 13)),
            SizedBox(height: 12),
            Text('Requires Official Partnerships', style: TextStyle(fontWeight: FontWeight.w700, color: BwpColors.amberAlert)),
            SizedBox(height: 4),
            Text('Official Thana jurisdiction (hadood) disputes, NADRA CNIC, PTA IMEI blocking, and official FIR registration require authorized police/government backend APIs.', style: TextStyle(fontSize: 13)),
          ],
        ),
      ),
      actions: [
        TextButton(onPressed: () => Navigator.pop(ctx), child: const Text('Understood')),
      ],
    ),
  );
}

class SimpleHorizontalBarChart extends StatelessWidget {
  final List<MapEntry<String, int>> items;
  final Color barColor;

  const SimpleHorizontalBarChart({super.key, required this.items, this.barColor = BwpColors.emeraldPrimary});

  @override
  Widget build(BuildContext context) {
    final maxVal = items.isEmpty ? 1 : items.map((e) => e.value).reduce((a, b) => a > b ? a : b).clamp(1, 9999);
    return Column(
      children: items.map((e) {
        final fraction = e.value / maxVal;
        return Padding(
          padding: const EdgeInsets.only(bottom: 10),
          child: Column(
            crossAxisAlignment: CrossAxisAlignment.start,
            children: [
              Row(
                mainAxisAlignment: MainAxisAlignment.spaceBetween,
                children: [
                  Expanded(child: Text(e.key, style: const TextStyle(fontSize: 12.5), overflow: TextOverflow.ellipsis)),
                  Text('${e.value}', style: TextStyle(fontFamily: 'monospace', fontWeight: FontWeight.w700, color: barColor)),
                ],
              ),
              const SizedBox(height: 4),
              ClipRRect(
                borderRadius: BorderRadius.circular(8),
                child: LinearProgressIndicator(
                  value: fraction,
                  minHeight: 9,
                  backgroundColor: barColor.withValues(alpha: 0.14),
                  color: barColor,
                ),
              ),
            ],
          ),
        );
      }).toList(),
    );
  }
}

class SimpleTrendLineChart extends StatelessWidget {
  final List<String> labels;
  final List<int> values;
  final Color lineColor;

  const SimpleTrendLineChart({
    super.key,
    required this.labels,
    required this.values,
    this.lineColor = BwpColors.emeraldPrimary,
  });

  @override
  Widget build(BuildContext context) {
    return Column(
      children: [
        SizedBox(
          height: 120,
          width: double.infinity,
          child: CustomPaint(
            painter: _TrendPainter(values: values, color: lineColor),
          ),
        ),
        const Divider(),
        Row(
          mainAxisAlignment: MainAxisAlignment.spaceBetween,
          children: labels.map((l) => Text(l, style: const TextStyle(fontSize: 11, color: BwpColors.civicTextSecondary))).toList(),
        ),
      ],
    );
  }
}

class _TrendPainter extends CustomPainter {
  final List<int> values;
  final Color color;
  _TrendPainter({required this.values, required this.color});

  @override
  void paint(Canvas canvas, Size size) {
    if (values.isEmpty) return;
    final maxVal = values.reduce((a, b) => a > b ? a : b);
    final minVal = values.reduce((a, b) => a < b ? a : b);
    final range = (maxVal - minVal).clamp(1, 99999);
    final stepX = values.length > 1 ? size.width / (values.length - 1) : size.width;
    final path = Path();
    final pts = <Offset>[];
    for (int i = 0; i < values.length; i++) {
      final x = i * stepX;
      final norm = (values[i] - minVal) / range;
      final y = size.height - (norm * size.height * 0.78) - (size.height * 0.1);
      pts.add(Offset(x, y));
      if (i == 0) {
        path.moveTo(x, y);
      } else {
        path.lineTo(x, y);
      }
    }
    final paint = Paint()
      ..color = color
      ..strokeWidth = 3
      ..style = PaintingStyle.stroke
      ..strokeCap = StrokeCap.round;
    canvas.drawPath(path, paint);

    final whitePaint = Paint()..color = Colors.white;
    final dotPaint = Paint()..color = color;
    for (final pt in pts) {
      canvas.drawCircle(pt, 5, whitePaint);
      canvas.drawCircle(pt, 3.5, dotPaint);
    }
  }

  @override
  bool shouldRepaint(covariant _TrendPainter oldDelegate) => oldDelegate.values != values || oldDelegate.color != color;
}

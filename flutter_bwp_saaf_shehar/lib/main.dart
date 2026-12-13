import 'package:flutter/material.dart';
import 'package:provider/provider.dart';
import 'providers/app_provider.dart';
import 'screens/auth_screen.dart';
import 'screens/civic_screens.dart';
import 'screens/home_screen.dart';
import 'screens/map_screen.dart';
import 'screens/notifications_profile_screens.dart';
import 'screens/operations_console_screen.dart';
import 'screens/stats_aqi_screens.dart';
import 'screens/theft_screens.dart';
import 'theme/app_theme.dart';
import 'widgets/common_widgets.dart';

void main() {
  WidgetsFlutterBinding.ensureInitialized();
  runApp(
    ChangeNotifierProvider(
      create: (_) => AppProvider()..init(),
      child: const BwpSaafSheharApp(),
    ),
  );
}

class BwpSaafSheharApp extends StatelessWidget {
  const BwpSaafSheharApp({super.key});

  @override
  Widget build(BuildContext context) {
    return MaterialApp(
      title: 'BWP Saaf Shehar',
      debugShowCheckedModeBanner: false,
      theme: BwpTheme.light(),
      home: const _RootGate(),
    );
  }
}

class _RootGate extends StatelessWidget {
  const _RootGate();

  @override
  Widget build(BuildContext context) {
    final p = context.watch<AppProvider>();
    if (!p.isInitialized) {
      return const Scaffold(
        body: Center(
          child: Column(
            mainAxisSize: MainAxisSize.min,
            children: [
              CircularProgressIndicator(color: BwpColors.emeraldPrimary),
              SizedBox(height: 12),
              Text('Loading BWP Saaf Shehar...'),
            ],
          ),
        ),
      );
    }
    if (p.currentUser == null) {
      return const AuthScreen();
    }
    return const _MainShell();
  }
}

class _MainShell extends StatefulWidget {
  const _MainShell();

  @override
  State<_MainShell> createState() => _MainShellState();
}

class _MainShellState extends State<_MainShell> {
  int _index = 0;
  String _mapInitialMode = 'CIVIC';

  void _openComplaintDetail(String id) {
    Navigator.of(context).push(MaterialPageRoute(builder: (_) => ComplaintDetailScreen(trackingId: id)));
  }

  void _openTheftDetail(String id) {
    Navigator.of(context).push(MaterialPageRoute(builder: (_) => TheftDetailScreen(caseId: id)));
  }

  void _openSubmitComplaint() {
    Navigator.of(context).push(
      MaterialPageRoute(
        builder: (ctx) => SubmitComplaintScreen(
          onSubmitted: (trackingId) {
            Navigator.of(ctx).pushReplacement(
              MaterialPageRoute(builder: (_) => ComplaintDetailScreen(trackingId: trackingId)),
            );
          },
        ),
      ),
    );
  }

  void _openReportTheft() {
    Navigator.of(context).push(
      MaterialPageRoute(
        builder: (ctx) => ReportTheftScreen(
          onSubmitted: (caseId) {
            Navigator.of(ctx).pushReplacement(
              MaterialPageRoute(builder: (_) => TheftDetailScreen(caseId: caseId)),
            );
          },
        ),
      ),
    );
  }

  void _openNotifications() {
    Navigator.of(context).push(
      MaterialPageRoute(
        builder: (_) => NotificationsScreen(
          onOpenComplaint: _openComplaintDetail,
          onOpenTheft: _openTheftDetail,
        ),
      ),
    );
  }

  void _openStats() {
    Navigator.of(context).push(MaterialPageRoute(builder: (_) => const TransparencyStatsScreen()));
  }

  void _openAqi() {
    Navigator.of(context).push(MaterialPageRoute(builder: (_) => const AqiDashboardScreen()));
  }

  @override
  Widget build(BuildContext context) {
    final p = context.watch<AppProvider>();
    final user = p.currentUser!;
    final isOfficial = user.role.isMunicipalStaff || user.role.isPoliceStaff || user.role.isSuperAdmin;
    final wideScreen = MediaQuery.of(context).size.width >= 700;

    final destinations = [
      const NavigationDestination(icon: Icon(Icons.home_outlined), selectedIcon: Icon(Icons.home), label: 'Home'),
      const NavigationDestination(icon: Icon(Icons.map_outlined), selectedIcon: Icon(Icons.map), label: 'Map'),
      const NavigationDestination(icon: Icon(Icons.assignment_outlined), selectedIcon: Icon(Icons.assignment), label: 'Civic'),
      const NavigationDestination(icon: Icon(Icons.security_outlined), selectedIcon: Icon(Icons.security), label: 'Safety'),
      if (isOfficial)
        const NavigationDestination(icon: Icon(Icons.admin_panel_settings_outlined), selectedIcon: Icon(Icons.admin_panel_settings), label: 'Console')
      else
        const NavigationDestination(icon: Icon(Icons.person_outline), selectedIcon: Icon(Icons.person), label: 'Profile'),
    ];

    final pages = [
      HomeScreen(
        onOpenSubmitComplaint: _openSubmitComplaint,
        onOpenCivicList: () => setState(() => _index = 2),
        onOpenReportTheft: _openReportTheft,
        onOpenAlertsHub: () => setState(() => _index = 3),
        onOpenMap: (mode) => setState(() {
          _mapInitialMode = mode;
          _index = 1;
        }),
        onOpenAqi: _openAqi,
        onOpenStats: _openStats,
        onOpenOperationsConsole: () => setState(() => _index = 4),
        onOpenComplaintDetail: _openComplaintDetail,
        onOpenTheftDetail: _openTheftDetail,
        onOpenNotifications: _openNotifications,
      ),
      BahawalpurMapScreen(
        initialMode: _mapInitialMode,
        onOpenComplaintDetail: _openComplaintDetail,
        onOpenTheftDetail: _openTheftDetail,
      ),
      CivicListScreen(
        onOpenDetail: _openComplaintDetail,
        onOpenSubmit: _openSubmitComplaint,
      ),
      AlertsHubScreen(
        onOpenReportTheft: _openReportTheft,
        onOpenTheftDetail: _openTheftDetail,
      ),
      if (isOfficial)
        OperationsConsoleScreen(
          onOpenComplaintDetail: _openComplaintDetail,
          onOpenTheftDetail: _openTheftDetail,
          onOpenRoleSwitcher: () => showQuickRoleSwitcherSheet(
            context,
            onOpenProfile: () => Navigator.of(context).push(
              MaterialPageRoute(
                builder: (_) => Scaffold(
                  appBar: AppBar(title: const Text('Account & Role')),
                  body: AccountProfileScreen(
                    onOpenStats: _openStats,
                    onOpenAqi: _openAqi,
                    onOpenRoleSwitcher: () => showQuickRoleSwitcherSheet(context, onOpenProfile: () {}),
                  ),
                ),
              ),
            ),
          ),
        )
      else
        AccountProfileScreen(
          onOpenStats: _openStats,
          onOpenAqi: _openAqi,
          onOpenRoleSwitcher: () => showQuickRoleSwitcherSheet(context, onOpenProfile: () {}),
        ),
    ];

    return Scaffold(
      appBar: AppBar(
        title: Column(
          crossAxisAlignment: CrossAxisAlignment.start,
          children: [
            const Text('BWP Saaf Shehar', style: TextStyle(fontSize: 17, fontWeight: FontWeight.w700)),
            Text('Bahawalpur • ${user.role.displayName}', style: const TextStyle(fontSize: 11.5, color: BwpColors.civicTextSecondary)),
          ],
        ),
        actions: [
          Padding(
            padding: const EdgeInsets.only(right: 4),
            child: ActionChip(
              avatar: const Icon(Icons.swap_horiz, size: 16),
              label: Text(user.role.shortBadge, style: const TextStyle(fontSize: 12)),
              backgroundColor: BwpColors.emeraldContainer,
              onPressed: () => showQuickRoleSwitcherSheet(
                context,
                onOpenProfile: () => Navigator.of(context).push(
                  MaterialPageRoute(
                    builder: (_) => Scaffold(
                      appBar: AppBar(title: const Text('Account & Role')),
                      body: AccountProfileScreen(
                        onOpenStats: _openStats,
                        onOpenAqi: _openAqi,
                        onOpenRoleSwitcher: () => showQuickRoleSwitcherSheet(context, onOpenProfile: () {}),
                      ),
                    ),
                  ),
                ),
              ),
            ),
          ),
          IconButton(
            onPressed: _openNotifications,
            icon: Badge(
              isLabelVisible: p.unreadNotificationCount > 0,
              label: Text('${p.unreadNotificationCount}'),
              child: const Icon(Icons.notifications_outlined),
            ),
          ),
          IconButton(
            onPressed: () => showDemoBoundaryDialog(context),
            icon: const Icon(Icons.info_outline),
          ),
        ],
      ),
      body: Row(
        children: [
          if (wideScreen)
            NavigationRail(
              selectedIndex: _index,
              onDestinationSelected: (i) => setState(() => _index = i),
              labelType: NavigationRailLabelType.all,
              destinations: destinations
                  .map((d) => NavigationRailDestination(icon: d.icon, selectedIcon: d.selectedIcon, label: Text(d.label)))
                  .toList(),
            ),
          Expanded(child: pages[_index]),
        ],
      ),
      bottomNavigationBar: wideScreen
          ? null
          : NavigationBar(
              selectedIndex: _index,
              onDestinationSelected: (i) => setState(() => _index = i),
              destinations: destinations,
            ),
    );
  }
}

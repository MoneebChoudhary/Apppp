import 'package:flutter/material.dart';
import 'package:provider/provider.dart';
import '../providers/app_provider.dart';
import '../theme/app_theme.dart';
import '../widgets/common_widgets.dart';

class AuthScreen extends StatefulWidget {
  const AuthScreen({super.key});

  @override
  State<AuthScreen> createState() => _AuthScreenState();
}

class _AuthScreenState extends State<AuthScreen> with SingleTickerProviderStateMixin {
  late TabController _tabController;
  final _phoneCtrl = TextEditingController(text: '0300-1110001');
  final _passCtrl = TextEditingController(text: 'demo123');

  final _regNameCtrl = TextEditingController();
  final _regCnicCtrl = TextEditingController();
  final _regPhoneCtrl = TextEditingController();
  final _regPassCtrl = TextEditingController();
  final _otpCtrl = TextEditingController();
  bool _otpSent = false;
  String? _localError;

  @override
  void initState() {
    super.initState();
    _tabController = TabController(length: 2, vsync: this);
  }

  @override
  void dispose() {
    _tabController.dispose();
    _phoneCtrl.dispose();
    _passCtrl.dispose();
    _regNameCtrl.dispose();
    _regCnicCtrl.dispose();
    _regPhoneCtrl.dispose();
    _regPassCtrl.dispose();
    _otpCtrl.dispose();
    super.dispose();
  }

  @override
  Widget build(BuildContext context) {
    final provider = context.watch<AppProvider>();
    final err = _localError ?? provider.authError;

    return Scaffold(
      body: SafeArea(
        child: Center(
          child: ConstrainedBox(
            constraints: const BoxConstraints(maxWidth: 600),
            child: ListView(
              padding: const EdgeInsets.all(16),
              children: [
                // Hero Header
                Container(
                  padding: const EdgeInsets.all(20),
                  decoration: BoxDecoration(
                    borderRadius: BorderRadius.circular(22),
                    gradient: const LinearGradient(
                      colors: [Color(0xFF034B27), BwpColors.emeraldPrimary],
                      begin: Alignment.topLeft,
                      end: Alignment.bottomRight,
                    ),
                  ),
                  child: const Column(
                    crossAxisAlignment: CrossAxisAlignment.start,
                    children: [
                      Row(
                        mainAxisAlignment: MainAxisAlignment.spaceBetween,
                        children: [
                          StatusPill(
                            text: 'BAHAWALPUR CIVIC & SAFETY',
                            containerColor: Color(0x33FFFFFF),
                            contentColor: Colors.white,
                          ),
                          StatusPill(
                            text: 'FLUTTER DEMO',
                            containerColor: BwpColors.emeraldContainer,
                            contentColor: BwpColors.emeraldOnContainer,
                          ),
                        ],
                      ),
                      SizedBox(height: 18),
                      Text(
                        'BWP Saaf Shehar',
                        style: TextStyle(fontSize: 28, fontWeight: FontWeight.w800, color: Colors.white),
                      ),
                      Text(
                        'Your City. Your Voice. Your Safety.',
                        style: TextStyle(fontSize: 14, color: Colors.white70, fontWeight: FontWeight.w500),
                      ),
                    ],
                  ),
                ),
                const SizedBox(height: 16),

                Card(
                  child: Padding(
                    padding: const EdgeInsets.all(16),
                    child: Column(
                      children: [
                        TabBar(
                          controller: _tabController,
                          onTap: (_) {
                            setState(() => _localError = null);
                            provider.clearAuthError();
                          },
                          tabs: const [
                            Tab(text: 'Sign In & Demo'),
                            Tab(text: 'Citizen Register'),
                          ],
                        ),
                        const SizedBox(height: 14),
                        if (err != null)
                          Container(
                            width: double.infinity,
                            margin: const EdgeInsets.only(bottom: 12),
                            padding: const EdgeInsets.all(10),
                            decoration: BoxDecoration(
                              color: BwpColors.crimsonContainer,
                              borderRadius: BorderRadius.circular(10),
                            ),
                            child: Text(err, style: const TextStyle(color: BwpColors.crimsonOnContainer, fontSize: 13)),
                          ),
                        AnimatedBuilder(
                          animation: _tabController,
                          builder: (_, __) {
                            if (_tabController.index == 0) {
                              return Column(
                                children: [
                                  TextField(
                                    controller: _phoneCtrl,
                                    decoration: const InputDecoration(
                                      labelText: 'Mobile Number',
                                      prefixIcon: Icon(Icons.phone),
                                    ),
                                  ),
                                  const SizedBox(height: 10),
                                  TextField(
                                    controller: _passCtrl,
                                    obscureText: true,
                                    decoration: const InputDecoration(
                                      labelText: 'Password',
                                      prefixIcon: Icon(Icons.lock),
                                    ),
                                  ),
                                  const SizedBox(height: 14),
                                  SizedBox(
                                    width: double.infinity,
                                    height: 48,
                                    child: FilledButton(
                                      onPressed: () {
                                        if (_phoneCtrl.text.trim().isEmpty || _passCtrl.text.isEmpty) {
                                          setState(() => _localError = 'Enter mobile number and password.');
                                        } else {
                                          setState(() => _localError = null);
                                          provider.login(_phoneCtrl.text, _passCtrl.text);
                                        }
                                      },
                                      child: const Text('Sign In'),
                                    ),
                                  ),
                                  const SizedBox(height: 10),
                                  Container(
                                    padding: const EdgeInsets.all(10),
                                    decoration: BoxDecoration(
                                      color: BwpColors.civicSurfaceVariant.withValues(alpha: 0.6),
                                      borderRadius: BorderRadius.circular(10),
                                    ),
                                    child: const Text(
                                      'Privacy Guarantee: CNICs and mobile numbers are never published publicly. Borrowed-device theft reports stay linked to your own account.',
                                      style: TextStyle(fontSize: 12, color: BwpColors.civicTextSecondary),
                                    ),
                                  ),
                                ],
                              );
                            }
                            return Column(
                              crossAxisAlignment: CrossAxisAlignment.start,
                              children: [
                                const Text('Citizen Registration (Demo Simulation)', style: TextStyle(fontWeight: FontWeight.w700)),
                                const Text(
                                  'Do not enter real CNIC numbers in demo mode. Inputs are masked.',
                                  style: TextStyle(fontSize: 12, color: BwpColors.civicTextSecondary),
                                ),
                                const SizedBox(height: 10),
                                TextField(
                                  controller: _regNameCtrl,
                                  decoration: const InputDecoration(labelText: 'Full Name', prefixIcon: Icon(Icons.person)),
                                ),
                                const SizedBox(height: 8),
                                TextField(
                                  controller: _regCnicCtrl,
                                  keyboardType: TextInputType.number,
                                  decoration: const InputDecoration(labelText: 'Demo CNIC (e.g. 31202-0000000-1)', prefixIcon: Icon(Icons.badge)),
                                ),
                                const SizedBox(height: 8),
                                TextField(
                                  controller: _regPhoneCtrl,
                                  keyboardType: TextInputType.phone,
                                  decoration: const InputDecoration(labelText: 'Mobile Number', prefixIcon: Icon(Icons.phone)),
                                ),
                                const SizedBox(height: 8),
                                TextField(
                                  controller: _regPassCtrl,
                                  obscureText: true,
                                  decoration: const InputDecoration(labelText: 'Create Password', prefixIcon: Icon(Icons.lock)),
                                ),
                                const SizedBox(height: 12),
                                if (!_otpSent)
                                  SizedBox(
                                    width: double.infinity,
                                    height: 48,
                                    child: OutlinedButton(
                                      onPressed: () {
                                        if (_regNameCtrl.text.trim().isEmpty ||
                                            _regPhoneCtrl.text.trim().isEmpty ||
                                            _regPassCtrl.text.length < 4) {
                                          setState(() => _localError = 'Fill name, mobile number, and 4+ char password.');
                                        } else {
                                          setState(() {
                                            _localError = null;
                                            _otpSent = true;
                                          });
                                        }
                                      },
                                      child: const Text('Send Simulated OTP'),
                                    ),
                                  )
                                else ...[
                                  Container(
                                    width: double.infinity,
                                    padding: const EdgeInsets.all(10),
                                    decoration: BoxDecoration(
                                      color: BwpColors.emeraldContainer,
                                      borderRadius: BorderRadius.circular(10),
                                    ),
                                    child: Text(
                                      'Simulated OTP sent to ${_regPhoneCtrl.text}. Demo code: 4829',
                                      style: const TextStyle(fontSize: 12.5, color: BwpColors.emeraldOnContainer),
                                    ),
                                  ),
                                  const SizedBox(height: 8),
                                  TextField(
                                    controller: _otpCtrl,
                                    keyboardType: TextInputType.number,
                                    decoration: const InputDecoration(labelText: 'Enter 4-Digit OTP (4829)'),
                                  ),
                                  const SizedBox(height: 10),
                                  SizedBox(
                                    width: double.infinity,
                                    height: 48,
                                    child: FilledButton(
                                      onPressed: () {
                                        if (_otpCtrl.text.trim() != '4829') {
                                          setState(() => _localError = 'Enter simulated OTP 4829.');
                                        } else {
                                          setState(() => _localError = null);
                                          provider.registerCitizen(
                                            fullName: _regNameCtrl.text,
                                            cnic: _regCnicCtrl.text,
                                            phone: _regPhoneCtrl.text,
                                            password: _regPassCtrl.text,
                                          );
                                        }
                                      },
                                      child: const Text('Verify OTP & Create Account'),
                                    ),
                                  ),
                                ],
                              ],
                            );
                          },
                        ),
                      ],
                    ),
                  ),
                ),
                const SizedBox(height: 14),

                Card(
                  child: Padding(
                    padding: const EdgeInsets.all(16),
                    child: Column(
                      crossAxisAlignment: CrossAxisAlignment.start,
                      children: [
                        const Row(
                          children: [
                            Icon(Icons.verified_user, color: BwpColors.emeraldPrimary),
                            SizedBox(width: 8),
                            Expanded(
                              child: Text(
                                'Demo Login Accounts (One-Tap Presentation)',
                                style: TextStyle(fontSize: 16, fontWeight: FontWeight.w700),
                              ),
                            ),
                          ],
                        ),
                        const SizedBox(height: 4),
                        const Text(
                          'Fictional Bahawalpur demo accounts ready immediately. Tap any card to enter.',
                          style: TextStyle(fontSize: 12.5, color: BwpColors.civicTextSecondary),
                        ),
                        const SizedBox(height: 12),
                        ...provider.demoUsers.map((u) => Padding(
                              padding: const EdgeInsets.only(bottom: 8),
                              child: InkWell(
                                borderRadius: BorderRadius.circular(14),
                                onTap: () => provider.quickLogin(u),
                                child: Container(
                                  padding: const EdgeInsets.all(12),
                                  decoration: BoxDecoration(
                                    color: BwpColors.civicSurfaceVariant.withValues(alpha: 0.45),
                                    borderRadius: BorderRadius.circular(14),
                                    border: Border.all(color: BwpColors.civicOutline.withValues(alpha: 0.6)),
                                  ),
                                  child: Row(
                                    children: [
                                      Expanded(
                                        child: Column(
                                          crossAxisAlignment: CrossAxisAlignment.start,
                                          children: [
                                            Row(
                                              children: [
                                                Text(
                                                  u.role.displayName,
                                                  style: TextStyle(
                                                    fontWeight: FontWeight.w700,
                                                    color: u.role.isPoliceStaff ? BwpColors.slateSecondary : BwpColors.emeraldPrimary,
                                                  ),
                                                ),
                                                const SizedBox(width: 8),
                                                const StatusPill(
                                                  text: 'DEMO',
                                                  containerColor: BwpColors.emeraldContainer,
                                                  contentColor: BwpColors.emeraldOnContainer,
                                                ),
                                              ],
                                            ),
                                            Text(u.fullName, style: const TextStyle(fontSize: 13, fontWeight: FontWeight.w500)),
                                            Text(
                                              'Phone: ${u.phoneNumber} • Pass: ${u.passwordHash}',
                                              style: const TextStyle(fontFamily: 'monospace', fontSize: 12, color: BwpColors.civicTextSecondary),
                                            ),
                                          ],
                                        ),
                                      ),
                                      const Icon(Icons.check_circle, color: BwpColors.emeraldPrimary),
                                    ],
                                  ),
                                ),
                              ),
                            )),
                      ],
                    ),
                  ),
                ),
              ],
            ),
          ),
        ),
      ),
    );
  }
}

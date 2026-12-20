import 'package:material_ui/material_ui.dart';

import '../services/platform_api_client.dart';
import '../theme/app_tokens.dart';
import '../widgets/shared_widgets.dart';
import 'activity_screen.dart';
import 'accounts_screen.dart';
import 'beneficiaries_screen.dart';
import 'home_screen.dart';
import 'pay_screen.dart';
import 'profile_screen.dart';
import 'services_screen.dart';

/// Five-tab navigation shell (`CUSTOMER` role only — PDR-004, CUSTOMER_APP_IA.md).
class CustomerShellScreen extends StatefulWidget {
  const CustomerShellScreen({super.key});

  @override
  State<CustomerShellScreen> createState() => _CustomerShellScreenState();
}

class _CustomerShellScreenState extends State<CustomerShellScreen> {
  int _selectedIndex = 0;

  final PlatformApiClient _apiClient = PlatformApiClient();

  static const _tabs = <({String label, IconData icon, IconData activeIcon})>[
    (label: 'Home', icon: Icons.home_outlined, activeIcon: Icons.home),
    (label: 'Pay', icon: Icons.payments_outlined, activeIcon: Icons.payments),
    (label: 'Services', icon: Icons.grid_view_outlined, activeIcon: Icons.grid_view),
    (label: 'Activity', icon: Icons.receipt_long_outlined, activeIcon: Icons.receipt_long),
    (label: 'Profile', icon: Icons.person_outline, activeIcon: Icons.person),
  ];

  void _selectTab(int index) {
    setState(() => _selectedIndex = index);
  }

  @override
  Widget build(BuildContext context) {
    final screens = <Widget>[
      HomeScreen(onNavigateTab: _selectTab, apiClient: _apiClient),
      PayScreen(
        apiClient: _apiClient,
        onNavigateToBeneficiaries: () => Navigator.of(context).push(
          MaterialPageRoute(
            builder: (_) => const BeneficiariesScreen(),
          ),
        ),
      ),
      ServicesScreen(
        onNavigateToAccounts: () => Navigator.of(context).push(
          MaterialPageRoute(
            builder: (_) => AccountsScreen(apiClient: _apiClient),
          ),
        ),
        onNavigateToBeneficiaries: () => Navigator.of(context).push(
          MaterialPageRoute(
            builder: (_) => const BeneficiariesScreen(),
          ),
        ),
      ),
      const ActivityScreen(),
      const ProfileScreen(),
    ];

    return Scaffold(
      body: SafeArea(
        child: Column(
          children: [
            const SimulatedBanner(),
            const Divider(),
            Expanded(
              child: IndexedStack(
                index: _selectedIndex,
                children: screens,
              ),
            ),
          ],
        ),
      ),
      bottomNavigationBar: _PlatformBottomNav(
        selectedIndex: _selectedIndex,
        tabs: _tabs,
        onSelect: _selectTab,
      ),
    );
  }
}

class _PlatformBottomNav extends StatelessWidget {
  const _PlatformBottomNav({
    required this.selectedIndex,
    required this.tabs,
    required this.onSelect,
  });

  final int selectedIndex;
  final List<({String label, IconData icon, IconData activeIcon})> tabs;
  final ValueChanged<int> onSelect;

  @override
  Widget build(BuildContext context) {
    final duration = AppMotion.effective(context, AppMotion.fast);

    return DecoratedBox(
      decoration: const BoxDecoration(
        color: AppColors.bgSurface,
        border: Border(top: BorderSide(color: AppColors.borderSubtle)),
      ),
      child: SafeArea(
        top: false,
        child: SizedBox(
          height: 64,
          child: Row(
            children: [
              for (var i = 0; i < tabs.length; i++)
                Expanded(
                  child: Semantics(
                    button: true,
                    selected: i == selectedIndex,
                    label: '${tabs[i].label} tab',
                    child: InkWell(
                      onTap: () => onSelect(i),
                      child: Column(
                        mainAxisAlignment: MainAxisAlignment.center,
                        children: [
                          AnimatedContainer(
                            duration: duration,
                            curve: Curves.easeOut,
                            padding: const EdgeInsets.symmetric(
                              horizontal: AppSpace.s12,
                              vertical: AppSpace.s4,
                            ),
                            decoration: BoxDecoration(
                              color: i == selectedIndex
                                  ? AppColors.brandTint
                                  : Colors.transparent,
                              borderRadius: BorderRadius.circular(AppRadius.xl),
                            ),
                            child: Icon(
                              i == selectedIndex
                                  ? tabs[i].activeIcon
                                  : tabs[i].icon,
                              size: 22,
                              color: i == selectedIndex
                                  ? AppColors.brandPrimary
                                  : AppColors.textSecondary,
                            ),
                          ),
                          const SizedBox(height: 2),
                          Text(
                            tabs[i].label,
                            style: TextStyle(
                              fontSize: 11,
                              fontWeight: i == selectedIndex
                                  ? FontWeight.w600
                                  : FontWeight.w500,
                              color: i == selectedIndex
                                  ? AppColors.brandPrimary
                                  : AppColors.textSecondary,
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
      ),
    );
  }
}

import 'package:material_ui/material_ui.dart';

import '../models/demo_models.dart';
import '../services/platform_api_client.dart';
import '../theme/app_tokens.dart';
import '../widgets/shared_widgets.dart';

class HomeScreen extends StatefulWidget {
  const HomeScreen({super.key, required this.onNavigateTab, this.apiClient});

  final ValueChanged<int> onNavigateTab;
  final PlatformApiClient? apiClient;

  @override
  State<HomeScreen> createState() => _HomeScreenState();
}

class _HomeScreenState extends State<HomeScreen> {
  CanonicalAccountSnapshot? _liveAccount;
  String? _syncNotice;
  bool _loading = false;

  Future<void> _refreshLiveBalance() async {
    setState(() {
      _loading = true;
      _syncNotice = null;
    });
    final client = widget.apiClient ?? PlatformApiClient();
    try {
      final accounts = await client.fetchCanonicalAccounts();
      if (!mounted) return;
      if (accounts.isEmpty) {
        setState(() {
          _syncNotice = 'No live accounts returned — showing SIMULATED fixture';
          _loading = false;
        });
        return;
      }
      setState(() {
        _liveAccount = accounts.first;
        _syncNotice = null;
        _loading = false;
      });
    } catch (_) {
      if (!mounted) return;
      setState(() {
        _syncNotice = 'Local API offline — showing SIMULATED fixture';
        _loading = false;
      });
    }
  }

  @override
  Widget build(BuildContext context) {
    final account = DemoFixtures.primaryAccount;
    final live = _liveAccount;
    final maskedNumber = live?.maskedNumber ?? account.maskedNumber;
    final balanceMinor =
        live?.availableBalanceMinor ?? account.availableBalanceMinor;
    final providerLabel = live?.providerId ?? account.providerLabel;
    final sourceTsLabel =
        live?.sourceTimestampUtc ?? account.sourceTimestampLabel;
    final unknownItem = DemoFixtures.activity.firstWhere(
      (a) => a.status == TxnStatus.unknown,
    );

    return ListView(
      padding: const EdgeInsets.all(AppSpace.s16),
      children: [
        Text(
          'Good evening, ${DemoFixtures.customerName.split(' ').first}',
          style: Theme.of(context).textTheme.titleLarge,
        ),
        const SizedBox(height: AppSpace.s4),
        Text(
          DemoFixtures.tenantLabel,
          style: Theme.of(context).textTheme.bodySmall,
        ),
        const SizedBox(height: AppSpace.s16),
        // Account summary card (partner/simulator-sourced w/ explicit timestamp)
        Card(
          child: Padding(
            padding: const EdgeInsets.all(AppSpace.s20),
            child: Column(
              crossAxisAlignment: CrossAxisAlignment.start,
              children: [
                Row(
                  children: [
                    const Icon(
                      Icons.account_balance_outlined,
                      size: 18,
                      color: AppColors.brandPrimary,
                    ),
                    const SizedBox(width: AppSpace.s8),
                    Expanded(
                      child: Text(
                        'Savings · $maskedNumber',
                        style: Theme.of(context).textTheme.labelMedium,
                      ),
                    ),
                    Container(
                      padding: const EdgeInsets.symmetric(
                        horizontal: AppSpace.s8,
                        vertical: AppSpace.s4,
                      ),
                      decoration: BoxDecoration(
                        color: AppColors.brandTint,
                        borderRadius: BorderRadius.circular(AppRadius.xs),
                      ),
                      child: Text(
                        live != null ? 'LIVE APISIX (:9080)' : 'SIMULATED',
                        style: const TextStyle(
                          color: AppColors.brandPrimary,
                          fontSize: 11,
                          fontWeight: FontWeight.w600,
                        ),
                      ),
                    ),
                  ],
                ),
                const SizedBox(height: AppSpace.s12),
                Text(
                  formatInrMinor(balanceMinor),
                  style: Theme.of(context).textTheme.headlineMedium,
                ),
                const SizedBox(height: AppSpace.s4),
                Text(
                  'Source: $providerLabel',
                  style: Theme.of(context).textTheme.bodySmall,
                ),
                Text(
                  'As of $sourceTsLabel',
                  style: Theme.of(context).textTheme.bodySmall,
                ),
                const SizedBox(height: AppSpace.s8),
                Align(
                  alignment: Alignment.centerLeft,
                  child: TextButton.icon(
                    onPressed: _loading ? null : _refreshLiveBalance,
                    icon: const Icon(Icons.refresh, size: 16),
                    label: Text(
                      _loading ? 'Refreshing...' : 'Refresh live balance',
                    ),
                  ),
                ),
                if (_syncNotice != null)
                  Text(
                    _syncNotice!,
                    style: Theme.of(context).textTheme.bodySmall,
                  ),
              ],
            ),
          ),
        ),
        const SizedBox(height: AppSpace.s16),
        // Small set of focused quick actions (never a 20-tile grid)
        Row(
          children: [
            Expanded(
              child: _QuickAction(
                icon: Icons.qr_code_scanner_outlined,
                label: 'Scan & Pay',
                onTap: () => widget.onNavigateTab(1),
              ),
            ),
            const SizedBox(width: AppSpace.s8),
            Expanded(
              child: _QuickAction(
                icon: Icons.send_outlined,
                label: 'Transfer',
                onTap: () => widget.onNavigateTab(1),
              ),
            ),
            const SizedBox(width: AppSpace.s8),
            Expanded(
              child: _QuickAction(
                icon: Icons.phone_android_outlined,
                label: 'Recharge',
                onTap: () => widget.onNavigateTab(1),
              ),
            ),
            const SizedBox(width: AppSpace.s8),
            Expanded(
              child: _QuickAction(
                icon: Icons.receipt_long_outlined,
                label: 'Bills',
                onTap: () => widget.onNavigateTab(1),
              ),
            ),
          ],
        ),
        const SizedBox(height: AppSpace.s20),
        Text(
          'Needs attention',
          style: Theme.of(context).textTheme.titleMedium,
        ),
        const SizedBox(height: AppSpace.s8),
        Card(
          color: AppColors.unknownBg,
          shape: RoundedRectangleBorder(
            borderRadius: BorderRadius.circular(AppRadius.lg),
            side: const BorderSide(color: AppColors.unknownText, width: 0.8),
          ),
          child: InkWell(
            borderRadius: BorderRadius.circular(AppRadius.lg),
            onTap: () => widget.onNavigateTab(3),
            child: Padding(
              padding: const EdgeInsets.all(AppSpace.s16),
              child: Column(
                crossAxisAlignment: CrossAxisAlignment.start,
                children: [
                  Row(
                    mainAxisAlignment: MainAxisAlignment.spaceBetween,
                    children: [
                      const StatusBadge(status: TxnStatus.unknown),
                      Text(
                        formatInrMinor(unknownItem.amountMinor, showSign: true),
                        style: const TextStyle(
                          color: AppColors.textPrimary,
                          fontSize: 15,
                          fontWeight: FontWeight.w600,
                          fontFeatures: [FontFeature.tabularFigures()],
                        ),
                      ),
                    ],
                  ),
                  const SizedBox(height: AppSpace.s8),
                  Text(
                    unknownItem.title,
                    style: Theme.of(context).textTheme.titleMedium,
                  ),
                  const SizedBox(height: AppSpace.s4),
                  Text(
                    unknownItem.note ?? '',
                    style: const TextStyle(
                      color: AppColors.unknownText,
                      fontSize: 13,
                      height: 1.4,
                    ),
                  ),
                ],
              ),
            ),
          ),
        ),
        const SizedBox(height: AppSpace.s20),
        Row(
          mainAxisAlignment: MainAxisAlignment.spaceBetween,
          children: [
            Text(
              'Recent activity',
              style: Theme.of(context).textTheme.titleMedium,
            ),
            TextButton(
              onPressed: () => widget.onNavigateTab(3),
              child: const Text('View all'),
            ),
          ],
        ),
        const SizedBox(height: AppSpace.s4),
        Card(
          child: Column(
            children: [
              for (var i = 0; i < 3; i++) ...[
                if (i > 0) const Divider(),
                _CompactActivityRow(item: DemoFixtures.activity[i]),
              ],
            ],
          ),
        ),
      ],
    );
  }
}

class _QuickAction extends StatelessWidget {
  const _QuickAction({
    required this.icon,
    required this.label,
    required this.onTap,
  });

  final IconData icon;
  final String label;
  final VoidCallback onTap;

  @override
  Widget build(BuildContext context) {
    return Semantics(
      button: true,
      label: label,
      child: Material(
        color: AppColors.bgSurface,
        shape: RoundedRectangleBorder(
          borderRadius: BorderRadius.circular(AppRadius.md),
          side: const BorderSide(color: AppColors.borderSubtle),
        ),
        child: InkWell(
          borderRadius: BorderRadius.circular(AppRadius.md),
          onTap: onTap,
          child: Container(
            constraints: const BoxConstraints(minHeight: 72),
            padding: const EdgeInsets.symmetric(
              horizontal: AppSpace.s4,
              vertical: AppSpace.s12,
            ),
            child: Column(
              mainAxisAlignment: MainAxisAlignment.center,
              children: [
                Icon(icon, size: 22, color: AppColors.brandPrimary),
                const SizedBox(height: AppSpace.s4),
                Text(
                  label,
                  textAlign: TextAlign.center,
                  style: const TextStyle(
                    fontSize: 12,
                    fontWeight: FontWeight.w500,
                    color: AppColors.textPrimary,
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

class _CompactActivityRow extends StatelessWidget {
  const _CompactActivityRow({required this.item});

  final DemoActivityItem item;

  @override
  Widget build(BuildContext context) {
    return Padding(
      padding: const EdgeInsets.all(AppSpace.s16),
      child: Row(
        crossAxisAlignment: CrossAxisAlignment.start,
        children: [
          Expanded(
            child: Column(
              crossAxisAlignment: CrossAxisAlignment.start,
              children: [
                Text(
                  item.title,
                  style: const TextStyle(
                    fontSize: 14,
                    fontWeight: FontWeight.w500,
                    color: AppColors.textPrimary,
                  ),
                ),
                const SizedBox(height: AppSpace.s4),
                StatusBadge(status: item.status),
              ],
            ),
          ),
          Text(
            formatInrMinor(item.amountMinor, showSign: true),
            style: const TextStyle(
              fontSize: 14,
              fontWeight: FontWeight.w600,
              color: AppColors.textPrimary,
              fontFeatures: [FontFeature.tabularFigures()],
            ),
          ),
        ],
      ),
    );
  }
}

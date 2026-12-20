import 'package:material_ui/material_ui.dart';

import '../models/demo_models.dart';
import '../services/platform_api_client.dart';
import '../theme/app_tokens.dart';
import '../widgets/shared_widgets.dart';

/// P12: Accounts screen — partner/simulator-sourced snapshots only.
///
/// Displays canonical account snapshots fetched from APISIX → platform-api.
/// Never fabricates balances; shows source timestamp and staleness per ACC-001.
class AccountsScreen extends StatefulWidget {
  const AccountsScreen({super.key, this.apiClient});

  final PlatformApiClient? apiClient;

  @override
  State<AccountsScreen> createState() => _AccountsScreenState();
}

class _AccountsScreenState extends State<AccountsScreen> {
  List<CanonicalAccountSnapshot> _accounts = [];
  bool _loading = false;
  String? _error;
  String? _modeNotice;

  @override
  void initState() {
    super.initState();
    _refresh();
  }

  Future<void> _refresh() async {
    setState(() {
      _loading = true;
      _error = null;
    });
    final client = widget.apiClient ?? PlatformApiClient();
    try {
      final accounts = await client.fetchCanonicalAccounts();
      if (!mounted) return;
      setState(() {
        _accounts = accounts;
        _loading = false;
        _modeNotice = accounts.isEmpty
            ? 'No live accounts returned — showing SIMULATED fixture'
            : null;
        if (accounts.isNotEmpty) {
          _modeNotice = accounts.first.mode == 'SIMULATED'
              ? 'SIMULATED mode — synthetic balances only'
              : 'LIVE APISIX (:9080) — partner-sourced balances';
        }
      });
    } catch (e) {
      if (!mounted) return;
      setState(() {
        _error = 'Local API offline (:9080) — showing SIMULATED fixture';
        _loading = false;
      });
    }
  }

  @override
  Widget build(BuildContext context) {
    final display = _accounts.isNotEmpty
        ? _accounts
        : [DemoFixtures.primaryAccountSnapshot];

    return Scaffold(
      body: SafeArea(
        child: Column(
          children: [
            const SimulatedBanner(),
            const Divider(),
            Expanded(
              child: ListView(
                padding: const EdgeInsets.all(AppSpace.s16),
                children: [
                  Text(
                    'Accounts & Statements',
                    style: Theme.of(context).textTheme.titleLarge,
                  ),
                  const SizedBox(height: AppSpace.s4),
                  Text(
                    'Partner CBS-sourced snapshots · Masked references only · Never platform-authoritative',
                    style: Theme.of(context).textTheme.bodySmall,
                  ),
                  const SizedBox(height: AppSpace.s16),
                  if (_modeNotice != null) ...[
                    Container(
                      padding: const EdgeInsets.all(AppSpace.s12),
                      decoration: BoxDecoration(
                        color: AppColors.infoBg,
                        borderRadius: BorderRadius.circular(AppRadius.md),
                      ),
                      child: Text(
                        _modeNotice!,
                        style: const TextStyle(
                          color: AppColors.infoText,
                          fontSize: 12,
                          fontWeight: FontWeight.w500,
                        ),
                      ),
                    ),
                    const SizedBox(height: AppSpace.s16),
                  ],
                  if (_error != null) ...[
                    Card(
                      color: AppColors.dangerBg,
                      child: Padding(
                        padding: const EdgeInsets.all(AppSpace.s16),
                        child: Text(
                          _error!,
                          style: const TextStyle(
                            color: AppColors.dangerText,
                            fontSize: 12,
                          ),
                        ),
                      ),
                    ),
                    const SizedBox(height: AppSpace.s16),
                  ],
                  Row(
                    children: [
                      Expanded(
                        child: OutlinedButton.icon(
                          onPressed: _loading ? null : _refresh,
                          icon: const Icon(Icons.refresh, size: 18),
                          label: Text(
                            _loading ? 'Refreshing...' : 'Refresh live balances',
                          ),
                        ),
                      ),
                    ],
                  ),
                  const SizedBox(height: AppSpace.s20),
                  if (_accounts.isEmpty && _error != null) ...[
                    _emptyState(),
                  ] else ...[
                    for (var i = 0; i < display.length; i++) ...[
                      if (i > 0) const Divider(),
                      _AccountCard(snapshot: display[i]),
                    ],
                  ],
                  const SizedBox(height: AppSpace.s20),
                  const Text(
                    'Staleness: balances older than 5 minutes are marked stale per ACC-001.',
                    style: TextStyle(
                      color: AppColors.textMuted,
                      fontSize: 11,
                    ),
                  ),
                ],
              ),
            ),
          ],
        ),
      ),
    );
  }

  Widget _emptyState() {
    return Card(
      child: Padding(
        padding: const EdgeInsets.all(AppSpace.s24),
        child: Column(
          mainAxisSize: MainAxisSize.min,
          children: [
            const Icon(
              Icons.account_balance_outlined,
              size: 48,
              color: AppColors.textMuted,
            ),
            const SizedBox(height: AppSpace.s16),
            Text(
              'No accounts available',
              style: Theme.of(context).textTheme.titleMedium,
            ),
            const SizedBox(height: AppSpace.s8),
            Text(
              'Add a partner or wait for live account sync.',
              style: Theme.of(context).textTheme.bodySmall,
            ),
          ],
        ),
      ),
    );
  }
}

class _AccountCard extends StatelessWidget {
  const _AccountCard({required this.snapshot});

  final CanonicalAccountSnapshot snapshot;

  @override
  Widget build(BuildContext context) {
    final isStale = _isStale(snapshot);
    final live = snapshot.mode != 'SIMULATED';

    return Card(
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
                  child: Column(
                    crossAxisAlignment: CrossAxisAlignment.start,
                    children: [
                      Text(
                        'Savings · ${snapshot.maskedNumber}',
                        style: Theme.of(context).textTheme.labelMedium,
                      ),
                      SizedBox(height: AppSpace.s4),
                      Text(
                        snapshot.providerId,
                        style: const TextStyle(
                          color: AppColors.textSecondary,
                          fontSize: 11,
                        ),
                      ),
                    ],
                  ),
                ),
                Container(
                  padding: const EdgeInsets.symmetric(
                    horizontal: AppSpace.s8,
                    vertical: AppSpace.s4,
                  ),
                  decoration: BoxDecoration(
                    color: live ? AppColors.brandTint : AppColors.bgSurfaceSubtle,
                    borderRadius: BorderRadius.circular(AppRadius.xs),
                  ),
                  child: Text(
                    live ? 'LIVE APISIX' : 'SIMULATED',
                    style: const TextStyle(
                      color: AppColors.brandPrimary,
                      fontSize: 10,
                      fontWeight: FontWeight.w600,
                    ),
                  ),
                ),
              ],
            ),
            const SizedBox(height: AppSpace.s12),
            Text(
              formatInrMinor(snapshot.availableBalanceMinor),
              style: Theme.of(context).textTheme.headlineMedium,
            ),
            const SizedBox(height: AppSpace.s4),
            Row(
              children: [
                const Text(
                  'Source: ',
                  style: TextStyle(
                    color: AppColors.textSecondary,
                    fontSize: 12,
                  ),
                ),
                Expanded(
                  child: Text(
                    snapshot.providerId,
                    style: const TextStyle(
                      color: AppColors.textPrimary,
                      fontSize: 12,
                      fontWeight: FontWeight.w500,
                    ),
                  ),
                ),
              ],
            ),
            const SizedBox(height: AppSpace.s4),
            Row(
              children: [
                const Text(
                  'As of: ',
                  style: TextStyle(
                    color: AppColors.textSecondary,
                    fontSize: 12,
                  ),
                ),
                Expanded(
                  child: Text(
                    _formatTs(snapshot.sourceTimestampUtc),
                    style: const TextStyle(
                      color: AppColors.textPrimary,
                      fontSize: 12,
                      fontFamily: 'IBM Plex Mono',
                    ),
                  ),
                ),
              ],
            ),
            if (isStale) ...[
              const SizedBox(height: AppSpace.s8),
              Row(
                children: [
                  const Icon(
                    Icons.schedule_outlined,
                    size: 14,
                    color: AppColors.warningText,
                  ),
                  const SizedBox(width: AppSpace.s4),
                  Text(
                    'Stale — older than 5 minutes (ACC-001)',
                    style: const TextStyle(
                      color: AppColors.warningText,
                      fontSize: 11,
                      fontWeight: FontWeight.w500,
                    ),
                  ),
                ],
              ),
            ],
          ],
        ),
      ),
    );
  }

  bool _isStale(CanonicalAccountSnapshot s) {
    try {
      final ts = DateTime.parse(s.sourceTimestampUtc).toUtc();
      return DateTime.now().toUtc().difference(ts).inMinutes > 5;
    } catch (_) {
      return true;
    }
  }

  String _formatTs(String ts) {
    try {
      final dt = DateTime.parse(ts).toUtc();
      return '${dt.year}-${dt.month.toString().padLeft(2, '0')}-${dt.day.toString().padLeft(2, '0')} ${dt.hour.toString().padLeft(2, '0')}:${dt.minute.toString().padLeft(2, '0')} UTC';
    } catch (_) {
      return ts;
    }
  }
}

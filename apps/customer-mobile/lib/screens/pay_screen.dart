import 'package:material_ui/material_ui.dart';

import '../models/demo_models.dart';
import '../services/platform_api_client.dart';
import '../theme/app_tokens.dart';
import '../widgets/shared_widgets.dart';

class PayScreen extends StatefulWidget {
  const PayScreen({super.key, this.apiClient, this.onNavigateToBeneficiaries});

  final PlatformApiClient? apiClient;
  final VoidCallback? onNavigateToBeneficiaries;

  @override
  State<PayScreen> createState() => _PayScreenState();
}

class _PayScreenState extends State<PayScreen> {
  String? _submitOutcome;
  bool _submitting = false;
  String? _pendingIdempotencyKey; // Persisted across taps for safe retry (AUD-006)

  Future<void> _submitSimulatedPayment() async {
    setState(() {
      _submitting = true;
      _submitOutcome = null;
    });
    final client = widget.apiClient ?? PlatformApiClient();
    // Reuse the same idempotency key across taps so the server's idempotency
    // check catches retries and prevents duplicate provider submission (AUD-006).
    final idem = _pendingIdempotencyKey ?? 'mob_${DateTime.now().toUtc().millisecondsSinceEpoch}';
    _pendingIdempotencyKey = idem;
    try {
      final res = await client.submitPayment(
        tenantId: 'tenant_sim_demo_in',
        customerId: 'usr_sim_cust_001',
        idempotencyKey: idem,
        amountMinor: 50000,
      );
      if (!mounted) return;
      final label = res.status == 'UNKNOWN'
          ? 'UNKNOWN (Checking status — do NOT blind retry)'
          : res.status;
      setState(() {
        _submitOutcome =
            '${res.paymentId} · $label · ${formatInrMinor(res.amountMinor)}${res.idempotentReplay ? ' · replay' : ''}';
        _submitting = false;
        _pendingIdempotencyKey = null; // cleared on settled response
      });
    } catch (_) {
      if (!mounted) return;
      setState(() {
        // Do NOT claim "no payment submitted" — the provider may have received it.
        // Surface UNKNOWN-safe guidance and persist the key for retry.
        _submitOutcome =
            'Response lost — payment may have been submitted. '
            'Check Activity before retrying. Key retained for safe retry.';
        _submitting = false;
      });
    }
  }

  void _showUnknownSafetySheet(BuildContext context) {
    showModalBottomSheet<void>(
      context: context,
      isScrollControlled: true,
      backgroundColor: AppColors.bgSurface,
      shape: const RoundedRectangleBorder(
        borderRadius: BorderRadius.vertical(top: Radius.circular(AppRadius.xl)),
      ),
      builder: (ctx) => SafeArea(
        child: SingleChildScrollView(
          padding: const EdgeInsets.all(AppSpace.s24),
          child: Column(
            mainAxisSize: MainAxisSize.min,
            crossAxisAlignment: CrossAxisAlignment.start,
            children: [
              const StatusBadge(status: TxnStatus.unknown),
              const SizedBox(height: AppSpace.s12),
              Text(
                'Timeout after submission is NOT failure',
                style: Theme.of(ctx).textTheme.titleMedium,
              ),
              const SizedBox(height: AppSpace.s8),
              const Text(
                'When a bank or PSP times out after receiving your payment request, '
                'the app marks it Checking status (UNKNOWN) and blocks duplicate retries. '
                'Authoritative confirmation arrives via webhook, bounded status enquiry, '
                'or reconciliation (PDR-013).',
              ),
              const SizedBox(height: AppSpace.s16),
              SizedBox(
                width: double.infinity,
                child: FilledButton(
                  onPressed: () => Navigator.of(ctx).pop(),
                  child: const Text('Got it'),
                ),
              ),
            ],
          ),
        ),
      ),
    );
  }

  @override
  Widget build(BuildContext context) {
    return ListView(
      padding: const EdgeInsets.all(AppSpace.s16),
      children: [
        Text('Pay & Transfer', style: Theme.of(context).textTheme.titleLarge),
        const SizedBox(height: AppSpace.s4),
        Text(
          'Simulated journeys only — live UPI/IMPS/NEFT/RTGS/BBPS require partner approval.',
          style: Theme.of(context).textTheme.bodySmall,
        ),
        const SizedBox(height: AppSpace.s16),
        Card(
          child: Column(
            children: [
              _PayTile(
                icon: Icons.qr_code_scanner_outlined,
                title: 'Scan QR / UPI ID',
                subtitle: 'sim-upi-psp · Sponsor PSP bank gated for live use',
              ),
              Divider(),
              _PayTile(
                icon: Icons.account_balance_outlined,
                title: 'Domestic Bank Transfer',
                subtitle: 'IMPS / NEFT / RTGS · Cooling period enforced',
              ),
              Divider(),
              _PayTile(
                icon: Icons.people_outline,
                title: 'Saved Beneficiaries',
                subtitle: 'Validated payees with cooling-period tracking',
                onTap: widget.onNavigateToBeneficiaries,
              ),
            ],
          ),
        ),
        const SizedBox(height: AppSpace.s20),
        Text('Recharge & Bills', style: Theme.of(context).textTheme.titleMedium),
        const SizedBox(height: AppSpace.s8),
        Card(
          child: Column(
            children: [
              _PayTile(
                icon: Icons.phone_android_outlined,
                title: 'Mobile Prepaid Recharge',
                subtitle: '3-tier plan catalogue · Freshness disclosed',
              ),
              Divider(),
              _PayTile(
                icon: Icons.tv_outlined,
                title: 'DTH & Postpaid',
                subtitle: 'sim-telecom-airtel-style (Synthetic feed)',
              ),
              Divider(),
              _PayTile(
                icon: Icons.receipt_long_outlined,
                title: 'Utility Bills (Simulated BBPS-style)',
                subtitle: 'Schema-driven forms · Not live BBPS participation',
              ),
            ],
          ),
        ),
        const SizedBox(height: AppSpace.s20),
        Card(
          color: AppColors.infoBg,
          child: Padding(
            padding: const EdgeInsets.all(AppSpace.s16),
            child: Column(
              crossAxisAlignment: CrossAxisAlignment.start,
              children: [
                const Text(
                  'Safety invariant preview (PDR-013)',
                  style: TextStyle(
                    color: AppColors.infoText,
                    fontWeight: FontWeight.w600,
                    fontSize: 14,
                  ),
                ),
                const SizedBox(height: AppSpace.s8),
                const Text(
                  'Inspect how post-submission timeouts prevent duplicate debits.',
                  style: TextStyle(color: AppColors.textPrimary, fontSize: 13),
                ),
                const SizedBox(height: AppSpace.s12),
                Wrap(
                  spacing: AppSpace.s8,
                  runSpacing: AppSpace.s8,
                  children: [
                    FilledButton(
                      onPressed: _submitting ? null : _submitSimulatedPayment,
                      child: Text(
                        _submitting
                            ? 'Submitting...'
                            : 'Submit ₹500.00 (SIMULATED API)',
                      ),
                    ),
                    OutlinedButton(
                      onPressed: () => _showUnknownSafetySheet(context),
                      child: const Text('Simulate UNKNOWN timeout guidance'),
                    ),
                  ],
                ),
                if (_submitOutcome != null) ...[
                  const SizedBox(height: AppSpace.s8),
                  Text(
                    _submitOutcome!,
                    style: Theme.of(context).textTheme.bodySmall,
                  ),
                ],
              ],
            ),
          ),
        ),
      ],
    );
  }
}

class _PayTile extends StatelessWidget {
  const _PayTile({
    required this.icon,
    required this.title,
    required this.subtitle,
    this.onTap,
  });

  final IconData icon;
  final String title;
  final String subtitle;
  final VoidCallback? onTap;

  @override
  Widget build(BuildContext context) {
    return InkWell(
      onTap: onTap,
      borderRadius: BorderRadius.circular(AppRadius.md),
      child: ListTile(
        minTileHeight: 64,
        leading: Icon(icon, color: AppColors.brandPrimary),
        title: Text(title, style: const TextStyle(fontWeight: FontWeight.w500)),
        subtitle: Text(subtitle, style: Theme.of(context).textTheme.bodySmall),
        trailing: Container(
          padding: const EdgeInsets.symmetric(
            horizontal: AppSpace.s8,
            vertical: AppSpace.s4,
          ),
          decoration: BoxDecoration(
            color: AppColors.bgSurfaceSubtle,
            borderRadius: BorderRadius.circular(AppRadius.xs),
          ),
          child: const Text(
            'SIMULATED',
            style: TextStyle(
              color: AppColors.textSecondary,
              fontSize: 10,
              fontWeight: FontWeight.w600,
            ),
          ),
        ),
      ),
    );
  }
}

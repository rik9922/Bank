import 'package:material_ui/material_ui.dart';

import '../models/demo_models.dart';
import '../theme/app_tokens.dart';

class ServicesScreen extends StatelessWidget {
  const ServicesScreen({
    super.key,
    this.onNavigateToAccounts,
    this.onNavigateToBeneficiaries,
  });

  final VoidCallback? onNavigateToAccounts;
  final VoidCallback? onNavigateToBeneficiaries;

  @override
  Widget build(BuildContext context) {
    return ListView(
      padding: const EdgeInsets.all(AppSpace.s16),
      children: [
        Text('Services', style: Theme.of(context).textTheme.titleLarge),
        const SizedBox(height: AppSpace.s4),
        Text(
          'Capability-aware directory — unavailable regulated products stay disabled.',
          style: Theme.of(context).textTheme.bodySmall,
        ),
        const SizedBox(height: AppSpace.s16),
        Card(
          child: Column(
            children: [
              _ServiceTile(
                icon: Icons.account_balance_outlined,
                title: 'Accounts & Statements',
                subtitle: 'Partner CBS-sourced snapshots & masked references',
                badge: 'SIMULATED',
                enabled: true,
                onTap: onNavigateToAccounts,
              ),
              Divider(),
              _ServiceTile(
                icon: Icons.credit_card_outlined,
                title: 'Cards & Controls',
                subtitle: 'Masked/tokenised only · Zero CVV or PIN stored',
                badge: 'SIMULATED',
                enabled: true,
              ),
              Divider(),
              _ServiceTile(
                icon: Icons.savings_outlined,
                title: 'FD / RD & Deposits',
                subtitle: 'Bank-owned deposit products (partner gated)',
                badge: 'PARTNER REQUIRED',
                enabled: false,
              ),
              Divider(),
              _ServiceTile(
                icon: Icons.verified_user_outlined,
                title: 'Insurance, Mutual Funds & Forex',
                subtitle: 'Hidden/disabled until authorised intermediary contract',
                badge: 'DISABLED',
                enabled: false,
              ),
            ],
          ),
        ),
        const SizedBox(height: AppSpace.s20),
        Text(
          'Distinct repayment & savings models',
          style: Theme.of(context).textTheme.titleMedium,
        ),
        const SizedBox(height: AppSpace.s4),
        Text(
          'Never merged into one generic EMI type (PDR-006 / LND-003).',
          style: Theme.of(context).textTheme.bodySmall,
        ),
        const SizedBox(height: AppSpace.s8),
        Card(
          child: Column(
            children: [
              for (var i = 0; i < RepaymentType.values.length; i++) ...[
                if (i > 0) const Divider(),
                ListTile(
                  minTileHeight: 60,
                  leading: Icon(
                    i == 3 ? Icons.flag_outlined : Icons.calendar_month_outlined,
                    color: AppColors.brandPrimary,
                  ),
                  title: Text(
                    RepaymentType.values[i].label,
                    style: const TextStyle(fontWeight: FontWeight.w500),
                  ),
                  subtitle: Text(
                    RepaymentType.values[i].subtitle,
                    style: Theme.of(context).textTheme.bodySmall,
                  ),
                ),
              ],
            ],
          ),
        ),
      ],
    );
  }
}

class _ServiceTile extends StatelessWidget {
  const _ServiceTile({
    required this.icon,
    required this.title,
    required this.subtitle,
    required this.badge,
    required this.enabled,
    this.onTap,
  });

  final IconData icon;
  final String title;
  final String subtitle;
  final String badge;
  final bool enabled;
  final VoidCallback? onTap;

  @override
  Widget build(BuildContext context) {
    return InkWell(
      onTap: enabled && onTap != null ? onTap : null,
      borderRadius: BorderRadius.circular(AppRadius.md),
      child: ListTile(
        minTileHeight: 64,
        enabled: enabled,
        leading: Icon(
          icon,
          color: enabled ? AppColors.brandPrimary : AppColors.textMuted,
        ),
        title: Text(title, style: const TextStyle(fontWeight: FontWeight.w500)),
        subtitle: Text(subtitle, style: Theme.of(context).textTheme.bodySmall),
        trailing: Container(
          padding: const EdgeInsets.symmetric(
            horizontal: AppSpace.s8,
            vertical: AppSpace.s4,
          ),
          decoration: BoxDecoration(
            color: enabled ? AppColors.brandTint : AppColors.bgSurfaceSubtle,
            borderRadius: BorderRadius.circular(AppRadius.xs),
          ),
          child: Text(
            badge,
            style: TextStyle(
              color: enabled ? AppColors.brandPrimary : AppColors.textMuted,
              fontSize: 10,
              fontWeight: FontWeight.w600,
            ),
          ),
        ),
      ),
    );
  }
}

import 'package:material_ui/material_ui.dart';

import '../models/demo_models.dart';
import '../theme/app_tokens.dart';

/// Persistent non-production disclosure banner (SCOPE_AND_OPERATING_MODES.md).
class SimulatedBanner extends StatelessWidget {
  const SimulatedBanner({
    super.key,
    this.mode = DemoFixtures.mode,
  });

  final OperatingMode mode;

  @override
  Widget build(BuildContext context) {
    if (mode == OperatingMode.production) {
      return const SizedBox.shrink();
    }
    return Semantics(
      label: 'Operating mode ${mode.label}: synthetic demo data only',
      child: Container(
        width: double.infinity,
        padding: const EdgeInsets.symmetric(
          horizontal: AppSpace.s16,
          vertical: AppSpace.s8,
        ),
        color: AppColors.warningBg,
        child: Row(
          children: [
            const Icon(
              Icons.science_outlined,
              size: 16,
              color: AppColors.warningText,
            ),
            const SizedBox(width: AppSpace.s8),
            Expanded(
              child: Text(
                '${mode.label} MODE · Synthetic demo data — not real balances or live banking',
                style: const TextStyle(
                  color: AppColors.warningText,
                  fontSize: 12,
                  fontWeight: FontWeight.w500,
                ),
              ),
            ),
          ],
        ),
      ),
    );
  }
}

/// Accessible status badge pairing colour + icon + text label (WCAG 2.2 AA).
/// `UNKNOWN` is intentionally distinct from `FAILED` and `PENDING`.
class StatusBadge extends StatelessWidget {
  const StatusBadge({super.key, required this.status});

  final TxnStatus status;

  @override
  Widget build(BuildContext context) {
    final (Color bg, Color fg, IconData icon) = switch (status) {
      TxnStatus.success => (
          AppColors.successBg,
          AppColors.successText,
          Icons.check_circle_outline,
        ),
      TxnStatus.pending => (
          AppColors.warningBg,
          AppColors.warningText,
          Icons.schedule_outlined,
        ),
      TxnStatus.unknown => (
          AppColors.unknownBg,
          AppColors.unknownText,
          Icons.help_outline,
        ),
      TxnStatus.failed => (
          AppColors.dangerBg,
          AppColors.dangerText,
          Icons.cancel_outlined,
        ),
    };

    return Semantics(
      label: 'Status ${status.displayLabel}',
      child: Container(
        padding: const EdgeInsets.symmetric(
          horizontal: AppSpace.s8,
          vertical: AppSpace.s4,
        ),
        decoration: BoxDecoration(
          color: bg,
          borderRadius: BorderRadius.circular(AppRadius.xs),
        ),
        child: Row(
          mainAxisSize: MainAxisSize.min,
          children: [
            Icon(icon, size: 14, color: fg),
            const SizedBox(width: AppSpace.s4),
            Text(
              status.displayLabel,
              style: TextStyle(
                color: fg,
                fontSize: 12,
                fontWeight: FontWeight.w600,
              ),
            ),
          ],
        ),
      ),
    );
  }
}

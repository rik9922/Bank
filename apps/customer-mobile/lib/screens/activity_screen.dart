import 'package:material_ui/material_ui.dart';

import '../models/demo_models.dart';
import '../theme/app_tokens.dart';
import '../widgets/shared_widgets.dart';

class ActivityScreen extends StatefulWidget {
  const ActivityScreen({super.key});

  @override
  State<ActivityScreen> createState() => _ActivityScreenState();
}

class _ActivityScreenState extends State<ActivityScreen> {
  TxnStatus? _filter;

  @override
  Widget build(BuildContext context) {
    final items = _filter == null
        ? DemoFixtures.activity
        : DemoFixtures.activity.where((a) => a.status == _filter).toList();

    return ListView(
      padding: const EdgeInsets.all(AppSpace.s16),
      children: [
        Text('Activity', style: Theme.of(context).textTheme.titleLarge),
        const SizedBox(height: AppSpace.s4),
        Text(
          'Unified timeline with source, UTR reference, and honest finality status.',
          style: Theme.of(context).textTheme.bodySmall,
        ),
        const SizedBox(height: AppSpace.s12),
        SingleChildScrollView(
          scrollDirection: Axis.horizontal,
          child: Row(
            children: [
              ChoiceChip(
                label: const Text('All'),
                selected: _filter == null,
                onSelected: (_) => setState(() => _filter = null),
              ),
              const SizedBox(width: AppSpace.s8),
              for (final status in TxnStatus.values) ...[
                ChoiceChip(
                  label: Text(status.displayLabel),
                  selected: _filter == status,
                  onSelected: (_) => setState(() => _filter = status),
                ),
                const SizedBox(width: AppSpace.s8),
              ],
            ],
          ),
        ),
        const SizedBox(height: AppSpace.s12),
        if (items.isEmpty)
          Card(
            child: Padding(
              padding: const EdgeInsets.all(AppSpace.s24),
              child: Text(
                'No matching simulated transactions.',
                style: Theme.of(context).textTheme.bodyMedium,
              ),
            ),
          )
        else
          Card(
            child: Column(
              children: [
                for (var i = 0; i < items.length; i++) ...[
                  if (i > 0) const Divider(),
                  _ActivityDetailRow(item: items[i]),
                ],
              ],
            ),
          ),
      ],
    );
  }
}

class _ActivityDetailRow extends StatelessWidget {
  const _ActivityDetailRow({required this.item});

  final DemoActivityItem item;

  @override
  Widget build(BuildContext context) {
    return Padding(
      padding: const EdgeInsets.all(AppSpace.s16),
      child: Column(
        crossAxisAlignment: CrossAxisAlignment.start,
        children: [
          Row(
            crossAxisAlignment: CrossAxisAlignment.start,
            children: [
              Expanded(
                child: Text(
                  item.title,
                  style: const TextStyle(
                    fontSize: 14,
                    fontWeight: FontWeight.w600,
                    color: AppColors.textPrimary,
                  ),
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
          const SizedBox(height: AppSpace.s4),
          Text(
            '${item.counterparty} · ${item.providerLabel}',
            style: Theme.of(context).textTheme.bodySmall,
          ),
          const SizedBox(height: AppSpace.s4),
          Text(
            'Ref: ${item.utrRef} · ${item.timestampLabel}',
            style: const TextStyle(
              fontFamily: 'IBM Plex Mono',
              fontSize: 11,
              color: AppColors.textMuted,
            ),
          ),
          const SizedBox(height: AppSpace.s8),
          StatusBadge(status: item.status),
          if (item.note != null) ...[
            const SizedBox(height: AppSpace.s8),
            Text(
              item.note!,
              style: Theme.of(context).textTheme.bodySmall,
            ),
          ],
        ],
      ),
    );
  }
}

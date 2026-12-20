import 'package:material_ui/material_ui.dart';

import '../models/demo_models.dart';
import '../theme/app_tokens.dart';
import '../widgets/shared_widgets.dart';

/// P12: Beneficiaries screen — payee lifecycle with cooling period (ACC-004).
///
/// Mirrors the Java `Beneficiary` domain model:
/// - New beneficiaries enter COOLING for 24h before transfers are permitted
/// - Soft deletion retains audit timestamp (never silent hard delete)
/// - Simulated UI backed by the accounts service domain rules
class BeneficiariesScreen extends StatefulWidget {
  const BeneficiariesScreen({super.key});

  @override
  State<BeneficiariesScreen> createState() => _BeneficiariesScreenState();
}

class _BeneficiariesScreenState extends State<BeneficiariesScreen> {
  late List<_BeneficiaryItem> _beneficiaries;
  final _nameController = TextEditingController();
  final _refController = TextEditingController();
  final _ifscController = TextEditingController();

  @override
  void initState() {
    super.initState();
    _beneficiaries = DemoFixtures.initialBeneficiaries
        .map((b) => _BeneficiaryItem.fromDemo(b))
        .toList();
  }

  @override
  void dispose() {
    _nameController.dispose();
    _refController.dispose();
    _ifscController.dispose();
    super.dispose();
  }

  void _openAddDialog() {
    _nameController.clear();
    _refController.clear();
    _ifscController.clear();
    showDialog<bool>(
      context: context,
      builder: (ctx) => AlertDialog(
        title: const Text('Add Beneficiary'),
        content: Column(
          mainAxisSize: MainAxisSize.min,
          children: [
            TextField(
              controller: _nameController,
              decoration: const InputDecoration(labelText: 'Display name'),
            ),
            const SizedBox(height: 12),
            TextField(
              controller: _refController,
              decoration: const InputDecoration(
                labelText: 'Masked account ref (XXXX **** )',
              ),
            ),
            const SizedBox(height: 12),
            TextField(
              controller: _ifscController,
              decoration: const InputDecoration(labelText: 'IFSC / VPA'),
            ),
          ],
        ),
        actions: [
          TextButton(
            onPressed: () => Navigator.of(ctx).pop(false),
            child: const Text('Cancel'),
          ),
          FilledButton(
            onPressed: () => _submitBeneficiary(ctx),
            child: const Text('Add'),
          ),
        ],
      ),
    );
  }

  void _submitBeneficiary(BuildContext ctx) {
    if (_nameController.text.trim().isEmpty ||
        _refController.text.trim().isEmpty ||
        _ifscController.text.trim().isEmpty) {
      return;
    }
    final now = DateTime.now().toUtc();
    setState(() {
      _beneficiaries.add(
        _BeneficiaryItem(
          beneficiaryId: 'ben_sim_${now.millisecondsSinceEpoch}',
          displayName: _nameController.text.trim(),
          maskedAccountRef: 'XXXX ${_refController.text.trim()}',
          ifscOrVpa: _ifscController.text.trim(),
          status: 'COOLING',
          createdAtUtc: now,
          coolingEndsAtUtc: now.add(const Duration(hours: 24)),
          deletedAtUtc: null,
        ),
      );
    });
    Navigator.of(ctx).pop(true);
  }

  void _activate(_BeneficiaryItem b) {
    if (b.status == 'DELETED') {
      _showNotice(text: 'Cannot activate a deleted beneficiary.');
      return;
    }
    final now = DateTime.now().toUtc();
    if (now.isBefore(b.coolingEndsAtUtc)) {
      _showNotice(
        text: 'Still in cooling window until ${_fmt(b.coolingEndsAtUtc)} — transfer not yet permitted (ACC-004).',
      );
      return;
    }
    setState(() {
      _beneficiaries = _beneficiaries.map((x) {
        return x.beneficiaryId == b.beneficiaryId
            ? x.copyWith(status: 'ACTIVE')
            : x;
      }).toList();
    });
    _showNotice(text: 'Beneficiary activated — transfers now permitted.');
  }

  void _softDelete(_BeneficiaryItem b) {
    setState(() {
      _beneficiaries = _beneficiaries.map((x) {
        return x.beneficiaryId == b.beneficiaryId
            ? x.copyWith(
                status: 'DELETED', deletedAtUtc: DateTime.now().toUtc())
            : x;
      }).toList();
    });
    _showNotice(text: 'Beneficiary soft-deleted — audit history retained.');
  }

  void _showNotice({required String text}) {
    if (!mounted) return;
    ScaffoldMessenger.of(context).showSnackBar(
      SnackBar(content: Text(text), duration: const Duration(seconds: 4)),
    );
  }

  String _fmt(DateTime d) =>
      '${d.hour.toString().padLeft(2, '0')}:${d.minute.toString().padLeft(2, '0')} UTC';

  bool _canTransfer(_BeneficiaryItem b) {
    if (b.status == 'DELETED') return false;
    return !DateTime.now().toUtc().isBefore(b.coolingEndsAtUtc);
  }

  @override
  Widget build(BuildContext context) {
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
                    'Saved Beneficiaries',
                    style: Theme.of(context).textTheme.titleLarge,
                  ),
                  const SizedBox(height: AppSpace.s4),
                  Text(
                    'Cooling period enforced before transfer · Soft delete retains audit history (ACC-004)',
                    style: Theme.of(context).textTheme.bodySmall,
                  ),
                  const SizedBox(height: AppSpace.s16),
                  Row(
                    children: [
                      Expanded(
                        child: OutlinedButton.icon(
                          onPressed: _openAddDialog,
                          icon: const Icon(Icons.person_add, size: 18),
                          label: const Text('Add Beneficiary'),
                        ),
                      ),
                    ],
                  ),
                  const SizedBox(height: AppSpace.s20),
                  if (_beneficiaries.isEmpty)
                    Card(
                      child: Padding(
                        padding: const EdgeInsets.all(AppSpace.s24),
                        child: Column(
                          mainAxisSize: MainAxisSize.min,
                          children: [
                            const Icon(
                              Icons.people_outline,
                              size: 48,
                              color: AppColors.textMuted,
                            ),
                            const SizedBox(height: AppSpace.s16),
                            Text(
                              'No beneficiaries yet',
                              style: Theme.of(context).textTheme.titleMedium,
                            ),
                            const SizedBox(height: AppSpace.s8),
                            Text(
                              'Add a payee — it enters a 24h cooling window before transfers are permitted.',
                              style: Theme.of(context).textTheme.bodySmall,
                              textAlign: TextAlign.center,
                            ),
                          ],
                        ),
                      ),
                    )
                  else
                    for (var i = 0; i < _beneficiaries.length; i++) ...[
                      if (i > 0) const Divider(),
                      _BeneficiaryCard(
                        item: _beneficiaries[i],
                        canTransfer: _canTransfer(_beneficiaries[i]),
                        onActivate: () => _activate(_beneficiaries[i]),
                        onDelete: () => _softDelete(_beneficiaries[i]),
                      ),
                    ],
                ],
              ),
            ),
          ],
        ),
      ),
    );
  }
}

/// Internal beneficiary UI model (mirrors Java Beneficiary domain, ACC-004).
class _BeneficiaryItem {
  const _BeneficiaryItem({
    required this.beneficiaryId,
    required this.displayName,
    required this.maskedAccountRef,
    required this.ifscOrVpa,
    required this.status,
    required this.createdAtUtc,
    required this.coolingEndsAtUtc,
    this.deletedAtUtc,
  });

  factory _BeneficiaryItem.fromDemo(dynamic demo) {
    return _BeneficiaryItem(
      beneficiaryId: demo.beneficiaryId,
      displayName: demo.displayName,
      maskedAccountRef: demo.maskedAccountRef,
      ifscOrVpa: demo.ifscOrVpa,
      status: demo.status,
      createdAtUtc: DateTime.parse(demo.createdAtUtc).toUtc(),
      coolingEndsAtUtc: DateTime.parse(demo.coolingEndsAtUtc).toUtc(),
      deletedAtUtc: demo.deletedAtUtc != null
          ? DateTime.parse(demo.deletedAtUtc!).toUtc()
          : null,
    );
  }

  final String beneficiaryId;
  final String displayName;
  final String maskedAccountRef;
  final String ifscOrVpa;
  final String status;
  final DateTime createdAtUtc;
  final DateTime coolingEndsAtUtc;
  final DateTime? deletedAtUtc;

  _BeneficiaryItem copyWith({
    String? status,
    DateTime? deletedAtUtc,
  }) {
    return _BeneficiaryItem(
      beneficiaryId: beneficiaryId,
      displayName: displayName,
      maskedAccountRef: maskedAccountRef,
      ifscOrVpa: ifscOrVpa,
      status: status ?? this.status,
      createdAtUtc: createdAtUtc,
      coolingEndsAtUtc: coolingEndsAtUtc,
      deletedAtUtc: deletedAtUtc ?? this.deletedAtUtc,
    );
  }
}

class _BeneficiaryCard extends StatelessWidget {
  const _BeneficiaryCard({
    required this.item,
    required this.canTransfer,
    required this.onActivate,
    required this.onDelete,
  });

  final _BeneficiaryItem item;
  final bool canTransfer;
  final VoidCallback onActivate;
  final VoidCallback onDelete;

  @override
  Widget build(BuildContext context) {
    final isDeleted = item.status == 'DELETED';
    final inCooling = item.status == 'COOLING';

    return Card(
      child: Padding(
        padding: const EdgeInsets.all(AppSpace.s16),
        child: Column(
          crossAxisAlignment: CrossAxisAlignment.start,
          children: [
            Row(
              children: [
                Expanded(
                  child: Column(
                    crossAxisAlignment: CrossAxisAlignment.start,
                    children: [
                      Text(
                        item.displayName,
                        style: const TextStyle(
                          fontWeight: FontWeight.w600,
                          fontSize: 15,
                        ),
                      ),
                      const SizedBox(height: AppSpace.s4),
                      Text(
                        '${item.maskedAccountRef} · ${item.ifscOrVpa}',
                        style: const TextStyle(
                          color: AppColors.textSecondary,
                          fontSize: 12,
                        ),
                      ),
                    ],
                  ),
                ),
                Column(
                  crossAxisAlignment: CrossAxisAlignment.end,
                  children: [
                    Container(
                      padding: const EdgeInsets.symmetric(
                        horizontal: AppSpace.s8,
                        vertical: AppSpace.s4,
                      ),
                      decoration: BoxDecoration(
                        color: isDeleted
                            ? AppColors.dangerBg
                            : inCooling
                            ? AppColors.warningBg
                            : AppColors.successBg,
                        borderRadius: BorderRadius.circular(AppRadius.xs),
                      ),
                      child: Text(
                        isDeleted
                            ? 'DELETED'
                            : inCooling
                            ? 'COOLING'
                            : 'ACTIVE',
                        style: TextStyle(
                          color: isDeleted
                              ? AppColors.dangerText
                              : inCooling
                              ? AppColors.warningText
                              : AppColors.successText,
                          fontSize: 10,
                          fontWeight: FontWeight.w600,
                        ),
                      ),
                    ),
                    if (inCooling) ...[
                      SizedBox(height: AppSpace.s8),
                      Text(
                        'Until ${_fmt(item.coolingEndsAtUtc)}',
                        style: const TextStyle(
                          color: AppColors.warningText,
                          fontSize: 10,
                        ),
                      ),
                    ],
                  ],
                ),
              ],
            ),
            const SizedBox(height: AppSpace.s12),
            Row(
              children: [
                if (!isDeleted && !inCooling)
                  Expanded(
                    child: FilledButton(
                      onPressed: canTransfer ? onActivate : null,
                      child: const Text('Activate for Transfer'),
                    ),
                  ),
                if (!isDeleted && !inCooling) const SizedBox(width: AppSpace.s8),
                if (!isDeleted && !inCooling)
                  Expanded(
                    child: OutlinedButton(
                      onPressed: onDelete,
                      child: const Text('Delete'),
                    ),
                  ),
                if (isDeleted || inCooling)
                  Expanded(
                    child: OutlinedButton(
                      onPressed: isDeleted ? null : onActivate,
                      child: Text(
                        isDeleted ? 'Deleted' : 'Wait for Cooling',
                      ),
                    ),
                  ),
              ],
            ),
            if (item.deletedAtUtc != null) ...[
              const SizedBox(height: AppSpace.s8),
              Text(
                'Soft-deleted at ${_fmt(item.deletedAtUtc!)} — audit history retained.',
                style: const TextStyle(
                  color: AppColors.textMuted,
                  fontSize: 11,
                ),
              ),
            ],
          ],
        ),
      ),
    );
  }

  String _fmt(DateTime d) =>
      '${d.hour.toString().padLeft(2, '0')}:${d.minute.toString().padLeft(2, '0')} UTC';
}

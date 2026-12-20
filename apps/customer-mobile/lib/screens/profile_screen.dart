import 'package:material_ui/material_ui.dart';

import '../models/demo_models.dart';
import '../theme/app_tokens.dart';

class ProfileScreen extends StatefulWidget {
  const ProfileScreen({super.key});

  @override
  State<ProfileScreen> createState() => _ProfileScreenState();
}

class _ProfileScreenState extends State<ProfileScreen> {
  bool _optionalOffersConsent = false;
  late List<DemoDevice> _devices;

  @override
  void initState() {
    super.initState();
    _devices = List.of(DemoFixtures.initialDevices);
  }

  void _revokeDevice(String deviceId) {
    setState(() {
      _devices = _devices
          .map((d) => d.deviceId == deviceId ? d.copyWith(revoked: true) : d)
          .toList();
    });
  }

  @override
  Widget build(BuildContext context) {
    return ListView(
      padding: const EdgeInsets.all(AppSpace.s16),
      children: [
        Text('Profile & Security', style: Theme.of(context).textTheme.titleLarge),
        const SizedBox(height: AppSpace.s16),
        Card(
          child: Padding(
            padding: const EdgeInsets.all(AppSpace.s16),
            child: Row(
              children: [
                const CircleAvatar(
                  backgroundColor: AppColors.brandTint,
                  child: Icon(Icons.person_outline, color: AppColors.brandPrimary),
                ),
                const SizedBox(width: AppSpace.s12),
                Expanded(
                  child: Column(
                    crossAxisAlignment: CrossAxisAlignment.start,
                    children: [
                      Text(
                        DemoFixtures.customerName,
                        style: Theme.of(context).textTheme.titleMedium,
                      ),
                      Text(
                        DemoFixtures.maskedPhone,
                        style: Theme.of(context).textTheme.bodySmall,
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
                    color: AppColors.bgSurfaceSubtle,
                    borderRadius: BorderRadius.circular(AppRadius.xs),
                  ),
                  child: const Text(
                    DemoFixtures.role,
                    style: TextStyle(
                      fontSize: 11,
                      fontWeight: FontWeight.w600,
                      color: AppColors.textPrimary,
                    ),
                  ),
                ),
              ],
            ),
          ),
        ),
        const SizedBox(height: AppSpace.s20),
        Text(
          'Consent & Privacy Centre (DPDP)',
          style: Theme.of(context).textTheme.titleMedium,
        ),
        const SizedBox(height: AppSpace.s8),
        Card(
          child: SwitchListTile(
            title: const Text('Optional offers & insights consent'),
            subtitle: Text(
              _optionalOffersConsent
                  ? 'Granted (simulated receipt v1.0) — revocable anytime'
                  : 'Revoked — no optional marketing processing',
              style: Theme.of(context).textTheme.bodySmall,
            ),
            value: _optionalOffersConsent,
            onChanged: (v) => setState(() => _optionalOffersConsent = v),
          ),
        ),
        const SizedBox(height: AppSpace.s20),
        Text(
          'Trusted Devices & Sessions',
          style: Theme.of(context).textTheme.titleMedium,
        ),
        const SizedBox(height: AppSpace.s8),
        Card(
          child: Column(
            children: [
              for (var i = 0; i < _devices.length; i++) ...[
                if (i > 0) const Divider(),
                ListTile(
                  minTileHeight: 64,
                  leading: Icon(
                    Icons.smartphone_outlined,
                    color: _devices[i].revoked
                        ? AppColors.textMuted
                        : AppColors.brandPrimary,
                  ),
                  title: Text(_devices[i].label),
                  subtitle: Text(
                    _devices[i].revoked
                        ? 'Session revoked'
                        : '${_devices[i].platform} · ${_devices[i].lastSeen}',
                    style: Theme.of(context).textTheme.bodySmall,
                  ),
                  trailing: _devices[i].isCurrent
                      ? const Text(
                          'Current',
                          style: TextStyle(
                            color: AppColors.successText,
                            fontSize: 12,
                            fontWeight: FontWeight.w600,
                          ),
                        )
                      : _devices[i].revoked
                          ? const Text(
                              'Revoked',
                              style: TextStyle(
                                color: AppColors.textMuted,
                                fontSize: 12,
                              ),
                            )
                          : TextButton(
                              onPressed: () => _revokeDevice(_devices[i].deviceId),
                              child: const Text('Revoke'),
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

import '../services/platform_api_client.dart';

/// Operating mode & synthetic demo fixtures for P11 (`SIMULATED` only).
/// Zero real PII, zero real bank accounts, zero floating-point money types.
enum OperatingMode {
  simulated('SIMULATED'),
  sandbox('SANDBOX'),
  partnerUat('PARTNER_UAT'),
  production('PRODUCTION');

  const OperatingMode(this.label);
  final String label;
}

enum TxnStatus {
  success('SUCCESS', 'Confirmed'),
  pending('PENDING', 'Pending'),
  unknown('UNKNOWN', 'Checking status'),
  failed('FAILED', 'Failed');

  const TxnStatus(this.code, this.displayLabel);
  final String code;
  final String displayLabel;
}

enum RepaymentType {
  loanEmi('Loan EMI', 'Amortised lender instalment'),
  cardEmi('Card EMI', 'Issuer card balance conversion'),
  merchantEmi('Merchant EMI', 'Merchant-financed instalment'),
  recurringSavings('Savings Goal', 'Informational — not a bank deposit');

  const RepaymentType(this.label, this.subtitle);
  final String label;
  final String subtitle;
}

/// Decimal-safe INR formatter using integer minor units (paise).
/// Never converts through IEEE-754 double/float (PDR-013).
String formatInrMinor(int paise, {bool showSign = false}) {
  final isNegative = paise < 0;
  final absPaise = paise.abs();
  final rupees = absPaise ~/ 100;
  final remPaise = (absPaise % 100).toString().padLeft(2, '0');

  final digits = rupees.toString();
  final grouped = _indianGroup(digits);
  final sign = isNegative ? '−' : (showSign && paise > 0 ? '+' : '');
  return '$sign₹$grouped.$remPaise';
}

String _indianGroup(String digits) {
  if (digits.length <= 3) return digits;
  final last3 = digits.substring(digits.length - 3);
  var rest = digits.substring(0, digits.length - 3);
  final parts = <String>[];
  while (rest.length > 2) {
    parts.insert(0, rest.substring(rest.length - 2));
    rest = rest.substring(0, rest.length - 2);
  }
  if (rest.isNotEmpty) {
    parts.insert(0, rest);
  }
  return '${parts.join(',')},$last3';
}

class DemoAccount {
  const DemoAccount({
    required this.accountRef,
    required this.providerLabel,
    required this.maskedNumber,
    required this.availableBalanceMinor,
    required this.sourceTimestampLabel,
  });

  final String accountRef;
  final String providerLabel;
  final String maskedNumber;
  final int availableBalanceMinor;
  final String sourceTimestampLabel;
}

class DemoActivityItem {
  const DemoActivityItem({
    required this.id,
    required this.title,
    required this.counterparty,
    required this.utrRef,
    required this.providerLabel,
    required this.amountMinor,
    required this.timestampLabel,
    required this.status,
    this.note,
  });

  final String id;
  final String title;
  final String counterparty;
  final String utrRef;
  final String providerLabel;
  final int amountMinor;
  final String timestampLabel;
  final TxnStatus status;
  final String? note;
}

class DemoDevice {
  const DemoDevice({
    required this.deviceId,
    required this.label,
    required this.platform,
    required this.lastSeen,
    required this.isCurrent,
    required this.revoked,
  });

  final String deviceId;
  final String label;
  final String platform;
  final String lastSeen;
  final bool isCurrent;
  final bool revoked;

  DemoDevice copyWith({bool? revoked}) => DemoDevice(
    deviceId: deviceId,
    label: label,
    platform: platform,
    lastSeen: lastSeen,
    isCurrent: isCurrent,
    revoked: revoked ?? this.revoked,
  );
}

abstract final class DemoFixtures {
  static const String role = 'CUSTOMER'; // PDR-004: CUSTOMER only in mobile app
  static const OperatingMode mode = OperatingMode.simulated;
  static const String customerName = 'Aarav Sample';
  static const String maskedPhone = '+91 90000 00001';
  static const String tenantLabel = 'Demo Institution India (Simulated)';

  static const DemoAccount primaryAccount = DemoAccount(
    accountRef: 'acct_sim_001',
    providerLabel: 'sim-bank-alpha (Synthetic CBS)',
    maskedNumber: 'XXXX 4821',
    availableBalanceMinor: 12450000, // ₹1,24,500.00
    sourceTimestampLabel: '20 Dec 2026, 17:00 IST',
  );

  /// Synthetic CanonicalAccountSnapshot used when the live API is unreachable.
  static CanonicalAccountSnapshot primaryAccountSnapshot =
      const CanonicalAccountSnapshot(
    providerId: 'sim-bank-alpha',
    accountRef: 'acct_sim_001',
    maskedNumber: 'XXXX 4821',
    availableBalanceMinor: 12450000,
    currency: 'INR',
    status: 'ACTIVE',
    mappingVersion: 'v1.0',
    sourceTimestampUtc: '2026-12-20T17:00:00Z',
    mode: 'SIMULATED',
  );

  static const List<DemoActivityItem> activity = [
    DemoActivityItem(
      id: 'tx_sim_01',
      title: 'Transfer to Demo Payee',
      counterparty: 'payee@simpsp',
      utrRef: 'SIMUTR20261220001',
      providerLabel: 'sim-upi-psp',
      amountMinor: -50000,
      timestampLabel: '20 Dec 2026, 16:45 IST',
      status: TxnStatus.unknown,
      note: 'Provider timed out after submission. Do not pay again — checking status.',
    ),
    DemoActivityItem(
      id: 'tx_sim_02',
      title: 'Mobile Prepaid Recharge',
      counterparty: 'SIM_OP_A · DL (Plan SIM_PRE_299)',
      utrRef: 'SIMRCH20261220042',
      providerLabel: 'sim-telecom-airtel-style',
      amountMinor: -29900,
      timestampLabel: '20 Dec 2026, 14:12 IST',
      status: TxnStatus.success,
    ),
    DemoActivityItem(
      id: 'tx_sim_03',
      title: 'Electricity Bill Payment',
      counterparty: 'Demo Utility Biller',
      utrRef: 'SIMBIL20261219088',
      providerLabel: 'sim-biller-bbps-style',
      amountMinor: -148050,
      timestampLabel: '19 Dec 2026, 19:20 IST',
      status: TxnStatus.pending,
      note: 'Awaiting authoritative confirmation from simulated biller.',
    ),
    DemoActivityItem(
      id: 'tx_sim_04',
      title: 'Synthetic Salary Credit',
      counterparty: 'Demo Employer Pvt Ltd',
      utrRef: 'SIMNEFT20261218007',
      providerLabel: 'sim-bank-alpha',
      amountMinor: 4500000,
      timestampLabel: '18 Dec 2026, 10:02 IST',
      status: TxnStatus.success,
    ),
    DemoActivityItem(
      id: 'tx_sim_05',
      title: 'Transfer Rejected (Pre-submit)',
      counterparty: 'Beneficiary in Cooling Period',
      utrRef: 'N/A',
      providerLabel: 'sim-bank-alpha',
      amountMinor: -200000,
      timestampLabel: '17 Dec 2026, 11:30 IST',
      status: TxnStatus.failed,
      note: 'Stopped before submission — cooling window still active.',
    ),
  ];

  static const List<DemoDevice> initialDevices = [
    DemoDevice(
      deviceId: 'dev_sim_current',
      label: 'Current Demo Handset',
      platform: 'Android / iOS (Simulated)',
      lastSeen: 'Active now',
      isCurrent: true,
      revoked: false,
    ),
    DemoDevice(
      deviceId: 'dev_sim_old',
      label: 'Previous Test Device',
      platform: 'Android',
      lastSeen: '12 Dec 2026, 09:15 IST',
      isCurrent: false,
      revoked: false,
    ),
  ];

  static const List<BeneficiaryItem> initialBeneficiaries = [
    BeneficiaryItem(
      beneficiaryId: 'ben_sim_001',
      displayName: 'Demo Payee One',
      maskedAccountRef: 'XXXX 9012',
      ifscOrVpa: 'SIMB0000123',
      status: 'ACTIVE',
      createdAtUtc: '2026-12-18T10:00:00Z',
      coolingEndsAtUtc: '2026-12-19T10:00:00Z',
      deletedAtUtc: null,
    ),
    BeneficiaryItem(
      beneficiaryId: 'ben_sim_002',
      displayName: 'Demo Payee Two',
      maskedAccountRef: 'XXXX 3345',
      ifscOrVpa: 'SIMB0000456',
      status: 'COOLING',
      createdAtUtc: '2026-12-20T08:00:00Z',
      coolingEndsAtUtc: '2026-12-21T08:00:00Z',
      deletedAtUtc: null,
    ),
  ];
}

/// Internal beneficiary model used by demo fixtures (mirrors Java Beneficiary domain).
class BeneficiaryItem {
  const BeneficiaryItem({
    required this.beneficiaryId,
    required this.displayName,
    required this.maskedAccountRef,
    required this.ifscOrVpa,
    required this.status,
    required this.createdAtUtc,
    required this.coolingEndsAtUtc,
    this.deletedAtUtc,
  });

  final String beneficiaryId;
  final String displayName;
  final String maskedAccountRef;
  final String ifscOrVpa;
  final String status;
  final String createdAtUtc;
  final String coolingEndsAtUtc;
  final String? deletedAtUtc;
}

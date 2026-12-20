import 'dart:convert';
import 'dart:io';

/// Partner-sourced canonical account snapshot decoded from APISIX / platform-api.
/// Uses strict integer minor units (`int`, paise) — zero floating-point math (PDR-013).
class CanonicalAccountSnapshot {
  const CanonicalAccountSnapshot({
    required this.providerId,
    required this.accountRef,
    required this.maskedNumber,
    required this.availableBalanceMinor,
    required this.currency,
    required this.status,
    required this.mappingVersion,
    required this.sourceTimestampUtc,
    required this.mode,
  });

  final String providerId;
  final String accountRef;
  final String maskedNumber;
  final int availableBalanceMinor;
  final String currency;
  final String status;
  final String mappingVersion;
  final String sourceTimestampUtc;
  final String mode;

  factory CanonicalAccountSnapshot.fromJson(Map<String, dynamic> json) {
    final masked = json['masked_number']?.toString() ?? '';
    final sourceTs = json['source_timestamp_utc']?.toString() ?? '';
    final minor = json['available_balance_minor'];
    if (!masked.startsWith('XXXX ')) {
      throw const FormatException('Account number must be masked as XXXX ****');
    }
    if (sourceTs.isEmpty) {
      throw const FormatException('source_timestamp_utc is mandatory (ACC-001)');
    }
    if (minor is! int) {
      throw const FormatException(
        'available_balance_minor must be an integer (PDR-013)',
      );
    }
    return CanonicalAccountSnapshot(
      providerId: json['provider_id']?.toString() ?? '',
      accountRef: json['account_ref']?.toString() ?? '',
      maskedNumber: masked,
      availableBalanceMinor: minor,
      currency: json['currency']?.toString() ?? 'INR',
      status: json['status']?.toString() ?? 'UNKNOWN',
      mappingVersion: json['mapping_version']?.toString() ?? '',
      sourceTimestampUtc: sourceTs,
      mode: json['mode']?.toString() ?? 'SIMULATED',
    );
  }
}

/// Response decoded from `POST /api/v1/payments` (idempotent, minor units only).
class PaymentSubmissionResult {
  const PaymentSubmissionResult({
    required this.paymentId,
    required this.status,
    required this.amountMinor,
    required this.idempotentReplay,
    this.utrRef,
  });

  final String paymentId;
  final String status; // SUCCESS | UNKNOWN | FAILED | PENDING
  final int amountMinor;
  final bool idempotentReplay;
  final String? utrRef;

  factory PaymentSubmissionResult.fromJson(
    Map<String, dynamic> json, {
    int? httpStatus,
  }) {
    final minor = json['amount_minor'];
    if (minor is! int || minor <= 0) {
      throw const FormatException(
        'amount_minor must be a positive integer (PDR-013)',
      );
    }
    final rawStatus = json['status']?.toString() ?? 'UNKNOWN';
    final effectiveStatus = httpStatus == HttpStatus.accepted
        ? 'UNKNOWN'
        : rawStatus;
    return PaymentSubmissionResult(
      paymentId: json['payment_id']?.toString() ?? '',
      status: effectiveStatus,
      amountMinor: minor,
      idempotentReplay: json['idempotent_replay'] == true,
      utrRef: json['utr_ref']?.toString(),
    );
  }
}

/// Zero-dependency HTTP client connecting the Flutter shell to APISIX (:9080) or
/// platform-api (:8088). Override base URL with `--dart-define=API_BASE_URL=...`.
class PlatformApiClient {
  PlatformApiClient({
    this.baseUrl = const String.fromEnvironment(
      'API_BASE_URL',
      defaultValue: 'http://127.0.0.1:9080',
    ),
    this.timeout = const Duration(seconds: 3),
  });

  final String baseUrl;
  final Duration timeout;

  Future<List<CanonicalAccountSnapshot>> fetchCanonicalAccounts() async {
    final client = HttpClient()..connectionTimeout = timeout;
    try {
      final uri = Uri.parse('$baseUrl/api/v1/sim/accounts');
      final req = await client.getUrl(uri).timeout(timeout);
      final resp = await req.close().timeout(timeout);
      if (resp.statusCode != HttpStatus.ok) {
        throw HttpException(
          'Unexpected status ${resp.statusCode} from $uri',
          uri: uri,
        );
      }
      final body = await resp.transform(utf8.decoder).join();
      final decoded = jsonDecode(body) as Map<String, dynamic>;
      final list = decoded['accounts'] as List<dynamic>? ?? const [];
      return list
          .map(
            (e) => CanonicalAccountSnapshot.fromJson(e as Map<String, dynamic>),
          )
          .toList(growable: false);
    } finally {
      client.close(force: true);
    }
  }

  Future<PaymentSubmissionResult> submitPayment({
    required String tenantId,
    required String customerId,
    required String idempotencyKey,
    required int amountMinor,
  }) async {
    if (idempotencyKey.trim().isEmpty) {
      throw ArgumentError('idempotencyKey is required (PDR-013)');
    }
    if (amountMinor <= 0) {
      throw ArgumentError('amountMinor must be > 0 (PDR-013)');
    }
    final client = HttpClient()..connectionTimeout = timeout;
    try {
      final uri = Uri.parse('$baseUrl/api/v1/payments');
      final req = await client.postUrl(uri).timeout(timeout);
      req.headers.contentType = ContentType.json;
      req.write(
        jsonEncode({
          'tenant_id': tenantId,
          'customer_id': customerId,
          'idempotency_key': idempotencyKey,
          'amount_minor': amountMinor,
        }),
      );
      final resp = await req.close().timeout(timeout);
      final body = await resp.transform(utf8.decoder).join();
      final decoded = jsonDecode(body) as Map<String, dynamic>;
      if (resp.statusCode != HttpStatus.created &&
          resp.statusCode != HttpStatus.ok &&
          resp.statusCode != HttpStatus.accepted) {
        throw HttpException(
          'Payment rejected (${resp.statusCode}): $body',
          uri: uri,
        );
      }
      return PaymentSubmissionResult.fromJson(
        decoded,
        httpStatus: resp.statusCode,
      );
    } finally {
      client.close(force: true);
    }
  }
}

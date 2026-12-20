import 'package:customer_mobile/main.dart';
import 'package:customer_mobile/models/demo_models.dart';
import 'package:customer_mobile/screens/home_screen.dart';
import 'package:customer_mobile/screens/pay_screen.dart';
import 'package:customer_mobile/services/platform_api_client.dart';
import 'package:material_ui/material_ui.dart';
import 'package:flutter_test/flutter_test.dart';

class _FakePlatformApiClient extends PlatformApiClient {
  _FakePlatformApiClient(this.result, {this.paymentResult});
  final List<CanonicalAccountSnapshot> result;
  final PaymentSubmissionResult? paymentResult;

  @override
  Future<List<CanonicalAccountSnapshot>> fetchCanonicalAccounts() async =>
      result;

  @override
  Future<PaymentSubmissionResult> submitPayment({
    required String tenantId,
    required String customerId,
    required String idempotencyKey,
    required int amountMinor,
  }) async {
    return paymentResult ??
        PaymentSubmissionResult(
          paymentId: 'pay_fake_1',
          status: 'UNKNOWN',
          amountMinor: amountMinor,
          idempotentReplay: false,
        );
  }
}

void main() {
  group('Money formatting (decimal-safe minor units, PDR-013)', () {
    test('formats positive INR with Indian grouping', () {
      expect(formatInrMinor(12450000), '₹1,24,500.00');
      expect(formatInrMinor(50000, showSign: true), '+₹500.00');
      expect(formatInrMinor(99), '₹0.99');
    });

    test('formats negative INR without losing precision', () {
      expect(formatInrMinor(-148050, showSign: true), '−₹1,480.50');
    });
  });

  group('Customer App P11 shell & invariants', () {
    testWidgets('shows SIMULATED banner and partner-sourced balance on Home',
        (tester) async {
      await tester.pumpWidget(const FinancialPlatformApp());
      expect(
        find.textContaining('SIMULATED MODE'),
        findsOneWidget,
      );
      expect(find.text('₹1,24,500.00'), findsOneWidget);
      expect(find.textContaining('sim-bank-alpha'), findsOneWidget);
      expect(find.text('Checking status'), findsWidgets);
    });

    testWidgets('navigates all 5 tabs and enforces distinct EMI models',
        (tester) async {
      await tester.pumpWidget(const FinancialPlatformApp());

      // Pay tab + UNKNOWN timeout bottom sheet
      await tester.tap(find.text('Pay'));
      await tester.pumpAndSettle();
      expect(find.text('Pay & Transfer'), findsOneWidget);
      final unknownBtn = find.text('Simulate UNKNOWN timeout guidance');
      await tester.drag(find.byType(ListView), const Offset(0, -400));
      await tester.pumpAndSettle();
      await tester.tap(unknownBtn);
      await tester.pumpAndSettle();
      expect(
        find.text('Timeout after submission is NOT failure'),
        findsOneWidget,
      );
      await tester.tap(find.text('Got it'));
      await tester.pumpAndSettle();

      // Services tab: distinct Loan EMI / Card EMI / Merchant EMI / Savings Goal
      await tester.tap(find.text('Services'));
      await tester.pumpAndSettle();
      expect(find.text('Loan EMI'), findsOneWidget);
      expect(find.text('Card EMI'), findsOneWidget);
      expect(find.text('Merchant EMI'), findsOneWidget);
      expect(find.text('Savings Goal'), findsOneWidget);

      // Activity tab + filter by Checking status (UNKNOWN)
      await tester.tap(find.text('Activity'));
      await tester.pumpAndSettle();
      await tester.tap(find.widgetWithText(ChoiceChip, 'Checking status'));
      await tester.pumpAndSettle();
      expect(find.text('SIMUTR20261220001'), findsNothing);
      expect(find.textContaining('SIMUTR20261220001'), findsOneWidget);
      expect(find.text('Synthetic Salary Credit'), findsNothing);

      // Profile tab: CUSTOMER role only, consent toggle, device revoke
      await tester.tap(find.text('Profile'));
      await tester.pumpAndSettle();
      expect(find.text('CUSTOMER'), findsOneWidget);
      expect(find.text('SUPER_ADMIN'), findsNothing);
      expect(find.text('BANK_ADMIN'), findsNothing);

      await tester.tap(find.byType(Switch));
      await tester.pumpAndSettle();
      expect(
        find.textContaining('Granted (simulated receipt v1.0)'),
        findsOneWidget,
      );

      await tester.tap(find.text('Revoke'));
      await tester.pumpAndSettle();
      expect(find.text('Session revoked'), findsOneWidget);
    });
  });

  group('CanonicalAccountSnapshot parser (ACC-001 / PDR-013)', () {
    test('parses valid canonical integer minor units and source timestamp', () {
      final snap = CanonicalAccountSnapshot.fromJson({
        'provider_id': 'sim-bank-alpha',
        'account_ref': 'acct_sim_alpha_001',
        'masked_number': 'XXXX 4821',
        'available_balance_minor': 4250050,
        'currency': 'INR',
        'status': 'ACTIVE',
        'mapping_version': 'alpha-v1',
        'source_timestamp_utc': '2026-12-20T00:00:00Z',
        'mode': 'SIMULATED',
      });
      expect(snap.availableBalanceMinor, 4250050);
      expect(formatInrMinor(snap.availableBalanceMinor), '₹42,500.50');
    });

    test('rejects unmasked account, float balance, and missing timestamp', () {
      expect(
        () => CanonicalAccountSnapshot.fromJson({
          'masked_number': '123456789012',
          'available_balance_minor': 1000,
          'source_timestamp_utc': '2026-12-20T00:00:00Z',
        }),
        throwsFormatException,
      );
      expect(
        () => CanonicalAccountSnapshot.fromJson({
          'masked_number': 'XXXX 4821',
          'available_balance_minor': 12.34,
          'source_timestamp_utc': '2026-12-20T00:00:00Z',
        }),
        throwsFormatException,
      );
      expect(
        () => CanonicalAccountSnapshot.fromJson({
          'masked_number': 'XXXX 4821',
          'available_balance_minor': 1000,
          'source_timestamp_utc': '',
        }),
        throwsFormatException,
      );
    });

    testWidgets('HomeScreen refreshes live balance via PlatformApiClient',
        (tester) async {
      final fakeClient = _FakePlatformApiClient(const [
        CanonicalAccountSnapshot(
          providerId: 'sim-bank-alpha',
          accountRef: 'acct_sim_alpha_001',
          maskedNumber: 'XXXX 4821',
          availableBalanceMinor: 4250050,
          currency: 'INR',
          status: 'ACTIVE',
          mappingVersion: 'alpha-v1',
          sourceTimestampUtc: '2026-12-20T00:00:00Z',
          mode: 'SIMULATED',
        ),
      ]);
      await tester.pumpWidget(
        MaterialApp(
          home: Scaffold(
            body: HomeScreen(onNavigateTab: (_) {}, apiClient: fakeClient),
          ),
        ),
      );
      expect(find.text('₹1,24,500.00'), findsOneWidget);
      await tester.tap(find.text('Refresh live balance'));
      await tester.pumpAndSettle();
      expect(find.text('₹42,500.50'), findsOneWidget);
      expect(find.text('LIVE APISIX (:9080)'), findsOneWidget);
    });

    test('PaymentSubmissionResult forces UNKNOWN on HTTP 202 and checks minor int',
        () {
      final res = PaymentSubmissionResult.fromJson({
        'payment_id': 'pay_1',
        'status': 'PENDING',
        'amount_minor': 50000,
        'idempotent_replay': true,
      }, httpStatus: 202);
      expect(res.status, 'UNKNOWN');
      expect(res.idempotentReplay, isTrue);
      expect(
        () => PaymentSubmissionResult.fromJson({
          'payment_id': 'pay_bad',
          'status': 'SUCCESS',
          'amount_minor': -10,
        }),
        throwsFormatException,
      );
    });

    testWidgets('PayScreen surfaces UNKNOWN warning on 202 response',
        (tester) async {
      final fakeClient = _FakePlatformApiClient(
        const [],
        paymentResult: const PaymentSubmissionResult(
          paymentId: 'pay_unk_9',
          status: 'UNKNOWN',
          amountMinor: 50000,
          idempotentReplay: false,
        ),
      );
      await tester.pumpWidget(
        MaterialApp(
          home: Scaffold(body: PayScreen(apiClient: fakeClient)),
        ),
      );
      await tester.drag(find.byType(ListView), const Offset(0, -400));
      await tester.pumpAndSettle();
      await tester.tap(find.text('Submit ₹500.00 (SIMULATED API)'));
      await tester.pumpAndSettle();
      expect(find.textContaining('do NOT blind retry'), findsOneWidget);
      expect(find.textContaining('pay_unk_9'), findsOneWidget);
    });
  });
}

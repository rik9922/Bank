import 'package:customer_mobile/main.dart';
import 'package:customer_mobile/models/demo_models.dart';
import 'package:material_ui/material_ui.dart';
import 'package:flutter_test/flutter_test.dart';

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
}

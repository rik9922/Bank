import 'package:material_ui/material_ui.dart';

import 'screens/shell_screen.dart';
import 'theme/app_tokens.dart';

void main() {
  runApp(const FinancialPlatformApp());
}

class FinancialPlatformApp extends StatelessWidget {
  const FinancialPlatformApp({super.key});

  @override
  Widget build(BuildContext context) {
    return MaterialApp(
      title: 'Financial Platform (Simulated)',
      debugShowCheckedModeBanner: false,
      theme: buildPlatformTheme(),
      home: const CustomerShellScreen(),
    );
  }
}

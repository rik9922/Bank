import 'package:material_ui/material_ui.dart';

/// Semantic design tokens matching `docs/06-design/tokens/tokens.json`
/// (Visual Territory B — Contemporary Institutional, PDR-028, light-first).
/// All foreground/background pairs are verified WCAG 2.2 AA.
abstract final class AppColors {
  // Surfaces & neutrals
  static const Color bgCanvas = Color(0xFFF6F8F9);
  static const Color bgSurface = Color(0xFFFFFFFF);
  static const Color bgSurfaceSubtle = Color(0xFFEDF1F4);

  // Ink & text
  static const Color inkNavy = Color(0xFF0F1E30);
  static const Color textPrimary = inkNavy;
  static const Color textSecondary = Color(0xFF435568);
  static const Color textMuted = Color(0xFF5B6B7C);
  static const Color textInverse = Color(0xFFFFFFFF);

  // Borders
  static const Color borderSubtle = Color(0xFFDCE3E9);
  static const Color borderStrong = Color(0xFF6D7D8E);

  // Brand (Tenant-overridable in white-label deployments; statuses stay locked)
  static const Color brandPrimary = Color(0xFF0B6B58);
  static const Color brandPrimaryHover = Color(0xFF085445);
  static const Color brandTint = Color(0xFFE8F4F0);
  static const Color brandAccentBorder = Color(0xFFCFE8E0);

  // Semantic status pairs (ALWAYS paired with icon + text label)
  static const Color successText = Color(0xFF14633A);
  static const Color successBg = Color(0xFFE7F5ED);

  static const Color warningText = Color(0xFF8A4B08);
  static const Color warningBg = Color(0xFFFDF3E3);

  static const Color unknownText = Color(0xFF5A3B7A);
  static const Color unknownBg = Color(0xFFF2ECF8);

  static const Color dangerText = Color(0xFF9E1C20);
  static const Color dangerBg = Color(0xFFFDECEC);

  static const Color infoText = Color(0xFF0D4F7A);
  static const Color infoBg = Color(0xFFE8F2F9);
}

abstract final class AppSpace {
  static const double s4 = 4;
  static const double s8 = 8;
  static const double s12 = 12;
  static const double s16 = 16;
  static const double s20 = 20;
  static const double s24 = 24;
  static const double s32 = 32;
}

abstract final class AppRadius {
  static const double xs = 4;
  static const double sm = 6;
  static const double md = 8;
  static const double lg = 12;
  static const double xl = 16;
}

abstract final class AppMotion {
  static const Duration fast = Duration(milliseconds: 150);
  static const Duration standard = Duration(milliseconds: 220);
  static const Duration reduced = Duration(milliseconds: 80);

  static Duration effective(BuildContext context, Duration normal) {
    return MediaQuery.disableAnimationsOf(context) ? reduced : normal;
  }
}

ThemeData buildPlatformTheme() {
  final colorScheme = const ColorScheme.light(
    primary: AppColors.brandPrimary,
    onPrimary: AppColors.textInverse,
    primaryContainer: AppColors.brandTint,
    onPrimaryContainer: AppColors.brandPrimary,
    secondary: AppColors.inkNavy,
    onSecondary: AppColors.textInverse,
    surface: AppColors.bgSurface,
    onSurface: AppColors.textPrimary,
    error: AppColors.dangerText,
    onError: AppColors.textInverse,
    outline: AppColors.borderStrong,
    outlineVariant: AppColors.borderSubtle,
  );

  return ThemeData(
    useMaterial3: true,
    colorScheme: colorScheme,
    scaffoldBackgroundColor: AppColors.bgCanvas,
    fontFamilyFallback: const ['Noto Sans Devanagari', 'system-ui'],
    appBarTheme: const AppBarTheme(
      backgroundColor: AppColors.bgSurface,
      foregroundColor: AppColors.textPrimary,
      elevation: 0,
      scrolledUnderElevation: 0,
      surfaceTintColor: Colors.transparent,
      titleTextStyle: TextStyle(
        color: AppColors.textPrimary,
        fontSize: 18,
        fontWeight: FontWeight.w600,
      ),
    ),
    cardTheme: CardThemeData(
      color: AppColors.bgSurface,
      elevation: 0,
      margin: EdgeInsets.zero,
      shape: RoundedRectangleBorder(
        borderRadius: BorderRadius.circular(AppRadius.lg),
        side: const BorderSide(color: AppColors.borderSubtle),
      ),
    ),
    dividerTheme: const DividerThemeData(
      color: AppColors.borderSubtle,
      thickness: 1,
      space: 1,
    ),
    textTheme: const TextTheme(
      headlineMedium: TextStyle(
        color: AppColors.textPrimary,
        fontSize: 32,
        height: 1.2,
        fontWeight: FontWeight.w600,
        fontFeatures: [FontFeature.tabularFigures()],
      ),
      titleLarge: TextStyle(
        color: AppColors.textPrimary,
        fontSize: 22,
        height: 1.3,
        fontWeight: FontWeight.w600,
      ),
      titleMedium: TextStyle(
        color: AppColors.textPrimary,
        fontSize: 16,
        height: 1.35,
        fontWeight: FontWeight.w600,
      ),
      bodyMedium: TextStyle(
        color: AppColors.textPrimary,
        fontSize: 14,
        height: 1.5,
        fontWeight: FontWeight.w400,
      ),
      bodySmall: TextStyle(
        color: AppColors.textSecondary,
        fontSize: 12,
        height: 1.4,
        fontWeight: FontWeight.w400,
      ),
      labelMedium: TextStyle(
        color: AppColors.textPrimary,
        fontSize: 12,
        height: 1.35,
        fontWeight: FontWeight.w500,
      ),
    ),
    focusColor: AppColors.brandPrimary.withValues(alpha: 0.16),
    inputDecorationTheme: InputDecorationTheme(
      filled: true,
      fillColor: AppColors.bgSurface,
      border: OutlineInputBorder(
        borderRadius: BorderRadius.circular(AppRadius.md),
        borderSide: const BorderSide(color: AppColors.borderStrong),
      ),
      enabledBorder: OutlineInputBorder(
        borderRadius: BorderRadius.circular(AppRadius.md),
        borderSide: const BorderSide(color: AppColors.borderStrong),
      ),
      focusedBorder: OutlineInputBorder(
        borderRadius: BorderRadius.circular(AppRadius.md),
        borderSide: const BorderSide(color: AppColors.brandPrimary, width: 2),
      ),
    ),
  );
}

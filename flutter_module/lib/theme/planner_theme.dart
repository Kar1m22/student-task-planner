import 'package:material_ui/material_ui.dart';

/// Shared color tokens mirrored from the Android app's `core/theme/Color.kt`.
class PlannerColors {
  PlannerColors._();

  // Light palette
  static const Color lightPrimary = Color(0xFF2457C5);
  static const Color lightOnPrimary = Color(0xFFFFFFFF);
  static const Color lightPrimaryContainer = Color(0xFFEAF0FF);
  static const Color lightOnPrimaryContainer = Color(0xFF173C86);
  static const Color lightBackground = Color(0xFFF7F9FC);
  static const Color lightSurface = Color(0xFFFFFFFF);
  static const Color lightSurfaceVariant = Color(0xFFEDF1F7);
  static const Color lightText = Color(0xFF182230);
  static const Color lightSecondaryText = Color(0xFF526174);
  static const Color lightOutline = Color(0xFF738194);
  static const Color lightDivider = Color(0xFFDCE3EB);
  static const Color lightError = Color(0xFFB3261E);
  static const Color lightErrorContainer = Color(0xFFFCE8E6);
  static const Color lightOnErrorContainer = Color(0xFF410E0B);
  static const Color lightSuccess = Color(0xFF246B45);
  static const Color lightSuccessContainer = Color(0xFFE5F3EA);
  static const Color lightOnSuccessContainer = Color(0xFF103B25);

  // Dark palette
  static const Color darkPrimary = Color(0xFFADC6FF);
  static const Color darkOnPrimary = Color(0xFF102D66);
  static const Color darkPrimaryContainer = Color(0xFF263D62);
  static const Color darkOnPrimaryContainer = Color(0xFFDCE7FF);
  static const Color darkBackground = Color(0xFF111820);
  static const Color darkSurface = Color(0xFF1B2530);
  static const Color darkSurfaceVariant = Color(0xFF263340);
  static const Color darkText = Color(0xFFE7EEF5);
  static const Color darkSecondaryText = Color(0xFFB6C3D1);
  static const Color darkOutline = Color(0xFF8A99AA);
  static const Color darkDivider = Color(0xFF394957);
  static const Color darkError = Color(0xFFFFB4AB);
  static const Color darkErrorContainer = Color(0xFF601410);
  static const Color darkOnErrorContainer = Color(0xFFFFDAD6);
  static const Color darkSuccess = Color(0xFF8DD7A9);
  static const Color darkSuccessContainer = Color(0xFF153D29);
  static const Color darkOnSuccessContainer = Color(0xFFB8F0CC);
}

/// Builds the Material 3 themes that match the host Android app.
class PlannerTheme {
  PlannerTheme._();

  static ThemeData light() {
    const colorScheme = ColorScheme(
      brightness: Brightness.light,
      primary: PlannerColors.lightPrimary,
      onPrimary: PlannerColors.lightOnPrimary,
      primaryContainer: PlannerColors.lightPrimaryContainer,
      onPrimaryContainer: PlannerColors.lightOnPrimaryContainer,
      secondary: PlannerColors.lightPrimary,
      onSecondary: PlannerColors.lightOnPrimary,
      secondaryContainer: PlannerColors.lightPrimaryContainer,
      onSecondaryContainer: PlannerColors.lightOnPrimaryContainer,
      tertiary: PlannerColors.lightSuccess,
      onTertiary: Colors.white,
      tertiaryContainer: PlannerColors.lightSuccessContainer,
      onTertiaryContainer: PlannerColors.lightOnSuccessContainer,
      error: PlannerColors.lightError,
      onError: Colors.white,
      errorContainer: PlannerColors.lightErrorContainer,
      onErrorContainer: PlannerColors.lightOnErrorContainer,
      surface: PlannerColors.lightSurface,
      onSurface: PlannerColors.lightText,
      surfaceContainerHighest: PlannerColors.lightSurfaceVariant,
      onSurfaceVariant: PlannerColors.lightSecondaryText,
      outline: PlannerColors.lightOutline,
      outlineVariant: PlannerColors.lightDivider,
      inverseSurface: PlannerColors.darkSurface,
      onInverseSurface: PlannerColors.darkText,
      inversePrimary: PlannerColors.darkPrimary,
    );

    return _buildTheme(
      colorScheme: colorScheme,
      scaffoldBackground: PlannerColors.lightBackground,
    );
  }

  static ThemeData dark() {
    const colorScheme = ColorScheme(
      brightness: Brightness.dark,
      primary: PlannerColors.darkPrimary,
      onPrimary: PlannerColors.darkOnPrimary,
      primaryContainer: PlannerColors.darkPrimaryContainer,
      onPrimaryContainer: PlannerColors.darkOnPrimaryContainer,
      secondary: PlannerColors.darkPrimary,
      onSecondary: PlannerColors.darkOnPrimary,
      secondaryContainer: PlannerColors.darkPrimaryContainer,
      onSecondaryContainer: PlannerColors.darkOnPrimaryContainer,
      tertiary: PlannerColors.darkSuccess,
      onTertiary: PlannerColors.darkOnSuccessContainer,
      tertiaryContainer: PlannerColors.darkSuccessContainer,
      onTertiaryContainer: PlannerColors.darkOnSuccessContainer,
      error: PlannerColors.darkError,
      onError: PlannerColors.darkOnErrorContainer,
      errorContainer: PlannerColors.darkErrorContainer,
      onErrorContainer: PlannerColors.darkOnErrorContainer,
      surface: PlannerColors.darkSurface,
      onSurface: PlannerColors.darkText,
      surfaceContainerHighest: PlannerColors.darkSurfaceVariant,
      onSurfaceVariant: PlannerColors.darkSecondaryText,
      outline: PlannerColors.darkOutline,
      outlineVariant: PlannerColors.darkDivider,
      inverseSurface: PlannerColors.lightSurface,
      onInverseSurface: PlannerColors.lightText,
      inversePrimary: PlannerColors.lightPrimary,
    );

    return _buildTheme(
      colorScheme: colorScheme,
      scaffoldBackground: PlannerColors.darkBackground,
    );
  }

  static ThemeData _buildTheme({
    required ColorScheme colorScheme,
    required Color scaffoldBackground,
  }) {
    final borderRadius = BorderRadius.circular(14);

    return ThemeData(
      useMaterial3: true,
      colorScheme: colorScheme,
      scaffoldBackgroundColor: scaffoldBackground,
      appBarTheme: AppBarTheme(
        backgroundColor: scaffoldBackground,
        foregroundColor: colorScheme.onSurface,
        elevation: 0,
        scrolledUnderElevation: 0,
        centerTitle: false,
      ),
      cardTheme: CardThemeData(
        color: colorScheme.surface,
        elevation: 0,
        margin: EdgeInsets.zero,
        shape: RoundedRectangleBorder(
          borderRadius: BorderRadius.circular(18),
          side: BorderSide(color: colorScheme.outlineVariant),
        ),
      ),
      inputDecorationTheme: InputDecorationTheme(
        filled: true,
        fillColor: colorScheme.surface,
        contentPadding: const EdgeInsets.symmetric(
          horizontal: 14,
          vertical: 14,
        ),
        border: OutlineInputBorder(
          borderRadius: borderRadius,
          borderSide: BorderSide(color: colorScheme.outlineVariant),
        ),
        enabledBorder: OutlineInputBorder(
          borderRadius: borderRadius,
          borderSide: BorderSide(color: colorScheme.outlineVariant),
        ),
        focusedBorder: OutlineInputBorder(
          borderRadius: borderRadius,
          borderSide: BorderSide(color: colorScheme.primary, width: 1.5),
        ),
        errorBorder: OutlineInputBorder(
          borderRadius: borderRadius,
          borderSide: BorderSide(color: colorScheme.error),
        ),
        focusedErrorBorder: OutlineInputBorder(
          borderRadius: borderRadius,
          borderSide: BorderSide(color: colorScheme.error, width: 1.5),
        ),
      ),
      filledButtonTheme: FilledButtonThemeData(
        style: FilledButton.styleFrom(
          minimumSize: const Size.fromHeight(48),
          shape: RoundedRectangleBorder(
            borderRadius: BorderRadius.circular(18),
          ),
          textStyle: const TextStyle(
            fontSize: 15,
            fontWeight: FontWeight.w600,
          ),
        ),
      ),
      textButtonTheme: TextButtonThemeData(
        style: TextButton.styleFrom(
          shape: RoundedRectangleBorder(
            borderRadius: BorderRadius.circular(12),
          ),
        ),
      ),
      snackBarTheme: SnackBarThemeData(
        behavior: SnackBarBehavior.floating,
        shape: RoundedRectangleBorder(
          borderRadius: BorderRadius.circular(12),
        ),
      ),
    );
  }
}

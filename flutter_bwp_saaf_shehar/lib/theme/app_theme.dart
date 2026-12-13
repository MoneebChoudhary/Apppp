import 'package:flutter/material.dart';

class BwpColors {
  static const Color emeraldPrimary = Color(0xFF046A38);
  static const Color emeraldContainer = Color(0xFFCBEFD8);
  static const Color emeraldOnContainer = Color(0xFF00210E);

  static const Color slateSecondary = Color(0xFF1E3A5F);
  static const Color slateContainer = Color(0xFFD6E3F5);
  static const Color slateOnContainer = Color(0xFF0B1F38);

  static const Color amberAlert = Color(0xFFB45309);
  static const Color amberContainer = Color(0xFFFEF3C7);
  static const Color amberOnContainer = Color(0xFF451A03);

  static const Color crimsonEmergency = Color(0xFFB91C1C);
  static const Color crimsonContainer = Color(0xFFFEE2E2);
  static const Color crimsonOnContainer = Color(0xFF450A0A);

  static const Color civicBackground = Color(0xFFF6F9F7);
  static const Color civicSurface = Color(0xFFFFFFFF);
  static const Color civicSurfaceVariant = Color(0xFFE8EFEA);
  static const Color civicOutline = Color(0xFFC8D5CD);
  static const Color civicTextPrimary = Color(0xFF111C16);
  static const Color civicTextSecondary = Color(0xFF4B5E53);
}

class BwpTheme {
  static ThemeData light() {
    const scheme = ColorScheme(
      brightness: Brightness.light,
      primary: BwpColors.emeraldPrimary,
      onPrimary: Colors.white,
      primaryContainer: BwpColors.emeraldContainer,
      onPrimaryContainer: BwpColors.emeraldOnContainer,
      secondary: BwpColors.slateSecondary,
      onSecondary: Colors.white,
      secondaryContainer: BwpColors.slateContainer,
      onSecondaryContainer: BwpColors.slateOnContainer,
      tertiary: BwpColors.amberAlert,
      onTertiary: Colors.white,
      tertiaryContainer: BwpColors.amberContainer,
      onTertiaryContainer: BwpColors.amberOnContainer,
      error: BwpColors.crimsonEmergency,
      onError: Colors.white,
      errorContainer: BwpColors.crimsonContainer,
      onErrorContainer: BwpColors.crimsonOnContainer,
      surface: BwpColors.civicSurface,
      onSurface: BwpColors.civicTextPrimary,
      surfaceContainerHighest: BwpColors.civicSurfaceVariant,
      onSurfaceVariant: BwpColors.civicTextSecondary,
      outline: BwpColors.civicOutline,
    );

    return ThemeData(
      useMaterial3: true,
      colorScheme: scheme,
      scaffoldBackgroundColor: BwpColors.civicBackground,
      appBarTheme: const AppBarTheme(
        backgroundColor: BwpColors.civicSurface,
        foregroundColor: BwpColors.civicTextPrimary,
        elevation: 0,
        surfaceTintColor: Colors.transparent,
      ),
      cardTheme: CardThemeData(
        color: BwpColors.civicSurface,
        elevation: 0,
        shape: RoundedRectangleBorder(
          borderRadius: BorderRadius.circular(18),
          side: BorderSide(color: BwpColors.civicOutline.withValues(alpha: 0.45)),
        ),
      ),
      inputDecorationTheme: InputDecorationTheme(
        filled: true,
        fillColor: BwpColors.civicSurface,
        border: OutlineInputBorder(borderRadius: BorderRadius.circular(12)),
        contentPadding: const EdgeInsets.symmetric(horizontal: 14, vertical: 14),
      ),
    );
  }
}

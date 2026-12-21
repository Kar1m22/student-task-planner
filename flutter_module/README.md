# Flutter GPA Calculator Module

Flutter Add-to-App module providing the **GPA Calculator** screen for **Student Task Planner** (Phase II).

## Features
- Add courses with name, credit hours (`1`–`6`), and letter grade (`A+` to `F`).
- Edit any course's credit hours or grade inline with **real-time GPA recalculation**.
- Remove individual courses (with **Undo** snackbar) or clear all courses with confirmation.
- Live summary card displaying cumulative GPA (out of `4.00`), standing label, progress bar, total courses, total credit hours, and quality points.
- Material 3 Light and Dark themes matching the host Android app's palette (`core/theme/Color.kt`).

## Project Structure
```text
flutter_module/
├── lib/
│   ├── main.dart                         # App entry point (GpaCalculatorApp)
│   ├── gpa_calculator.dart               # Pure GPA calculation logic & standing helper
│   ├── models/
│   │   └── course_entry.dart             # Grade scale, credit hour options, CourseEntry model
│   ├── screens/
│   │   └── gpa_calculator_screen.dart    # Material 3 GPA Calculator UI
│   └── theme/
│       └── planner_theme.dart            # Light & dark themes mirrored from Android app
├── test/
│   ├── gpa_calculator_test.dart          # Unit tests for calculateGpa & gradePointsFor
│   └── widget_test.dart                  # Widget tests for UI flows & real-time updates
└── pubspec.yaml                          # Flutter module config (Add-to-App metadata)
```

## GPA Formula & Scale
```text
GPA = sum(gradePoints * creditHours) / sum(creditHours)
```

| Grade | Points |
| --- | --- |
| A+ / A | 4.0 |
| A- | 3.7 |
| B+ | 3.3 |
| B | 3.0 |
| B- | 2.7 |
| C+ | 2.3 |
| C | 2.0 |
| C- | 1.7 |
| D+ | 1.3 |
| D | 1.0 |
| F | 0.0 |

## How to Run & Verify
Generated with **Flutter 3.50.3** (`Dart 3.14.3`). From inside `flutter_module/`:

```bash
flutter pub get
flutter analyze
flutter test
flutter run
```

## Android Add-to-App Integration Notes
- Module metadata in `pubspec.yaml`:
  - `androidX: true`
  - `androidPackage: com.example.studenttaskplanner.flutter_module`
- The AppBar back button calls `Navigator.pop()` when possible, and falls back to `SystemNavigator.pop()` so it returns cleanly to the host Android screen when launched via `FlutterActivity`.
- Host app integration (`settings.gradle.kts`, `app/build.gradle.kts`, `AndroidManifest.xml`, and Navigation trigger) is handled separately during Phase II integration.

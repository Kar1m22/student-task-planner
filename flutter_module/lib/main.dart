import 'package:material_ui/material_ui.dart';

import 'screens/gpa_calculator_screen.dart';
import 'theme/planner_theme.dart';

void main() => runApp(const GpaCalculatorApp());

/// Entry widget for the Student Task Planner GPA Calculator Flutter module.
class GpaCalculatorApp extends StatelessWidget {
  const GpaCalculatorApp({super.key});

  @override
  Widget build(BuildContext context) {
    return MaterialApp(
      title: 'GPA Calculator',
      debugShowCheckedModeBanner: false,
      theme: PlannerTheme.light(),
      darkTheme: PlannerTheme.dark(),
      themeMode: ThemeMode.system,
      home: const GpaCalculatorScreen(),
    );
  }
}

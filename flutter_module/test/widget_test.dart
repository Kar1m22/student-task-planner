import 'package:flutter_module/main.dart';
import 'package:flutter_test/flutter_test.dart';
import 'package:material_ui/material_ui.dart';

void main() {
  testWidgets('starts empty with 0.00 GPA and validates blank course names', (
    WidgetTester tester,
  ) async {
    await tester.pumpWidget(const GpaCalculatorApp());

    expect(find.text('GPA Calculator'), findsOneWidget);
    expect(find.text('0.00'), findsOneWidget);
    expect(find.text('No courses yet'), findsWidgets);

    await tester.tap(find.byKey(const Key('add_course_button')));
    await tester.pump();

    expect(find.text('Enter a course name'), findsOneWidget);
    expect(find.text('0.00'), findsOneWidget);
  });

  testWidgets('adds courses, recalculates GPA instantly, removes and undoes', (
    WidgetTester tester,
  ) async {
    await tester.pumpWidget(const GpaCalculatorApp());

    // Add first course: Mobile Dev, 3 hrs, A (4.0) -> GPA = 4.00
    await tester.enterText(
      find.byKey(const Key('course_name_field')),
      'Mobile Dev',
    );
    await tester.tap(find.byKey(const Key('add_course_button')));
    await tester.pump();

    expect(find.text('Mobile Dev'), findsOneWidget);
    expect(find.text('4.00'), findsOneWidget);
    expect(find.text('Excellent'), findsOneWidget);

    // Add second course: Operating Systems, 3 hrs, B (3.0) -> GPA = 3.50
    await tester.enterText(
      find.byKey(const Key('course_name_field')),
      'Operating Systems',
    );
    await tester.tap(find.byKey(const Key('add_grade_dropdown')));
    await tester.pumpAndSettle();
    await tester.tap(find.text('B (3.0)').last);
    await tester.pumpAndSettle();

    await tester.tap(find.byKey(const Key('add_course_button')));
    await tester.pump();

    expect(find.text('Operating Systems'), findsOneWidget);
    expect(find.text('3.50'), findsOneWidget);
    expect(find.text('Very Good'), findsOneWidget);

    // Scroll to the first added course (course_1: Mobile Dev) and remove it -> GPA = 3.00
    final deleteButton = find.byKey(const Key('delete_course_course_1'));
    await tester.scrollUntilVisible(
      deleteButton,
      200,
      scrollable: find.byType(Scrollable).first,
    );
    await tester.ensureVisible(deleteButton);
    await tester.pumpAndSettle();
    await tester.tap(deleteButton);
    await tester.pumpAndSettle();

    expect(find.text('Mobile Dev'), findsNothing);
    await tester.scrollUntilVisible(
      find.byKey(const Key('gpa_value')),
      -200,
      scrollable: find.byType(Scrollable).first,
    );
    expect(find.text('3.00'), findsOneWidget);

    // Undo deletion -> GPA returns to 3.50
    await tester.tap(find.text('Undo'));
    await tester.pumpAndSettle();

    expect(find.text('3.50'), findsOneWidget);
    await tester.scrollUntilVisible(
      find.text('Mobile Dev'),
      200,
      scrollable: find.byType(Scrollable).first,
    );
    expect(find.text('Mobile Dev'), findsOneWidget);
  });

  testWidgets('updates GPA immediately when inline grade changes', (
    WidgetTester tester,
  ) async {
    await tester.pumpWidget(const GpaCalculatorApp());

    await tester.enterText(
      find.byKey(const Key('course_name_field')),
      'Databases',
    );
    await tester.tap(find.byKey(const Key('add_course_button')));
    await tester.pump();

    expect(find.text('4.00'), findsOneWidget);

    final inlineGradeDropdown = find.byKey(const Key('grade_course_1'));
    await tester.scrollUntilVisible(
      inlineGradeDropdown,
      200,
      scrollable: find.byType(Scrollable).first,
    );
    await tester.ensureVisible(inlineGradeDropdown);
    await tester.pumpAndSettle();
    await tester.tap(inlineGradeDropdown);
    await tester.pumpAndSettle();
    await tester.tap(find.text('C (2.0)').last);
    await tester.pumpAndSettle();

    // Scroll back up to verify the updated summary card.
    await tester.scrollUntilVisible(
      find.byKey(const Key('gpa_value')),
      -200,
      scrollable: find.byType(Scrollable).first,
    );
    expect(find.text('2.00'), findsOneWidget);
    expect(find.text('Satisfactory'), findsOneWidget);
  });
}

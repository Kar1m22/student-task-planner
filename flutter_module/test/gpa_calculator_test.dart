import 'package:flutter_module/gpa_calculator.dart';
import 'package:flutter_module/models/course_entry.dart';
import 'package:flutter_test/flutter_test.dart';

void main() {
  group('gradePointsFor', () {
    test('returns expected points for standard 4.0 grades', () {
      expect(gradePointsFor('A+'), 4.0);
      expect(gradePointsFor('A'), 4.0);
      expect(gradePointsFor('A-'), 3.7);
      expect(gradePointsFor('B+'), 3.3);
      expect(gradePointsFor('B'), 3.0);
      expect(gradePointsFor('B-'), 2.7);
      expect(gradePointsFor('C+'), 2.3);
      expect(gradePointsFor('C'), 2.0);
      expect(gradePointsFor('C-'), 1.7);
      expect(gradePointsFor('D+'), 1.3);
      expect(gradePointsFor('D'), 1.0);
      expect(gradePointsFor('F'), 0.0);
    });

    test('throws ArgumentError for unsupported grades', () {
      expect(() => gradePointsFor('Z'), throwsArgumentError);
    });
  });

  group('calculateGpa', () {
    test('returns zero GPA and empty standing for no courses', () {
      final result = calculateGpa(const []);

      expect(result.gpa, 0.0);
      expect(result.totalCredits, 0);
      expect(result.totalQualityPoints, 0.0);
      expect(result.courseCount, 0);
      expect(result.standing, GpaStanding.empty);
    });

    test('calculates single course accurately', () {
      final result = calculateGpa(const [
        CourseEntry(
          id: '1',
          name: 'Algorithms',
          creditHours: 3,
          grade: 'A-',
        ),
      ]);

      expect(result.gpa, closeTo(3.7, 0.0001));
      expect(result.totalCredits, 3);
      expect(result.totalQualityPoints, closeTo(11.1, 0.0001));
      expect(result.courseCount, 1);
      expect(result.standing, GpaStanding.excellent);
    });

    test('calculates weighted average across multiple courses', () {
      final result = calculateGpa(const [
        CourseEntry(id: '1', name: 'Mobile Dev', creditHours: 3, grade: 'A'),
        CourseEntry(id: '2', name: 'OS', creditHours: 4, grade: 'B+'),
        CourseEntry(id: '3', name: 'Networks', creditHours: 2, grade: 'C'),
      ]);

      // (3 * 4.0) + (4 * 3.3) + (2 * 2.0) = 12.0 + 13.2 + 4.0 = 29.2
      // 29.2 / 9 = 3.2444...
      expect(result.totalCredits, 9);
      expect(result.totalQualityPoints, closeTo(29.2, 0.0001));
      expect(result.gpa, closeTo(29.2 / 9, 0.0001));
      expect(result.courseCount, 3);
      expect(result.standing, GpaStanding.veryGood);
    });

    test('handles all F grades as 0.0 with needsImprovement standing', () {
      final result = calculateGpa(const [
        CourseEntry(id: '1', name: 'Course 1', creditHours: 3, grade: 'F'),
      ]);

      expect(result.gpa, 0.0);
      expect(result.totalCredits, 3);
      expect(result.totalQualityPoints, 0.0);
      expect(result.standing, GpaStanding.needsImprovement);
    });

    test('ignores non-positive credit hours safely', () {
      final result = calculateGpa(const [
        CourseEntry(id: '1', name: 'Invalid', creditHours: 0, grade: 'A'),
      ]);

      expect(result.gpa, 0.0);
      expect(result.totalCredits, 0);
      expect(result.standing, GpaStanding.empty);
    });
  });
}

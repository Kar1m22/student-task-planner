/// Represents a letter grade option and its weight on a 4.0 GPA scale.
class GradeOption {
  const GradeOption({
    required this.label,
    required this.points,
  });

  final String label;
  final double points;
}

/// Standard 4.0 GPA grading scale.
const List<GradeOption> gradeScale = [
  GradeOption(label: 'A+', points: 4.0),
  GradeOption(label: 'A', points: 4.0),
  GradeOption(label: 'A-', points: 3.7),
  GradeOption(label: 'B+', points: 3.3),
  GradeOption(label: 'B', points: 3.0),
  GradeOption(label: 'B-', points: 2.7),
  GradeOption(label: 'C+', points: 2.3),
  GradeOption(label: 'C', points: 2.0),
  GradeOption(label: 'C-', points: 1.7),
  GradeOption(label: 'D+', points: 1.3),
  GradeOption(label: 'D', points: 1.0),
  GradeOption(label: 'F', points: 0.0),
];

/// Credit hour options available when adding or updating a course.
const List<int> availableCreditHours = [1, 2, 3, 4, 5, 6];

/// Returns the grade points for a given letter grade, or throws if unknown.
double gradePointsFor(String grade) {
  for (final option in gradeScale) {
    if (option.label == grade) {
      return option.points;
    }
  }
  throw ArgumentError.value(grade, 'grade', 'Unsupported grade label');
}

/// Immutable representation of a single course row in the GPA calculator.
class CourseEntry {
  const CourseEntry({
    required this.id,
    required this.name,
    required this.creditHours,
    required this.grade,
  });

  final String id;
  final String name;
  final int creditHours;
  final String grade;

  double get gradePoints => gradePointsFor(grade);

  double get qualityPoints => gradePoints * creditHours;

  CourseEntry copyWith({
    String? id,
    String? name,
    int? creditHours,
    String? grade,
  }) {
    return CourseEntry(
      id: id ?? this.id,
      name: name ?? this.name,
      creditHours: creditHours ?? this.creditHours,
      grade: grade ?? this.grade,
    );
  }
}

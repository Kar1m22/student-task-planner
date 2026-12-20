import 'models/course_entry.dart';

/// Academic standing categories derived from a 4.0 GPA score.
enum GpaStanding {
  empty('No courses yet'),
  excellent('Excellent'),
  veryGood('Very Good'),
  good('Good'),
  satisfactory('Satisfactory'),
  needsImprovement('Needs Improvement');

  const GpaStanding(this.label);

  final String label;
}

/// Result returned by [calculateGpa].
class GpaResult {
  const GpaResult({
    required this.gpa,
    required this.totalCredits,
    required this.totalQualityPoints,
    required this.courseCount,
  });

  final double gpa;
  final int totalCredits;
  final double totalQualityPoints;
  final int courseCount;

  GpaStanding get standing {
    if (courseCount == 0 || totalCredits == 0) {
      return GpaStanding.empty;
    }
    if (gpa >= 3.7) {
      return GpaStanding.excellent;
    }
    if (gpa >= 3.0) {
      return GpaStanding.veryGood;
    }
    if (gpa >= 2.5) {
      return GpaStanding.good;
    }
    if (gpa >= 2.0) {
      return GpaStanding.satisfactory;
    }
    return GpaStanding.needsImprovement;
  }
}

/// Calculates the weighted GPA across [courses] using a 4.0 scale.
///
/// Formula:
/// `GPA = sum(gradePoints * creditHours) / sum(creditHours)`
///
/// Returns `gpa: 0.0` when there are no courses or zero total credit hours.
GpaResult calculateGpa(List<CourseEntry> courses) {
  if (courses.isEmpty) {
    return const GpaResult(
      gpa: 0.0,
      totalCredits: 0,
      totalQualityPoints: 0.0,
      courseCount: 0,
    );
  }

  var totalCredits = 0;
  var totalQualityPoints = 0.0;

  for (final course in courses) {
    if (course.creditHours <= 0) {
      continue;
    }
    totalCredits += course.creditHours;
    totalQualityPoints += course.qualityPoints;
  }

  if (totalCredits == 0) {
    return const GpaResult(
      gpa: 0.0,
      totalCredits: 0,
      totalQualityPoints: 0.0,
      courseCount: 0,
    );
  }

  return GpaResult(
    gpa: totalQualityPoints / totalCredits,
    totalCredits: totalCredits,
    totalQualityPoints: totalQualityPoints,
    courseCount: courses.length,
  );
}

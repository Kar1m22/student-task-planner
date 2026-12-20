import 'package:flutter/services.dart';
import 'package:material_ui/material_ui.dart';

import '../gpa_calculator.dart';
import '../models/course_entry.dart';

class GpaCalculatorScreen extends StatefulWidget {
  const GpaCalculatorScreen({super.key});

  @override
  State<GpaCalculatorScreen> createState() => _GpaCalculatorScreenState();
}

class _GpaCalculatorScreenState extends State<GpaCalculatorScreen> {
  final TextEditingController _courseNameController = TextEditingController();
  final FocusNode _courseNameFocusNode = FocusNode();

  final List<CourseEntry> _courses = [];
  int _selectedCreditHours = 3;
  String _selectedGrade = 'A';
  int _nextCourseId = 1;
  bool _showNameError = false;

  @override
  void dispose() {
    _courseNameController.dispose();
    _courseNameFocusNode.dispose();
    super.dispose();
  }

  void _addCourse() {
    final trimmedName = _courseNameController.text.trim();
    if (trimmedName.isEmpty) {
      setState(() {
        _showNameError = true;
      });
      return;
    }

    final newCourse = CourseEntry(
      id: 'course_${_nextCourseId++}',
      name: trimmedName,
      creditHours: _selectedCreditHours,
      grade: _selectedGrade,
    );

    setState(() {
      _courses.insert(0, newCourse);
      _courseNameController.clear();
      _showNameError = false;
    });

    _courseNameFocusNode.unfocus();
  }

  void _updateCourseHours(String courseId, int newHours) {
    final index = _courses.indexWhere((course) => course.id == courseId);
    if (index == -1) return;

    setState(() {
      _courses[index] = _courses[index].copyWith(creditHours: newHours);
    });
  }

  void _updateCourseGrade(String courseId, String newGrade) {
    final index = _courses.indexWhere((course) => course.id == courseId);
    if (index == -1) return;

    setState(() {
      _courses[index] = _courses[index].copyWith(grade: newGrade);
    });
  }

  void _removeCourse(CourseEntry course) {
    final removedIndex = _courses.indexWhere((item) => item.id == course.id);
    if (removedIndex == -1) return;

    setState(() {
      _courses.removeAt(removedIndex);
    });

    ScaffoldMessenger.of(context)
      ..hideCurrentSnackBar()
      ..showSnackBar(
        SnackBar(
          content: Text('Removed "${course.name}"'),
          action: SnackBarAction(
            label: 'Undo',
            onPressed: () {
              if (!mounted) return;
              setState(() {
                final restoreIndex = removedIndex.clamp(0, _courses.length);
                _courses.insert(restoreIndex, course);
              });
            },
          ),
        ),
      );
  }

  Future<void> _confirmClearAll() async {
    final shouldClear = await showDialog<bool>(
      context: context,
      builder: (dialogContext) {
        final colorScheme = Theme.of(dialogContext).colorScheme;
        return AlertDialog(
          title: const Text('Clear all courses?'),
          content: const Text(
            'This removes every course from the GPA calculator.',
          ),
          actions: [
            TextButton(
              onPressed: () => Navigator.of(dialogContext).pop(false),
              child: const Text('Cancel'),
            ),
            FilledButton(
              style: FilledButton.styleFrom(
                minimumSize: const Size(0, 40),
                backgroundColor: colorScheme.error,
                foregroundColor: colorScheme.onError,
              ),
              onPressed: () => Navigator.of(dialogContext).pop(true),
              child: const Text('Clear all'),
            ),
          ],
        );
      },
    );

    if (shouldClear == true && mounted) {
      setState(() {
        _courses.clear();
      });
    }
  }

  void _handleBack() {
    if (Navigator.of(context).canPop()) {
      Navigator.of(context).pop();
    } else {
      SystemNavigator.pop();
    }
  }

  @override
  Widget build(BuildContext context) {
    final result = calculateGpa(_courses);
    final theme = Theme.of(context);
    final colorScheme = theme.colorScheme;

    return Scaffold(
      appBar: AppBar(
        leading: IconButton(
          onPressed: _handleBack,
          tooltip: 'Back',
          icon: const Icon(Icons.arrow_back),
        ),
        title: Column(
          crossAxisAlignment: CrossAxisAlignment.start,
          children: [
            Text(
              'GPA Calculator',
              style: theme.textTheme.titleLarge?.copyWith(
                fontWeight: FontWeight.w600,
              ),
            ),
            Text(
              '4.0 scale · Updates instantly',
              style: theme.textTheme.bodySmall?.copyWith(
                color: colorScheme.onSurfaceVariant,
              ),
            ),
          ],
        ),
        actions: [
          if (_courses.isNotEmpty)
            IconButton(
              onPressed: _confirmClearAll,
              tooltip: 'Clear all courses',
              icon: Icon(
                Icons.delete_sweep_outlined,
                color: colorScheme.error,
              ),
            ),
        ],
      ),
      body: SafeArea(
        child: ListView(
          padding: const EdgeInsets.fromLTRB(20, 12, 20, 28),
          children: [
            _GpaSummaryCard(result: result),
            const SizedBox(height: 16),
            _AddCourseCard(
              controller: _courseNameController,
              focusNode: _courseNameFocusNode,
              selectedCreditHours: _selectedCreditHours,
              selectedGrade: _selectedGrade,
              showNameError: _showNameError,
              onNameChanged: (value) {
                if (_showNameError && value.trim().isNotEmpty) {
                  setState(() {
                    _showNameError = false;
                  });
                }
              },
              onCreditHoursChanged: (value) {
                setState(() {
                  _selectedCreditHours = value;
                });
              },
              onGradeChanged: (value) {
                setState(() {
                  _selectedGrade = value;
                });
              },
              onAddCourse: _addCourse,
            ),
            const SizedBox(height: 24),
            Row(
              mainAxisAlignment: MainAxisAlignment.spaceBetween,
              children: [
                Text(
                  'Courses',
                  style: theme.textTheme.titleMedium?.copyWith(
                    fontWeight: FontWeight.w600,
                  ),
                ),
                Text(
                  '${_courses.length} ${_courses.length == 1 ? 'course' : 'courses'}',
                  style: theme.textTheme.bodySmall?.copyWith(
                    color: colorScheme.onSurfaceVariant,
                  ),
                ),
              ],
            ),
            const SizedBox(height: 12),
            if (_courses.isEmpty)
              const _EmptyCoursesCard()
            else
              for (final course in _courses) ...[
                _CourseCard(
                  key: ValueKey(course.id),
                  course: course,
                  onCreditHoursChanged: (hours) =>
                      _updateCourseHours(course.id, hours),
                  onGradeChanged: (grade) =>
                      _updateCourseGrade(course.id, grade),
                  onRemove: () => _removeCourse(course),
                ),
                const SizedBox(height: 12),
              ],
          ],
        ),
      ),
    );
  }
}

class _GpaSummaryCard extends StatelessWidget {
  const _GpaSummaryCard({required this.result});

  final GpaResult result;

  @override
  Widget build(BuildContext context) {
    final theme = Theme.of(context);
    final colorScheme = theme.colorScheme;

    final (Color accentColor, Color badgeBg, Color badgeFg) =
        switch (result.standing) {
      GpaStanding.empty => (
          colorScheme.outline,
          colorScheme.surfaceContainerHighest,
          colorScheme.onSurfaceVariant,
        ),
      GpaStanding.excellent || GpaStanding.veryGood => (
          colorScheme.tertiary,
          colorScheme.tertiaryContainer,
          colorScheme.onTertiaryContainer,
        ),
      GpaStanding.good || GpaStanding.satisfactory => (
          colorScheme.primary,
          colorScheme.primaryContainer,
          colorScheme.onPrimaryContainer,
        ),
      GpaStanding.needsImprovement => (
          colorScheme.error,
          colorScheme.errorContainer,
          colorScheme.onErrorContainer,
        ),
    };

    final progress = (result.gpa / 4.0).clamp(0.0, 1.0);

    return Card(
      child: Padding(
        padding: const EdgeInsets.all(20),
        child: Column(
          crossAxisAlignment: CrossAxisAlignment.start,
          children: [
            Row(
              crossAxisAlignment: CrossAxisAlignment.start,
              children: [
                Expanded(
                  child: Column(
                    crossAxisAlignment: CrossAxisAlignment.start,
                    children: [
                      Text(
                        'Cumulative GPA',
                        style: theme.textTheme.labelLarge?.copyWith(
                          color: colorScheme.onSurfaceVariant,
                        ),
                      ),
                      const SizedBox(height: 6),
                      Row(
                        crossAxisAlignment: CrossAxisAlignment.baseline,
                        textBaseline: TextBaseline.alphabetic,
                        children: [
                          Text(
                            result.gpa.toStringAsFixed(2),
                            key: const Key('gpa_value'),
                            style: theme.textTheme.displaySmall?.copyWith(
                              fontWeight: FontWeight.w700,
                              color: colorScheme.onSurface,
                            ),
                          ),
                          const SizedBox(width: 6),
                          Text(
                            '/ 4.00',
                            style: theme.textTheme.titleMedium?.copyWith(
                              color: colorScheme.onSurfaceVariant,
                            ),
                          ),
                        ],
                      ),
                    ],
                  ),
                ),
                Container(
                  padding: const EdgeInsets.symmetric(
                    horizontal: 12,
                    vertical: 6,
                  ),
                  decoration: BoxDecoration(
                    color: badgeBg,
                    borderRadius: BorderRadius.circular(12),
                  ),
                  child: Text(
                    result.standing.label,
                    key: const Key('gpa_standing'),
                    style: theme.textTheme.labelMedium?.copyWith(
                      color: badgeFg,
                      fontWeight: FontWeight.w600,
                    ),
                  ),
                ),
              ],
            ),
            const SizedBox(height: 16),
            ClipRRect(
              borderRadius: BorderRadius.circular(8),
              child: LinearProgressIndicator(
                value: progress,
                minHeight: 8,
                backgroundColor: colorScheme.surfaceContainerHighest,
                valueColor: AlwaysStoppedAnimation<Color>(accentColor),
              ),
            ),
            const SizedBox(height: 16),
            Divider(height: 1, color: colorScheme.outlineVariant),
            const SizedBox(height: 14),
            Row(
              children: [
                Expanded(
                  child: _SummaryMetric(
                    label: 'Courses',
                    value: '${result.courseCount}',
                  ),
                ),
                Expanded(
                  child: _SummaryMetric(
                    label: 'Credit Hours',
                    value: '${result.totalCredits}',
                  ),
                ),
                Expanded(
                  child: _SummaryMetric(
                    label: 'Quality Points',
                    value: result.totalQualityPoints.toStringAsFixed(1),
                  ),
                ),
              ],
            ),
          ],
        ),
      ),
    );
  }
}

class _SummaryMetric extends StatelessWidget {
  const _SummaryMetric({
    required this.label,
    required this.value,
  });

  final String label;
  final String value;

  @override
  Widget build(BuildContext context) {
    final theme = Theme.of(context);
    final colorScheme = theme.colorScheme;

    return Column(
      crossAxisAlignment: CrossAxisAlignment.start,
      children: [
        Text(
          label,
          style: theme.textTheme.bodySmall?.copyWith(
            color: colorScheme.onSurfaceVariant,
          ),
        ),
        const SizedBox(height: 2),
        Text(
          value,
          style: theme.textTheme.titleMedium?.copyWith(
            fontWeight: FontWeight.w600,
          ),
        ),
      ],
    );
  }
}

class _AddCourseCard extends StatelessWidget {
  const _AddCourseCard({
    required this.controller,
    required this.focusNode,
    required this.selectedCreditHours,
    required this.selectedGrade,
    required this.showNameError,
    required this.onNameChanged,
    required this.onCreditHoursChanged,
    required this.onGradeChanged,
    required this.onAddCourse,
  });

  final TextEditingController controller;
  final FocusNode focusNode;
  final int selectedCreditHours;
  final String selectedGrade;
  final bool showNameError;
  final ValueChanged<String> onNameChanged;
  final ValueChanged<int> onCreditHoursChanged;
  final ValueChanged<String> onGradeChanged;
  final VoidCallback onAddCourse;

  @override
  Widget build(BuildContext context) {
    final theme = Theme.of(context);

    return Card(
      child: Padding(
        padding: const EdgeInsets.all(16),
        child: Column(
          crossAxisAlignment: CrossAxisAlignment.start,
          children: [
            Text(
              'Add course',
              style: theme.textTheme.titleMedium?.copyWith(
                fontWeight: FontWeight.w600,
              ),
            ),
            const SizedBox(height: 12),
            TextField(
              key: const Key('course_name_field'),
              controller: controller,
              focusNode: focusNode,
              textInputAction: TextInputAction.done,
              textCapitalization: TextCapitalization.words,
              onChanged: onNameChanged,
              onSubmitted: (_) => onAddCourse(),
              decoration: InputDecoration(
                labelText: 'Course name',
                hintText: 'e.g. Mobile Development',
                errorText: showNameError ? 'Enter a course name' : null,
              ),
            ),
            const SizedBox(height: 12),
            Row(
              children: [
                Expanded(
                  child: DropdownButtonFormField<int>(
                    key: const Key('add_credit_hours_dropdown'),
                    initialValue: selectedCreditHours,
                    isExpanded: true,
                    decoration: const InputDecoration(
                      labelText: 'Credits',
                    ),
                    items: [
                      for (final hours in availableCreditHours)
                        DropdownMenuItem<int>(
                          value: hours,
                          child: Text('$hours ${hours == 1 ? 'hr' : 'hrs'}'),
                        ),
                    ],
                    onChanged: (value) {
                      if (value != null) {
                        onCreditHoursChanged(value);
                      }
                    },
                  ),
                ),
                const SizedBox(width: 12),
                Expanded(
                  child: DropdownButtonFormField<String>(
                    key: const Key('add_grade_dropdown'),
                    initialValue: selectedGrade,
                    isExpanded: true,
                    decoration: const InputDecoration(
                      labelText: 'Grade',
                    ),
                    items: [
                      for (final option in gradeScale)
                        DropdownMenuItem<String>(
                          value: option.label,
                          child: Text(
                            '${option.label} (${option.points.toStringAsFixed(1)})',
                          ),
                        ),
                    ],
                    onChanged: (value) {
                      if (value != null) {
                        onGradeChanged(value);
                      }
                    },
                  ),
                ),
              ],
            ),
            const SizedBox(height: 14),
            FilledButton.icon(
              key: const Key('add_course_button'),
              onPressed: onAddCourse,
              icon: const Icon(Icons.add),
              label: const Text('Add course'),
            ),
          ],
        ),
      ),
    );
  }
}

class _CourseCard extends StatelessWidget {
  const _CourseCard({
    super.key,
    required this.course,
    required this.onCreditHoursChanged,
    required this.onGradeChanged,
    required this.onRemove,
  });

  final CourseEntry course;
  final ValueChanged<int> onCreditHoursChanged;
  final ValueChanged<String> onGradeChanged;
  final VoidCallback onRemove;

  @override
  Widget build(BuildContext context) {
    final theme = Theme.of(context);
    final colorScheme = theme.colorScheme;

    return Card(
      child: Padding(
        padding: const EdgeInsets.fromLTRB(16, 12, 8, 14),
        child: Column(
          crossAxisAlignment: CrossAxisAlignment.start,
          children: [
            Row(
              children: [
                Expanded(
                  child: Column(
                    crossAxisAlignment: CrossAxisAlignment.start,
                    children: [
                      Text(
                        course.name,
                        style: theme.textTheme.titleMedium?.copyWith(
                          fontWeight: FontWeight.w600,
                        ),
                      ),
                      const SizedBox(height: 2),
                      Text(
                        '${course.qualityPoints.toStringAsFixed(1)} quality points',
                        style: theme.textTheme.bodySmall?.copyWith(
                          color: colorScheme.onSurfaceVariant,
                        ),
                      ),
                    ],
                  ),
                ),
                IconButton(
                  key: Key('delete_course_${course.id}'),
                  onPressed: onRemove,
                  tooltip: 'Remove course',
                  icon: Icon(
                    Icons.delete_outline,
                    color: colorScheme.error,
                  ),
                ),
              ],
            ),
            const SizedBox(height: 12),
            Padding(
              padding: const EdgeInsets.only(right: 8),
              child: Row(
                children: [
                  Expanded(
                    child: DropdownButtonFormField<int>(
                      key: Key('credit_hours_${course.id}'),
                      initialValue: course.creditHours,
                      isExpanded: true,
                      decoration: const InputDecoration(
                        labelText: 'Credits',
                        contentPadding: EdgeInsets.symmetric(
                          horizontal: 12,
                          vertical: 10,
                        ),
                      ),
                      items: [
                        for (final hours in availableCreditHours)
                          DropdownMenuItem<int>(
                            value: hours,
                            child: Text('$hours ${hours == 1 ? 'hr' : 'hrs'}'),
                          ),
                      ],
                      onChanged: (value) {
                        if (value != null) {
                          onCreditHoursChanged(value);
                        }
                      },
                    ),
                  ),
                  const SizedBox(width: 12),
                  Expanded(
                    child: DropdownButtonFormField<String>(
                      key: Key('grade_${course.id}'),
                      initialValue: course.grade,
                      isExpanded: true,
                      decoration: const InputDecoration(
                        labelText: 'Grade',
                        contentPadding: EdgeInsets.symmetric(
                          horizontal: 12,
                          vertical: 10,
                        ),
                      ),
                      items: [
                        for (final option in gradeScale)
                          DropdownMenuItem<String>(
                            value: option.label,
                            child: Text(
                              '${option.label} (${option.points.toStringAsFixed(1)})',
                            ),
                          ),
                      ],
                      onChanged: (value) {
                        if (value != null) {
                          onGradeChanged(value);
                        }
                      },
                    ),
                  ),
                ],
              ),
            ),
          ],
        ),
      ),
    );
  }
}

class _EmptyCoursesCard extends StatelessWidget {
  const _EmptyCoursesCard();

  @override
  Widget build(BuildContext context) {
    final theme = Theme.of(context);
    final colorScheme = theme.colorScheme;

    return Card(
      child: Padding(
        padding: const EdgeInsets.symmetric(horizontal: 24, vertical: 32),
        child: Column(
          children: [
            Container(
              width: 52,
              height: 52,
              decoration: BoxDecoration(
                color: colorScheme.primaryContainer,
                borderRadius: BorderRadius.circular(16),
              ),
              child: Icon(
                Icons.calculate_outlined,
                color: colorScheme.onPrimaryContainer,
                size: 28,
              ),
            ),
            const SizedBox(height: 14),
            Text(
              'No courses yet',
              style: theme.textTheme.titleMedium?.copyWith(
                fontWeight: FontWeight.w600,
              ),
            ),
            const SizedBox(height: 6),
            Text(
              'Add your courses above to see your GPA update in real time.',
              textAlign: TextAlign.center,
              style: theme.textTheme.bodyMedium?.copyWith(
                color: colorScheme.onSurfaceVariant,
              ),
            ),
          ],
        ),
      ),
    );
  }
}

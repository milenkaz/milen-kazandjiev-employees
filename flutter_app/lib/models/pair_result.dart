import 'common_project.dart';

class PairResult {
  final int empId1;
  final int empId2;
  final int totalDays;
  final List<CommonProject> commonProjects;

  const PairResult({
    required this.empId1,
    required this.empId2,
    required this.totalDays,
    required this.commonProjects,
  });

  factory PairResult.fromJson(Map<String, dynamic> json) {
    return PairResult(
      empId1: json['empId1'] as int,
      empId2: json['empId2'] as int,
      totalDays: json['totalDays'] as int,
      commonProjects: (json['commonProjects'] as List)
          .map((e) => CommonProject.fromJson(e as Map<String, dynamic>))
          .toList(),
    );
  }
}
class CommonProject {
  final int projectId;
  final int daysWorked;

  const CommonProject({required this.projectId, required this.daysWorked});

  factory CommonProject.fromJson(Map<String, dynamic> json) {
    return CommonProject(
      projectId: json['projectId'] as int,
      daysWorked: json['daysWorked'] as int,
    );
  }
}
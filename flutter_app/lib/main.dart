import 'package:flutter/material.dart';
import 'pages/home_page.dart';

void main() => runApp(const EmployeePairApp());

class EmployeePairApp extends StatelessWidget {
  const EmployeePairApp({super.key});

  @override
  Widget build(BuildContext context) {
    return MaterialApp(
      title: 'Employee Pair Analyzer',
      debugShowCheckedModeBanner: false,
      theme: ThemeData(useMaterial3: true),
      home: const HomePage(),
    );
  }
}
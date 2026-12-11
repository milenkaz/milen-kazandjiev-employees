import 'package:file_picker/file_picker.dart';
import 'package:flutter/material.dart';
import '../models/pair_result.dart';
import '../services/api_service.dart';

class HomePage extends StatefulWidget {
  const HomePage({super.key});

  @override
  State<HomePage> createState() => _HomePageState();
}

class _HomePageState extends State<HomePage> {
  final ApiService _apiService = ApiService();

  bool _loading = false;
  String? _error;
  PairResult? _result;

  Future<void> _pickFile() async {
    final picked = await FilePicker.platform.pickFiles(
      type: FileType.custom,
      allowedExtensions: ['csv'],
      withData: true, // read the file bytes immediately (works on web too)
    );
    if (picked == null || picked.files.single.bytes == null) return; // user cancelled

    setState(() {
      _loading = true;
      _error = null;
    });

    try {
      final file = picked.files.single;
      final result = await _apiService.uploadCsv(file.bytes!, file.name);
      setState(() => _result = result);
    } on ApiException catch (e) {
      setState(() {
        _error = e.message;
        _result = null;
      });
    } catch (e) {
      setState(() {
        _error = 'Cannot reach the server. Is the backend running? ($e)';
        _result = null;
      });
    } finally {
      setState(() => _loading = false);
    }
  }

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      appBar: AppBar(title: const Text('Employee Pair Analyzer')),
      body: Padding(
        padding: const EdgeInsets.all(16),
        child: Column(
          crossAxisAlignment: CrossAxisAlignment.stretch,
          children: [
            ElevatedButton.icon(
              onPressed: _loading ? null : _pickFile,
              icon: const Icon(Icons.upload_file),
              label: Text(_loading ? 'Processing...' : 'Pick a CSV file'),
            ),
            if (_error != null)
              Padding(
                padding: const EdgeInsets.only(top: 12),
                child: Text(_error!, style: const TextStyle(color: Colors.red)),
              ),
            if (_result != null) ...[
              const SizedBox(height: 16),
              _ResultSummary(result: _result!),
              const SizedBox(height: 12),
              const _ProjectsTableHeader(),
              Expanded(
                child: _CommonProjectsTable(result: _result!),
              ),
            ],
          ],
        ),
      ),
    );
  }
}

class _ResultSummary extends StatelessWidget {
  final PairResult result;
  const _ResultSummary({required this.result});

  @override
  Widget build(BuildContext context) {
    return Text(
      'Best pair: ${result.empId1}, ${result.empId2} '
          '— ${result.totalDays} days in total',
      style: Theme.of(context).textTheme.titleMedium,
    );
  }
}

class _ProjectsTableHeader extends StatelessWidget {
  const _ProjectsTableHeader();

  @override
  Widget build(BuildContext context) {
    return DataTable(
      headingRowColor: WidgetStatePropertyAll(Colors.black12),
      columns: [
        DataColumn(label: Text('Employee ID #1')),
        DataColumn(label: Text('Employee ID #2')),
        DataColumn(label: Text('Project ID')),
        DataColumn(label: Text('Days worked')),
      ],
      rows: [],
    );
  }
}

/// Scrollable DataTable with one row per common project.
class _CommonProjectsTable extends StatelessWidget {
  final PairResult result;
  const _CommonProjectsTable({required this.result});

  @override
  Widget build(BuildContext context) {
    return SingleChildScrollView(
      child: DataTable(
        border: TableBorder.all(),
        columns: const [
          DataColumn(label: Text('Employee ID #1')),
          DataColumn(label: Text('Employee ID #2')),
          DataColumn(label: Text('Project ID')),
          DataColumn(label: Text('Days worked')),
        ],
        rows: result.commonProjects
            .map(
              (p) => DataRow(cells: [
            DataCell(Text('${result.empId1}')),
            DataCell(Text('${result.empId2}')),
            DataCell(Text('${p.projectId}')),
            DataCell(Text('${p.daysWorked}')),
          ]),
        )
            .toList(),
      ),
    );
  }
}
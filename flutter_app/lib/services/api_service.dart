import 'dart:convert';
import 'package:http/http.dart' as http;
import '../models/pair_result.dart';

class ApiException implements Exception {
  final String message;
  ApiException(this.message);

  @override
  String toString() => message;
}

class ApiService {

  static const String uploadUrl = 'http://192.168.0.113:8080/api/employees/upload';

  final http.Client _client;

  ApiService({http.Client? client}) : _client = client ?? http.Client();

  /// Sends the picked CSV file to the backend and returns the analysis result.
  Future<PairResult> uploadCsv(List<int> bytes, String filename) async {
    final request = http.MultipartRequest('POST', Uri.parse(uploadUrl))
      ..files.add(http.MultipartFile.fromBytes('file', bytes, filename: filename));

    final response = await request.send();
    final body = await response.stream.bytesToString();

    if (response.statusCode == 200 && body.trimLeft().startsWith('{')) {
      return PairResult.fromJson(jsonDecode(body) as Map<String, dynamic>);
    }

    throw ApiException(body.isEmpty ? 'Unexpected server response.' : body);
  }
}
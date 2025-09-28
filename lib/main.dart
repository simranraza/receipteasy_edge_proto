import 'dart:io';
import 'package:flutter/material.dart';
import 'package:edge_detection/edge_detection.dart';
import 'package:path_provider/path_provider.dart';

void main() {
  WidgetsFlutterBinding.ensureInitialized();
  runApp(const App());
}

class App extends StatelessWidget {
  const App({super.key});
  @override
  Widget build(BuildContext context) {
    return MaterialApp(
      title: 'ReceiptEasy (edge proto)',
      theme: ThemeData(useMaterial3: true, colorScheme: ColorScheme.fromSeed(seedColor: Colors.teal)),
      home: const HomePage(),
    );
  }
}

class HomePage extends StatefulWidget {
  const HomePage({super.key});
  @override
  State<HomePage> createState() => _HomePageState();
}

class _HomePageState extends State<HomePage> {
  final _captures = <File>[]; // in-memory for prototype

  Future<String> _nextImagePath() async {
    final dir = await getApplicationDocumentsDirectory();
    final filename = 'scan_${DateTime.now().millisecondsSinceEpoch}.jpg';
    return '${dir.path}/$filename';
  }

  Future<void> _scanAuto() async {
    try {
      final destPath = await _nextImagePath();

      // edge_detection auto-detects rectangle, crops, and writes to destPath
      final ok = await EdgeDetection.detectEdge(
        destPath,
        canUseGallery: false, // camera only (set true if you want gallery)
        androidScanTitle: 'Scan document',
        androidCropTitle: 'Adjust edges',       // shown if plugin exposes crop step (some builds)
        androidCropBlackWhiteTitle: 'B/W',
        androidCropReset: 'Reset',
      );

      if (ok != true) return; // user cancelled or detection failed
      final f = File(destPath);
      if (await f.exists()) {
        setState(() => _captures.insert(0, f));
        if (!mounted) return;
        ScaffoldMessenger.of(context).showSnackBar(
          const SnackBar(content: Text('Captured via auto edge detection')),
        );
      } else {
        if (!mounted) return;
        ScaffoldMessenger.of(context).showSnackBar(
          const SnackBar(content: Text('No output file generated')),
        );
      }
    } catch (e) {
      if (!mounted) return;
      ScaffoldMessenger.of(context).showSnackBar(
        SnackBar(content: Text('Scan failed: $e')),
      );
    }
  }

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      appBar: AppBar(title: const Text('ReceiptEasy – Edge Proto')),
      body: _captures.isEmpty
          ? const Center(child: Text('Tap “Scan” to auto-capture a receipt'))
          : ListView.separated(
              padding: const EdgeInsets.all(12),
              itemCount: _captures.length,
              separatorBuilder: (_, __) => const SizedBox(height: 12),
              itemBuilder: (context, i) {
                final f = _captures[i];
                return Card(
                  clipBehavior: Clip.antiAlias,
                  child: Column(
                    crossAxisAlignment: CrossAxisAlignment.start,
                    children: [
                      Image.file(f, fit: BoxFit.cover),
                      Padding(
                        padding: const EdgeInsets.all(12),
                        child: Text(
                          f.path.split('/').last,
                          style: Theme.of(context).textTheme.bodySmall,
                        ),
                      ),
                    ],
                  ),
                );
              },
            ),
      floatingActionButton: FloatingActionButton.extended(
        onPressed: _scanAuto,
        icon: const Icon(Icons.document_scanner),
        label: const Text('Scan'),
      ),
    );
  }
}

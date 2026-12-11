package com.example.employee_service;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/employees")
public class EmployeeController {

    private final PairService service;

    public EmployeeController(PairService service) { this.service = service; }

    @PostMapping("/upload")
    public ResponseEntity<?> upload(@RequestParam("file") MultipartFile file) {
        try {
            PairService.PairResult result = service.analyze(file);
            return result == null
                    ? ResponseEntity.ok("Няма двойки с общи проекти.")
                    : ResponseEntity.ok(result);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Грешка: " + e.getMessage());
        }
    }
}
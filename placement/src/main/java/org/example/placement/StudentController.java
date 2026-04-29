package org.example.placement;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/students")
@CrossOrigin(origins = "*")
@Validated
public class StudentController {

    private final StudentService studentService;

    @Autowired
    public StudentController(StudentService studentService) {
        this.studentService = studentService;
    }

    @GetMapping("/hello")
    public ResponseEntity<String> hello() {
        return ResponseEntity.ok("Placement Predictor API is running on port 8011");
    }

    @PostMapping
    public ResponseEntity<?> createStudent(@Valid @RequestBody StudentRequest request) {
        try {
            return new ResponseEntity<>(studentService.saveStudent(request), HttpStatus.CREATED);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping
    public ResponseEntity<?> getAllStudents() {
        try {
            return ResponseEntity.ok(studentService.getAllStudents());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getStudentById(@PathVariable Long id) {
        try {
            return ResponseEntity.ok(studentService.getStudentById(id));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping("/branch/{branch}")
    public ResponseEntity<?> getByBranch(@PathVariable String branch) {
        return ResponseEntity.ok(studentService.getByBranch(branch));
    }

    @GetMapping("/verdict/{verdict}")
    public ResponseEntity<?> getByVerdict(@PathVariable String verdict) {
        return ResponseEntity.ok(studentService.getByVerdict(verdict.toUpperCase()));
    }

    @GetMapping("/probability/{threshold}")
    public ResponseEntity<?> getHighProbability(@PathVariable Double threshold) {
        return ResponseEntity.ok(studentService.getHighProbability(threshold));
    }

    @GetMapping("/top/{n}")
    public ResponseEntity<?> getTopStudents(@PathVariable int n) {
        return ResponseEntity.ok(studentService.getTopStudents(Math.min(n, 50)));
    }

    @GetMapping("/today")
    public ResponseEntity<?> getTodaySubmissions() {
        return ResponseEntity.ok(studentService.getTodaySubmissions());
    }

    @GetMapping("/stats")
    public ResponseEntity<?> getDashboardStats() {
        return ResponseEntity.ok(studentService.getDashboardStats());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteStudent(@PathVariable Long id) {
        try {
            studentService.deleteStudent(id);
            return ResponseEntity.noContent().build();
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", e.getMessage()));
        }
    }
}

package pl.wsb.studentperformancedss.controller;


import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import pl.wsb.studentperformancedss.model.PerformancePrediction;
import pl.wsb.studentperformancedss.model.Student;
import pl.wsb.studentperformancedss.service.StudentService;

import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api")
public class ApiController {

    @Autowired
    private StudentService studentService;

    @GetMapping("/students")
    public List<Student> getAllStudents() {
        return studentService.getAllStudents();
    }

    @GetMapping("/students/{studentId}")
    public ResponseEntity<Student> getStudent(@PathVariable String studentId) {
        Optional<Student> student = studentService.getStudentByStudentId(studentId);
        return student.map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/students/{studentId}/performance")
    public ResponseEntity<Map<String, Object>> getStudentPerformance(@PathVariable String studentId) {
        Optional<Student> student = studentService.getStudentByStudentId(studentId);
        if (student.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        Map<String, Object> summary = studentService.getStudentAcademicSummary(studentId);
        return ResponseEntity.ok(summary);
    }

    @GetMapping("/students/{studentId}/predict/{subjectCode}")
    public ResponseEntity<PerformancePrediction> predictPerformance(
            @PathVariable String studentId,
            @PathVariable String subjectCode,
            @RequestParam(defaultValue = "Fall 2024") String semester) {
        try {
            PerformancePrediction prediction = studentService.predictPerformance(studentId, subjectCode, semester);
            return ResponseEntity.ok(prediction);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @GetMapping("/analytics/class/{classSection}")
    public ResponseEntity<Map<String, Object>> getClassAnalytics(@PathVariable String classSection) {
        Map<String, Object> analytics = studentService.getClassAnalytics(classSection);
        return ResponseEntity.ok(analytics);
    }

    @GetMapping("/analytics/system")
    public ResponseEntity<Map<String, Object>> getSystemStatistics() {
        Map<String, Object> stats = studentService.getSystemStatistics();
        return ResponseEntity.ok(stats);
    }
}
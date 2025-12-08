package pl.wsb.studentperformancedss.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import pl.wsb.studentperformancedss.model.PerformancePrediction;
import pl.wsb.studentperformancedss.model.Student;
import pl.wsb.studentperformancedss.model.StudentAssessment;
import pl.wsb.studentperformancedss.model.StudentSubjectPerformance;
import pl.wsb.studentperformancedss.service.StudentService;

import java.util.List;
import java.util.Optional;

@Controller
@RequestMapping("/students")
public class StudentController {

    @Autowired
    private StudentService studentService;

    @GetMapping
    public String listStudents(Model model) {
        List<Student> students = studentService.getAllStudents();
        model.addAttribute("students", students);
        return "students/list";
    }

    @GetMapping("/add")
    public String showAddForm(Model model) {
        model.addAttribute("student", new Student());
        return "students/add";
    }


    @PostMapping("/add")
    public String addStudent(@ModelAttribute Student student, RedirectAttributes redirectAttributes) {
        try {
            studentService.saveStudent(student);
            redirectAttributes.addFlashAttribute("successMessage", "Student added successfully!");
            return "redirect:/students";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Error adding student: " + e.getMessage());
            return "redirect:/students/add";
        }
    }

    @GetMapping("/search")
    public String searchStudents(@RequestParam String query, Model model) {
        List<Student> students = studentService.searchStudents(query);
        model.addAttribute("students", students);
        model.addAttribute("searchQuery", query);
        return "students/list";
    }

    @GetMapping("/class/{classSection}")
    public String viewClassStudents(@PathVariable String classSection, Model model) {
        List<Student> students = studentService.getStudentsByClass(classSection);
        model.addAttribute("students", students);
        model.addAttribute("classSection", classSection);
        return "students/list";
    }

    @GetMapping("/{id}")
    public String viewStudent(@PathVariable Long id, Model model) {
        Optional<Student> student = studentService.getStudentById(id);
        if (student.isPresent()) {
            String studentId = student.get().getStudentId();
            model.addAttribute("student", student.get());

            // Get academic summary
            var summary = studentService.getStudentAcademicSummary(studentId);
            model.addAttribute("summary", summary);

            // Get clustering information with meaningful description
            try {
                var clusteringInfo = studentService.getClusteringWithDescription(studentId);
                model.addAttribute("clusteringInfo", clusteringInfo);
            } catch (Exception e) {
                // Clustering failed, continue without it
                model.addAttribute("clusteringError", e.getMessage());
            }

            // Get NLP sentiment analysis
            try {
                var nlpAnalysis = studentService.getNlpAnalysis(studentId);
                model.addAttribute("nlpAnalysis", nlpAnalysis);
            } catch (Exception e) {
                // NLP failed, continue without it
                model.addAttribute("nlpError", e.getMessage());
            }

            return "students/view";
        } else {
            return "redirect:/students";
        }
    }

    @GetMapping("/{studentId}/performance")
    public String viewStudentPerformance(@PathVariable String studentId, Model model) {
        Optional<Student> student = studentService.getStudentByStudentId(studentId);
        if (student.isPresent()) {
            model.addAttribute("student", student.get());

            // Get subject performances
            List<StudentSubjectPerformance> performances = studentService.getStudentSubjectPerformance(studentId);
            model.addAttribute("performances", performances);

            // Get assessments
            List<StudentAssessment> assessments = studentService.getStudentAssessments(studentId);
            model.addAttribute("assessments", assessments);

            // Get classification risk levels for all subjects
            try {
                var classifications = studentService.getClassificationForAllSubjects(studentId);
                model.addAttribute("classifications", classifications);
            } catch (Exception e) {
                // Classification failed, continue without it
                model.addAttribute("classificationError", e.getMessage());
            }

            // Get academic summary for overall stats
            var summary = studentService.getStudentAcademicSummary(studentId);
            model.addAttribute("summary", summary);

            return "students/performance";
        } else {
            return "redirect:/students";
        }
    }

    @GetMapping("/{studentId}/predict/{subjectCode}")
    public String predictPerformance(@PathVariable String studentId,
                                     @PathVariable String subjectCode,
                                     @RequestParam(defaultValue = "Fall 2024") String semester,
                                     @RequestParam(defaultValue = "2") Integer nFuture,
                                     Model model) {
        try {
            PerformancePrediction prediction = studentService.predictPerformance(studentId, subjectCode, semester);
            Optional<Student> student = studentService.getStudentByStudentId(studentId);

            model.addAttribute("prediction", prediction);
            model.addAttribute("student", student.orElse(null));
            model.addAttribute("subjectCode", subjectCode);
            model.addAttribute("predictionModelTrained", true);

            // Get classification for this subject
            var classification = studentService.getClassification(studentId, subjectCode);
            model.addAttribute("classification", classification);
            model.addAttribute("classificationModelTrained", classification != null);

            // Get forecasting for future semesters
            var forecasting = studentService.getForecasting(studentId, subjectCode, nFuture);
            model.addAttribute("forecasting", forecasting);
            model.addAttribute("forecastingModelTrained", forecasting != null);

            return "students/prediction";
        } catch (RuntimeException e) {
            // Check if it's a model not trained error
            if (e.getMessage() != null && e.getMessage().contains("not trained")) {
                Optional<Student> student = studentService.getStudentByStudentId(studentId);
                model.addAttribute("student", student.orElse(null));
                model.addAttribute("subjectCode", subjectCode);
                model.addAttribute("predictionModelTrained", false);
                model.addAttribute("modelNotTrainedMessage", e.getMessage());
                
                // Still try to get classification and forecasting
                var classification = studentService.getClassification(studentId, subjectCode);
                model.addAttribute("classification", classification);
                model.addAttribute("classificationModelTrained", classification != null);
                
                var forecasting = studentService.getForecasting(studentId, subjectCode, nFuture);
                model.addAttribute("forecasting", forecasting);
                model.addAttribute("forecastingModelTrained", forecasting != null);
                
                return "students/prediction";
            }
            model.addAttribute("errorMessage", "Prediction failed: " + e.getMessage());
            return "redirect:/students/" + studentId + "/performance";
        } catch (Exception e) {
            model.addAttribute("errorMessage", "Prediction failed: " + e.getMessage());
            return "redirect:/students/" + studentId + "/performance";
        }
    }

//    @GetMapping("/search")
//    public String searchStudents(@RequestParam String query, Model model) {
//        List<Student> students = studentService.searchStudents(query);
//        model.addAttribute("students", students);
//        model.addAttribute("searchQuery", query);
//        return "students/list";
//    }
//
//    @GetMapping("/class/{classSection}")
//    public String viewClassStudents(@PathVariable String classSection, Model model) {
//        List<Student> students = studentService.getStudentsByClass(classSection);
//        model.addAttribute("students", students);
//        model.addAttribute("classSection", classSection);
//
//        // Get class analytics
//        var analytics = studentService.getClassAnalytics(classSection);
//        model.addAttribute("analytics", analytics);
//
//        return "students/class-view";
//    }
}
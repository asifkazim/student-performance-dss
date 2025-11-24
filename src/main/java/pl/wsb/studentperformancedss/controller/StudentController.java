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
            model.addAttribute("student", student.get());

            // Get academic summary
            var summary = studentService.getStudentAcademicSummary(student.get().getStudentId());
            model.addAttribute("summary", summary);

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

            return "students/performance";
        } else {
            return "redirect:/students";
        }
    }

    @GetMapping("/{studentId}/predict/{subjectCode}")
    public String predictPerformance(@PathVariable String studentId,
                                     @PathVariable String subjectCode,
                                     @RequestParam(defaultValue = "Fall 2024") String semester,
                                     Model model) {
        try {
            PerformancePrediction prediction = studentService.predictPerformance(studentId, subjectCode, semester);
            Optional<Student> student = studentService.getStudentByStudentId(studentId);

            model.addAttribute("prediction", prediction);
            model.addAttribute("student", student.orElse(null));
            return "students/prediction";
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
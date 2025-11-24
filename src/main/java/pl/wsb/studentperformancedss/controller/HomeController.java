package pl.wsb.studentperformancedss.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import pl.wsb.studentperformancedss.service.StudentService;

import java.util.Map;

@Controller
public class HomeController {

    @Autowired
    private StudentService studentService;

    @GetMapping("/")
    public String home(Model model) {
        try {
            // Get system statistics for dashboard
            Map<String, Object> stats = studentService.getSystemStatistics();
            model.addAllAttributes(stats);
        } catch (Exception e) {
            // If there's an error (like no data), set default values
            model.addAttribute("totalStudents", 0);
            model.addAttribute("averageStudyTime", 0);
            model.addAttribute("averageOverallScore", 0);
            model.addAttribute("studentsWithParentSupport", 0);
            model.addAttribute("overdueAssessments", 0);
        }

        return "home";
    }

    @GetMapping("/dashboard")
    public String dashboard(Model model) {
        return home(model);
    }

    @GetMapping("/analytics")
    public String analytics(Model model) {
        // Get comprehensive analytics
        Map<String, Object> stats = studentService.getSystemStatistics();
        model.addAllAttributes(stats);

        return "analytics";
    }
}
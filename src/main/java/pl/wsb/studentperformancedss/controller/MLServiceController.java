package pl.wsb.studentperformancedss.controller;


import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import pl.wsb.studentperformancedss.dto.PredictionResponse;
import pl.wsb.studentperformancedss.service.PythonDssClient;
import pl.wsb.studentperformancedss.repository.SubjectRepository;

@Controller
@RequestMapping("/ml")
public class MLServiceController {

    @Autowired
    private PythonDssClient pythonDssClient;
    
    @Autowired
    private SubjectRepository subjectRepository;

    /**
     * Redirect to unified AI Analysis page
     * Kept for backward compatibility
     */
    @GetMapping("/status")
    public String getMLServiceStatus() {
        return "redirect:/ml/analyze";
    }

    @PostMapping("/train")
    public String trainModel(@RequestParam(required = false) String subject,
                             RedirectAttributes redirectAttributes) {
        try {
            String result = pythonDssClient.trainPrediction();
            redirectAttributes.addFlashAttribute("successMessage",
                    "Model training initiated: " + result);
        } catch (PythonDssClient.PythonServiceException e) {
            redirectAttributes.addFlashAttribute("errorMessage",
                    "Training failed: " + e.getMessage());
        }

        return "redirect:/ml/status" + (subject != null ? "?subject=" + subject : "");
    }

    @GetMapping("/features/importance")
    public String getFeatureImportance(@RequestParam(required = false) String subject, Model model) {
        PredictionResponse response = new PredictionResponse();
        response.setSuccess(true);
        response.setMessage("Feature importance not available through API. Use Python service directly for detailed analysis.");
        response.setModelType("Python ML Service");
        model.addAttribute("response", response);
        model.addAttribute("subject", subject);
        model.addAttribute("subjects", subjectRepository.findAll());
        return "ml/feature-importance";
    }
}
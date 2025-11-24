package pl.wsb.studentperformancedss.controller;


import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import pl.wsb.studentperformancedss.dto.PredictionResponse;
import pl.wsb.studentperformancedss.service.MLServiceClient;
import pl.wsb.studentperformancedss.repository.SubjectRepository;

@Controller
@RequestMapping("/ml")
public class MLServiceController {

    @Autowired
    private MLServiceClient mlServiceClient;
    
    @Autowired
    private SubjectRepository subjectRepository;

    @GetMapping("/status")
    public String getMLServiceStatus(@RequestParam(required = false) String subject, Model model) {
        PredictionResponse status = mlServiceClient.getModelStatus(subject);
        model.addAttribute("status", status);
        model.addAttribute("subject", subject);
        model.addAttribute("subjects", subjectRepository.findAll());
        return "ml/status";
    }

    @PostMapping("/train")
    public String trainModel(@RequestParam(required = false) String subject,
                             RedirectAttributes redirectAttributes) {
        PredictionResponse response = mlServiceClient.trainModel(subject);

        if (response.isSuccess()) {
            redirectAttributes.addFlashAttribute("successMessage",
                    "Model training initiated: " + response.getMessage());
        } else {
            redirectAttributes.addFlashAttribute("errorMessage",
                    "Training failed: " + response.getMessage());
        }

        return "redirect:/ml/status" + (subject != null ? "?subject=" + subject : "");
    }

    @GetMapping("/features/importance")
    public String getFeatureImportance(@RequestParam(required = false) String subject, Model model) {
        PredictionResponse response = mlServiceClient.getFeatureImportance(subject);
        model.addAttribute("response", response);
        model.addAttribute("subject", subject);
        model.addAttribute("subjects", subjectRepository.findAll());
        return "ml/feature-importance";
    }
}
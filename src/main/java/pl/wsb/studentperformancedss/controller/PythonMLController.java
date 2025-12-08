package pl.wsb.studentperformancedss.controller;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import pl.wsb.studentperformancedss.dto.*;
import pl.wsb.studentperformancedss.model.Subject;
import pl.wsb.studentperformancedss.repository.SubjectRepository;
import pl.wsb.studentperformancedss.service.PythonDssClient;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Controller for Python ML service integration
 * Handles all 5 model types: Prediction, Classification, Clustering, Forecasting, NLP
 */
@Controller
@RequestMapping("/ml")
public class PythonMLController {
    private static final Logger logger = LoggerFactory.getLogger(PythonMLController.class);

    @Autowired
    private PythonDssClient pythonDssClient;

    @Autowired
    private SubjectRepository subjectRepository;

    /**
     * Main page - shows model selection form with service status
     */
    @GetMapping("/analyze")
    public String showAnalyzePage(Model model) {
        List<Subject> subjects = subjectRepository.findAll();
        model.addAttribute("subjects", subjects);
        model.addAttribute("modelTypes", getModelTypes());
        
        // Check service health
        boolean serviceOnline = pythonDssClient.checkServiceHealth();
        model.addAttribute("serviceOnline", serviceOnline);
        model.addAttribute("serviceUrl", pythonDssClient.getServiceUrl());
        
        return "ml/analyze";
    }

    /**
     * Handle form submission for all model types
     */
    @PostMapping("/analyze")
    public String analyze(
            @RequestParam String modelType,
            @RequestParam String studentId,
            @RequestParam(required = false) Integer subjectId,
            @RequestParam(required = false, defaultValue = "2") Integer nFuture,
            Model model,
            RedirectAttributes redirectAttributes) {

        try {
            // Validate student ID
            if (studentId == null || studentId.trim().isEmpty()) {
                redirectAttributes.addFlashAttribute("errorMessage", "Student ID is required.");
                return "redirect:/ml/analyze";
            }

            // Get subject info if needed
            Subject subject = null;
            if (subjectId != null) {
                Optional<Subject> subjectOpt = subjectRepository.findById(subjectId.longValue());
                if (subjectOpt.isPresent()) {
                    subject = subjectOpt.get();
                } else {
                    redirectAttributes.addFlashAttribute("errorMessage", "Subject not found.");
                    return "redirect:/ml/analyze";
                }
            }

            // Route to appropriate model handler
            switch (modelType) {
                case "PREDICTION":
                    return handlePrediction(studentId, subjectId, subject, model, redirectAttributes);
                case "CLASSIFICATION":
                    return handleClassification(studentId, subjectId, subject, model, redirectAttributes);
                case "CLUSTERING":
                    return handleClustering(studentId, model, redirectAttributes);
                case "FORECASTING":
                    return handleForecasting(studentId, subjectId, nFuture, subject, model, redirectAttributes);
                case "NLP":
                    return handleNlp(studentId, model, redirectAttributes);
                default:
                    redirectAttributes.addFlashAttribute("errorMessage", "Invalid model type selected.");
                    return "redirect:/ml/analyze";
            }

        } catch (Exception e) {
            logger.error("Error processing analysis request", e);
            redirectAttributes.addFlashAttribute("errorMessage", "Error: " + e.getMessage());
            return "redirect:/ml/analyze";
        }
    }

    private String handlePrediction(String studentId, Integer subjectId, Subject subject,
                                   Model model, RedirectAttributes redirectAttributes) {
        if (subjectId == null) {
            redirectAttributes.addFlashAttribute("errorMessage", "Subject is required for prediction.");
            return "redirect:/ml/analyze";
        }

        try {
            PythonPredictResponse response = pythonDssClient.predict(studentId, subjectId);
            
            model.addAttribute("modelType", "PREDICTION");
            model.addAttribute("studentId", studentId);
            model.addAttribute("subject", subject);
            model.addAttribute("response", response);
            model.addAttribute("subjects", subjectRepository.findAll());
            model.addAttribute("modelTypes", getModelTypes());
            
            return "ml/analyze-result";

        } catch (PythonDssClient.PythonServiceException e) {
            logger.error("Prediction failed", e);
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
            return "redirect:/ml/analyze";
        }
    }

    private String handleClassification(String studentId, Integer subjectId, Subject subject,
                                      Model model, RedirectAttributes redirectAttributes) {
        if (subjectId == null) {
            redirectAttributes.addFlashAttribute("errorMessage", "Subject is required for classification.");
            return "redirect:/ml/analyze";
        }

        try {
            PythonClassificationResponse response = pythonDssClient.classify(studentId, subjectId);
            
            model.addAttribute("modelType", "CLASSIFICATION");
            model.addAttribute("studentId", studentId);
            model.addAttribute("subject", subject);
            model.addAttribute("response", response);
            model.addAttribute("subjects", subjectRepository.findAll());
            model.addAttribute("modelTypes", getModelTypes());
            
            return "ml/analyze-result";

        } catch (PythonDssClient.PythonServiceException e) {
            logger.error("Classification failed", e);
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
            return "redirect:/ml/analyze";
        }
    }

    private String handleClustering(String studentId, Model model, RedirectAttributes redirectAttributes) {
        try {
            PythonClusterResponse response = pythonDssClient.cluster(studentId);
            
            model.addAttribute("modelType", "CLUSTERING");
            model.addAttribute("studentId", studentId);
            model.addAttribute("response", response);
            model.addAttribute("subjects", subjectRepository.findAll());
            model.addAttribute("modelTypes", getModelTypes());
            
            return "ml/analyze-result";

        } catch (PythonDssClient.PythonServiceException e) {
            logger.error("Clustering failed", e);
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
            return "redirect:/ml/analyze";
        }
    }

    private String handleForecasting(String studentId, Integer subjectId, Integer nFuture, Subject subject,
                                    Model model, RedirectAttributes redirectAttributes) {
        if (subjectId == null) {
            redirectAttributes.addFlashAttribute("errorMessage", "Subject is required for forecasting.");
            return "redirect:/ml/analyze";
        }

        try {
            PythonForecastResponse response = pythonDssClient.forecast(studentId, subjectId, nFuture);
            
            model.addAttribute("modelType", "FORECASTING");
            model.addAttribute("studentId", studentId);
            model.addAttribute("subject", subject);
            model.addAttribute("nFuture", nFuture);
            model.addAttribute("response", response);
            model.addAttribute("subjects", subjectRepository.findAll());
            model.addAttribute("modelTypes", getModelTypes());
            
            return "ml/analyze-result";

        } catch (PythonDssClient.PythonServiceException e) {
            logger.error("Forecasting failed", e);
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
            return "redirect:/ml/analyze";
        }
    }

    private String handleNlp(String studentId, Model model, RedirectAttributes redirectAttributes) {
        try {
            PythonNlpResponse response = pythonDssClient.analyzeNlp(studentId);
            
            model.addAttribute("modelType", "NLP");
            model.addAttribute("studentId", studentId);
            model.addAttribute("response", response);
            model.addAttribute("subjects", subjectRepository.findAll());
            model.addAttribute("modelTypes", getModelTypes());
            
            return "ml/analyze-result";

        } catch (PythonDssClient.PythonServiceException e) {
            logger.error("NLP analysis failed", e);
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
            return "redirect:/ml/analyze";
        }
    }

    /**
     * Admin endpoints for training models (optional)
     */
    @PostMapping("/train-prediction")
    public String trainPrediction(RedirectAttributes redirectAttributes) {
        try {
            String result = pythonDssClient.trainPrediction();
            redirectAttributes.addFlashAttribute("successMessage", "Prediction models training initiated: " + result);
        } catch (PythonDssClient.PythonServiceException e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Training failed: " + e.getMessage());
        }
        return "redirect:/ml/analyze";
    }

    @PostMapping("/train-classification")
    public String trainClassification(RedirectAttributes redirectAttributes) {
        try {
            String result = pythonDssClient.trainClassification();
            redirectAttributes.addFlashAttribute("successMessage", "Classification models training initiated: " + result);
        } catch (PythonDssClient.PythonServiceException e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Training failed: " + e.getMessage());
        }
        return "redirect:/ml/analyze";
    }

    @PostMapping("/train-clustering")
    public String trainClustering(RedirectAttributes redirectAttributes) {
        try {
            String result = pythonDssClient.trainClustering();
            redirectAttributes.addFlashAttribute("successMessage", "Clustering model training initiated: " + result);
        } catch (PythonDssClient.PythonServiceException e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Training failed: " + e.getMessage());
        }
        return "redirect:/ml/analyze";
    }

    private Map<String, String> getModelTypes() {
        Map<String, String> types = new HashMap<>();
        types.put("PREDICTION", "Prediction (Performance Forecast)");
        types.put("CLASSIFICATION", "Classification (Pass/Fail Risk)");
        types.put("CLUSTERING", "Clustering (Student Groups)");
        types.put("FORECASTING", "Forecasting (Time-Series)");
        types.put("NLP", "NLP (Sentiment Analysis)");
        return types;
    }
}


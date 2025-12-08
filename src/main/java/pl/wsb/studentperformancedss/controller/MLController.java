package pl.wsb.studentperformancedss.controller;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import pl.wsb.studentperformancedss.dto.PredictionRequest;
import pl.wsb.studentperformancedss.dto.PredictionResponse;
import pl.wsb.studentperformancedss.dto.TrainingRequest;
import pl.wsb.studentperformancedss.dto.*;
import pl.wsb.studentperformancedss.model.Subject;
import pl.wsb.studentperformancedss.repository.SubjectRepository;
import pl.wsb.studentperformancedss.service.PythonDssClient;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

/**
 * ML Controller - Exposes ML training and prediction endpoints
 * Now uses Python ML service for all operations
 */
@RestController
@RequestMapping("/api/ml")
@CrossOrigin(origins = "*")
public class MLController {
    private static final Logger logger = LoggerFactory.getLogger(MLController.class);
    
    @Autowired
    private PythonDssClient pythonDssClient;
    
    @Autowired
    private SubjectRepository subjectRepository;
    
    /**
     * Train prediction models using Python service
     */
    @PostMapping("/train")
    public ResponseEntity<PredictionResponse> trainModel(@RequestBody(required = false) TrainingRequest request) {
        try {
            logger.info("Training request received - delegating to Python service");
            
            String result = pythonDssClient.trainPrediction();
            
            PredictionResponse response = new PredictionResponse();
            response.setSuccess(true);
            response.setMessage("Training initiated: " + result);
            response.setModelType("Python ML Service");
            
            return ResponseEntity.ok(response);
            
        } catch (PythonDssClient.PythonServiceException e) {
            logger.error("Training failed", e);
            PredictionResponse errorResponse = new PredictionResponse();
            errorResponse.setSuccess(false);
            errorResponse.setMessage("Training failed: " + e.getMessage());
            return ResponseEntity.ok(errorResponse);
        }
    }
    
    /**
     * Predict student performance using Python service
     */
    @PostMapping("/predict")
    public ResponseEntity<PredictionResponse> predict(@RequestBody PredictionRequest request) {
        try {
            logger.info("Prediction request for student: {} in subject: {}", 
                request.getStudentId(), request.getSubjectCode());
            
            // Convert subjectCode to subjectId
            Optional<Subject> subjectOpt = subjectRepository.findBySubjectCode(request.getSubjectCode());
            if (subjectOpt.isEmpty()) {
                PredictionResponse errorResponse = new PredictionResponse();
                errorResponse.setSuccess(false);
                errorResponse.setMessage("Subject not found: " + request.getSubjectCode());
                return ResponseEntity.ok(errorResponse);
            }
            
            Integer subjectId = subjectOpt.get().getId().intValue();
            
            // Call Python service
            PythonPredictResponse pythonResponse = pythonDssClient.predict(request.getStudentId(), subjectId);
            
            // Convert to PredictionResponse
            PredictionResponse response = new PredictionResponse();
            response.setSuccess(true);
            response.setMessage("Prediction generated successfully");
            response.setStudentId(pythonResponse.getStudent_id());
            response.setSubjectCode(request.getSubjectCode());
            response.setSemester(request.getSemester());
            response.setPredictedScore(pythonResponse.getPredicted_percentage());
            response.setPredictedGrade(pythonResponse.getPredicted_grade());
            response.setConfidence(0.85); // Default confidence for Python predictions
            response.setRiskLevel(determineRiskLevel(pythonResponse.getPredicted_percentage()));
            
            logger.info("Prediction completed: score={}, grade={}",
                String.format("%.2f", pythonResponse.getPredicted_percentage()), pythonResponse.getPredicted_grade());
            
            return ResponseEntity.ok(response);
            
        } catch (PythonDssClient.PythonServiceException e) {
            logger.error("Prediction failed", e);
            PredictionResponse errorResponse = new PredictionResponse();
            errorResponse.setSuccess(false);
            errorResponse.setMessage("Prediction failed: " + e.getMessage());
            return ResponseEntity.ok(errorResponse);
        }
    }
    
    private String determineRiskLevel(double score) {
        if (score >= 75) return "LOW";
        if (score >= 60) return "MEDIUM";
        return "HIGH";
    }
    
    /**
     * Get model status
     */
    @GetMapping("/status")
    public ResponseEntity<PredictionResponse> getStatus(@RequestParam(required = false) String subject) {
        PredictionResponse response = new PredictionResponse();
        response.setSuccess(true);
        response.setMessage("Python ML Service is operational");
        response.setModelType("Python ML Service");
        return ResponseEntity.ok(response);
    }
    
    /**
     * Get feature importance (not available from Python service directly)
     */
    @GetMapping("/features/importance")
    public ResponseEntity<PredictionResponse> getFeatureImportance(@RequestParam(required = false) String subject) {
        PredictionResponse response = new PredictionResponse();
        response.setSuccess(true);
        response.setMessage("Feature importance not available through API. Use Python service directly for detailed analysis.");
        response.setModelType("Python ML Service");
        return ResponseEntity.ok(response);
    }
    
    /**
     * Health check
     */
    @GetMapping("/health")
    public ResponseEntity<Map<String, String>> health() {
        Map<String, String> status = new HashMap<>();
        status.put("status", "healthy");
        status.put("service", "python-ml-service");
        status.put("backend", "Python FastAPI");
        return ResponseEntity.ok(status);
    }
}


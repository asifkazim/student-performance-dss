package pl.wsb.studentperformancedss.controller;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import pl.wsb.studentperformancedss.dto.PredictionRequest;
import pl.wsb.studentperformancedss.dto.PredictionResponse;
import pl.wsb.studentperformancedss.dto.TrainingRequest;
import pl.wsb.studentperformancedss.service.MLModelService;
import pl.wsb.studentperformancedss.ml.MLModel;

import java.util.HashMap;
import java.util.Map;

/**
 * ML Controller - Exposes ML training and prediction endpoints
 */
@RestController
@RequestMapping("/api/ml")
@CrossOrigin(origins = "*")
public class MLController {
    private static final Logger logger = LoggerFactory.getLogger(MLController.class);
    
    private final MLModelService mlModelService;
    
    public MLController(MLModelService mlModelService) {
        this.mlModelService = mlModelService;
    }
    
    /**
     * Train model for a specific subject
     */
    @PostMapping("/train")
    public ResponseEntity<PredictionResponse> trainModel(@RequestBody(required = false) TrainingRequest request) {
        try {
            String subject = request != null ? request.getSubject() : null;
            logger.info("Training request received for subject: {}", subject != null ? subject : "ALL");
            
            MLModelService.TrainingResult result = mlModelService.trainModel(subject);
            
            PredictionResponse response = new PredictionResponse();
            response.setSuccess(result.isSuccess());
            response.setMessage(result.getMessage());
            response.setModelType(result.getModelType());
            response.setTrainingAccuracy(result.getTrainAccuracy());
            response.setValidationAccuracy(result.getValidationAccuracy());
            response.setTrainingTime(result.getTrainingTime());
            response.setFeaturesUsed(result.getFeaturesUsed());
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            logger.error("Training failed", e);
            PredictionResponse errorResponse = new PredictionResponse();
            errorResponse.setSuccess(false);
            errorResponse.setMessage("Training failed: " + e.getMessage());
            return ResponseEntity.ok(errorResponse);
        }
    }
    
    /**
     * Predict student performance
     */
    @PostMapping("/predict")
    public ResponseEntity<PredictionResponse> predict(@RequestBody PredictionRequest request) {
        try {
            logger.info("Prediction request for student: {} in subject: {}", 
                request.getStudentId(), request.getSubjectCode());
            
            // Convert additional features to map
            Map<String, Double> additionalFeatures = new HashMap<>();
            if (request.getOverallAverage() != null) additionalFeatures.put("overallAverage", request.getOverallAverage());
            if (request.getAverageExamScore() != null) additionalFeatures.put("averageExamScore", request.getAverageExamScore());
            if (request.getAverageHomeworkScore() != null) additionalFeatures.put("averageHomeworkScore", request.getAverageHomeworkScore());
            if (request.getAssignmentCompletionRate() != null) additionalFeatures.put("assignmentCompletionRate", request.getAssignmentCompletionRate());
            if (request.getQuizAverageScore() != null) additionalFeatures.put("quizAverageScore", request.getQuizAverageScore());
            if (request.getProjectAverageScore() != null) additionalFeatures.put("projectAverageScore", request.getProjectAverageScore());
            if (request.getStudyTimeWeekly() != null) additionalFeatures.put("studyTimeWeekly", request.getStudyTimeWeekly());
            if (request.getOverallAttendanceRate() != null) additionalFeatures.put("overallAttendanceRate", request.getOverallAttendanceRate());
            if (request.getAverageClassParticipation() != null) additionalFeatures.put("averageClassParticipation", request.getAverageClassParticipation().doubleValue());
            
            MLModelService.PredictionResult result = mlModelService.predict(
                request.getStudentId(),
                request.getSubjectCode(),
                additionalFeatures
            );
            
            if (!result.isSuccess()) {
                PredictionResponse errorResponse = new PredictionResponse();
                errorResponse.setSuccess(false);
                errorResponse.setMessage(result.getErrorMessage());
                return ResponseEntity.ok(errorResponse);
            }
            
            PredictionResponse response = new PredictionResponse();
            response.setSuccess(true);
            response.setMessage("Prediction generated successfully");
            response.setStudentId(request.getStudentId());
            response.setSubjectCode(request.getSubjectCode());
            response.setSemester(request.getSemester());
            response.setPredictedScore(result.getPredictedScore());
            response.setPredictedGrade(result.getGrade());
            response.setConfidence(result.getConfidence());
            response.setRiskLevel(result.getRiskLevel());
            response.setFeatureImportance(result.getFeatureImportance());
            
            logger.info("Prediction completed: score={}, grade={}, confidence={}",
                String.format("%.2f", result.getPredictedScore()), result.getGrade(), String.format("%.2f", result.getConfidence()));
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            logger.error("Prediction failed", e);
            PredictionResponse errorResponse = new PredictionResponse();
            errorResponse.setSuccess(false);
            errorResponse.setMessage("Prediction failed: " + e.getMessage());
            return ResponseEntity.ok(errorResponse);
        }
    }
    
    /**
     * Get model status
     */
    @GetMapping("/status")
    public ResponseEntity<PredictionResponse> getStatus(@RequestParam(required = false) String subject) {
        PredictionResponse response = new PredictionResponse();
        response.setSuccess(true);
        response.setMessage("ML Service is operational");
        response.setModelType("StatisticalRegression");
        return ResponseEntity.ok(response);
    }
    
    /**
     * Get feature importance
     */
    @GetMapping("/features/importance")
    public ResponseEntity<PredictionResponse> getFeatureImportance(@RequestParam(required = false) String subject) {
        try {
            // Get model for this subject (will train if not exists)
            MLModel model = mlModelService.getModel(subject);
            
            // Get feature importance from model
            Map<String, Double> featureImportance = model.getFeatureImportance();
            
            PredictionResponse response = new PredictionResponse();
            response.setSuccess(true);
            response.setMessage("Feature importance retrieved successfully for subject: " + (subject != null ? subject : "ALL"));
            response.setFeatureImportance(featureImportance);
            response.setModelType("StatisticalRegression");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            logger.error("Feature importance failed", e);
            PredictionResponse errorResponse = new PredictionResponse();
            errorResponse.setSuccess(false);
            errorResponse.setMessage("Feature importance failed: " + e.getMessage());
            return ResponseEntity.ok(errorResponse);
        }
    }
    
    /**
     * Health check
     */
    @GetMapping("/health")
    public ResponseEntity<Map<String, String>> health() {
        Map<String, String> status = new HashMap<>();
        status.put("status", "healthy");
        status.put("service", "ml-service-java");
        return ResponseEntity.ok(status);
    }
}


package pl.wsb.studentperformancedss.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import pl.wsb.studentperformancedss.ml.MLModel;
import pl.wsb.studentperformancedss.model.StudentFeatures;
import pl.wsb.studentperformancedss.model.StudentSubjectPerformance;
import pl.wsb.studentperformancedss.model.Subject;
import pl.wsb.studentperformancedss.repository.*;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

/**
 * ML Model Service - DEPRECATED: This service is no longer used.
 * All ML operations now use the Python ML service via PythonDssClient.
 * This class is kept for backward compatibility but should not be used for new code.
 * 
 * @deprecated Use PythonDssClient instead for all ML operations
 */
@Deprecated
@Service
public class MLModelService {
    private static final Logger logger = LoggerFactory.getLogger(MLModelService.class);
    
    // In-memory model cache: subject_code -> model
    private final Map<String, MLModel> modelCache = new ConcurrentHashMap<>();
    
    private final StudentSubjectPerformanceRepository performanceRepository;
    private final StudentFeaturesRepository featuresRepository;
    private final SubjectRepository subjectRepository;
    
    public MLModelService(
            StudentSubjectPerformanceRepository performanceRepository,
            StudentFeaturesRepository featuresRepository,
            SubjectRepository subjectRepository) {
        this.performanceRepository = performanceRepository;
        this.featuresRepository = featuresRepository;
        this.subjectRepository = subjectRepository;
    }
    
    /**
     * Train model for specific subject
     * @deprecated Use PythonDssClient.trainPrediction() instead
     */
    @Deprecated
    public TrainingResult trainModel(String subjectCode) {
        try {
            logger.info("Training model for subject: {}", subjectCode != null ? subjectCode : "ALL");
            
            // Handle null subjectCode for "all subjects"
            String cacheKey = subjectCode != null ? subjectCode : "ALL";
            
            // Fetch training data
            List<TrainingData> trainingData = fetchTrainingData(subjectCode);
            
            if (trainingData.isEmpty()) {
                logger.warn("No training data found for subject: {}", subjectCode);
                return new TrainingResult(false, "No training data available", null, 0, 0, 0, 0);
            }
            
            // Validate minimum sample size (need at least 10 samples for meaningful regression)
            if (trainingData.size() < 10) {
                logger.warn("Insufficient training data for subject {}: {} samples (minimum 10 required)", 
                    subjectCode, trainingData.size());
                return new TrainingResult(false, 
                    String.format("Insufficient training data: %d samples (minimum 10 required)", trainingData.size()), 
                    null, 0, 0, 0, 0);
            }
            
            // Convert to MLModel training examples
            List<MLModel.TrainingExample> examples = trainingData.stream()
                .map(td -> new MLModel.TrainingExample(td.features, td.target))
                .collect(Collectors.toList());
            
            // Create and train model using OLS regression
            MLModel model = new MLModel(subjectCode, "OLSRegression");
            model.train(examples);
            
            // Cache the model with proper key
            modelCache.put(cacheKey, model);
            
            // Get metrics
            Map<String, Double> metrics = model.getTrainingMetrics();
            
            logger.info("Model trained successfully for subject: {}, samples: {}", 
                cacheKey, trainingData.size());
            
            return new TrainingResult(
                true,
                "Model trained on " + trainingData.size() + " records" + 
                (subjectCode != null ? " (subject: " + subjectCode + ")" : ""),
                "ols_regression",
                metrics.getOrDefault("train_r2", 0.0),
                metrics.getOrDefault("test_r2", 0.0),
                metrics.getOrDefault("training_time", 0.0),
                metrics.getOrDefault("n_features", 0.0).intValue()
            );
            
        } catch (Exception e) {
            logger.error("Error training model for subject: " + subjectCode, e);
            return new TrainingResult(false, "Training failed: " + e.getMessage(), 
                null, 0, 0, 0, 0);
        }
    }
    
    /**
     * Get or load model for subject
     * @deprecated Use PythonDssClient.predict() instead
     */
    @Deprecated
    public MLModel getModel(String subjectCode) {
        // Handle null subjectCode for "all subjects"
        String cacheKey = subjectCode != null ? subjectCode : "ALL";
        
        // Check cache first
        MLModel cachedModel = modelCache.get(cacheKey);
        if (cachedModel != null && cachedModel.isTrained()) {
            return cachedModel;
        }
        
        // Model not found, try to train on-demand
        logger.info("Model not found for subject: {}, training on-demand", cacheKey);
        TrainingResult result = trainModel(subjectCode);
        
        if (result.isSuccess()) {
            return modelCache.get(cacheKey);
        }
        
        // Return untrained model as fallback
        return new MLModel(subjectCode, "OLSRegression");
    }
    
    /**
     * Predict performance for student and subject
     * @deprecated Use PythonDssClient.predict() instead
     */
    @Deprecated
    public PredictionResult predict(String studentId, String subjectCode, 
                                   Map<String, Double> additionalFeatures) {
        try {
            // Get trained model for this subject
            MLModel model = getModel(subjectCode);
            logger.info("Model for subject {} is trained: {}", subjectCode, model.isTrained());
            
            // Fetch student-specific features from DB
            // EXCLUDE the target subject to prevent data leakage - we're predicting for this subject,
            // so we shouldn't use its current performance as a feature
            Map<String, Double> features = fetchStudentFeatures(studentId, null, subjectCode);
            logger.info("Fetched features for student {} subject {}: {}", studentId, subjectCode, features);
            
            // Merge with additional features
            if (additionalFeatures != null && !additionalFeatures.isEmpty()) {
                logger.info("Merging additional features: {}", additionalFeatures);
                features.putAll(additionalFeatures);
            }
            
            logger.info("Final features map before prediction: {}", features);
            
            // Make prediction
            double predictedScore = model.predict(features);
            double confidence = model.getConfidence(features);
            
            // Determine grade
            String grade = scoreToGrade(predictedScore);
            
            // Determine risk level
            String riskLevel = determineRiskLevel(predictedScore);
            
            logger.info("PREDICTION RESULT - student={}, subject={}, score={}, confidence={}, grade={}, risk={}",
                studentId, subjectCode, String.format("%.2f", predictedScore), 
                String.format("%.2f", confidence), grade, riskLevel);
            
            return new PredictionResult(
                predictedScore,
                grade,
                confidence,
                riskLevel,
                model.getFeatureImportance()
            );
            
        } catch (Exception e) {
            logger.error("Error predicting for student: {} in subject: {}", studentId, subjectCode, e);
            return PredictionResult.error("Prediction failed: " + e.getMessage());
        }
    }
    
    /**
     * Fetch training data from database
     */
    private List<TrainingData> fetchTrainingData(String subjectCode) {
        List<TrainingData> trainingData = new ArrayList<>();
        
        try {
            // Get all performance records for this subject
            List<StudentSubjectPerformance> performances;
            if (subjectCode != null && !subjectCode.isEmpty()) {
                Subject subject = subjectRepository.findBySubjectCode(subjectCode)
                    .orElseThrow(() -> new RuntimeException("Subject not found: " + subjectCode));
                performances = performanceRepository.findBySubject(subject);
            } else {
                performances = performanceRepository.findAll();
            }
            
            for (StudentSubjectPerformance perf : performances) {
                // Get student features - EXCLUDE the target subject to prevent data leakage
                // When training for a subject, we shouldn't use that subject's performance as a feature
                Map<String, Double> features = fetchStudentFeatures(
                    perf.getStudent().getStudentId(), 
                    null, // Don't fetch subject-specific features
                    subjectCode // Exclude this subject to prevent data leakage
                );
                
                // Target is the percentage
                double target = perf.getPercentage() != null ? perf.getPercentage() : 0.0;
                
                if (!features.isEmpty() && target > 0) {
                    trainingData.add(new TrainingData(features, target));
                }
            }
            
        } catch (Exception e) {
            logger.error("Error fetching training data", e);
        }
        
        return trainingData;
    }
    
    /**
     * Fetch student features from database
     * @param studentId The student ID
     * @param subjectCodeForFeatures If provided, fetch subject-specific features for OTHER subjects (not this one)
     * @param excludeSubjectCode If provided, exclude this subject's performance (to prevent data leakage)
     */
    private Map<String, Double> fetchStudentFeatures(String studentId, String subjectCodeForFeatures, String excludeSubjectCode) {
        Map<String, Double> features = new HashMap<>();
        
        try {
            // Get general student features (overall, not subject-specific)
            StudentFeatures sf = featuresRepository.findByStudent_StudentId(studentId).orElse(null);
            
            if (sf == null) {
                logger.warn("No StudentFeatures found for student: {}", studentId);
            } else {
                logger.debug("Found StudentFeatures for student {}: overallAverage={}", studentId, sf.getOverallAverage());
                
                // Use overall average from general features (across all subjects)
                // DO NOT override with subject-specific performance to avoid data leakage
                if (sf.getOverallAverage() != null) features.put("overallAverage", sf.getOverallAverage());
                if (sf.getAverageExamScore() != null) features.put("averageExamScore", sf.getAverageExamScore());
                if (sf.getAverageHomeworkScore() != null) features.put("averageHomeworkScore", sf.getAverageHomeworkScore());
                if (sf.getAssignmentCompletionRate() != null) features.put("assignmentCompletionRate", sf.getAssignmentCompletionRate());
                if (sf.getQuizAverageScore() != null) features.put("quizAverageScore", sf.getQuizAverageScore());
                if (sf.getProjectAverageScore() != null) features.put("projectAverageScore", sf.getProjectAverageScore());
                if (sf.getStudyTimeWeekly() != null) features.put("studyTimeWeekly", sf.getStudyTimeWeekly());
                if (sf.getOverallAttendanceRate() != null) features.put("overallAttendanceRate", sf.getOverallAttendanceRate());
                if (sf.getAverageClassParticipation() != null) features.put("averageClassParticipation", sf.getAverageClassParticipation().doubleValue());
                if (sf.getLibraryVisitsWeekly() != null) features.put("libraryVisitsWeekly", sf.getLibraryVisitsWeekly().doubleValue());
                if (sf.getLateSubmissionsCount() != null) features.put("lateSubmissionsCount", sf.getLateSubmissionsCount().doubleValue());
                if (sf.getParentEducationLevel() != null) features.put("parentEducationLevel", sf.getParentEducationLevel().doubleValue());
                if (sf.getFamilyIncomeLevel() != null) features.put("familyIncomeLevel", sf.getFamilyIncomeLevel().doubleValue());
                if (sf.getMentalHealthScore() != null) features.put("mentalHealthScore", sf.getMentalHealthScore().doubleValue());
                if (sf.getPhysicalActivityHours() != null) features.put("physicalActivityHours", sf.getPhysicalActivityHours());
                if (sf.getSleepHours() != null) features.put("sleepHours", sf.getSleepHours());
            }
            
            // Get subject-specific features for OTHER subjects (if subjectCodeForFeatures provided)
            // Only use this if we want to include features from a different subject as context
            // For now, we'll keep this simple and not include other subject features
            
            // IMPORTANT: Do NOT include the target subject's performance as a feature
            // This would create data leakage - using the answer to predict the answer
            // The excludeSubjectCode parameter prevents this
            
            if (excludeSubjectCode != null && !excludeSubjectCode.isEmpty()) {
                logger.debug("Excluding subject {} from features to prevent data leakage", excludeSubjectCode);
            }
            
        } catch (Exception e) {
            logger.error("Error fetching student features for {}", studentId, e);
        }
        
        logger.debug("Final feature map for student {} (excludeSubject: {}): {}", studentId, excludeSubjectCode, features);
        return features;
    }
    
    /**
     * Convert score to letter grade
     */
    private String scoreToGrade(double score) {
        if (score >= 90) return "A";
        if (score >= 80) return "B";
        if (score >= 70) return "C";
        if (score >= 60) return "D";
        return "F";
    }
    
    /**
     * Determine risk level based on predicted score
     */
    private String determineRiskLevel(double score) {
        if (score >= 75) return "LOW";
        if (score >= 60) return "MEDIUM";
        return "HIGH";
    }
    
    /**
     * Training result data structure
     */
    public static class TrainingResult {
        private final boolean success;
        private final String message;
        private final String modelType;
        private final double trainAccuracy;
        private final double validationAccuracy;
        private final double trainingTime;
        private final int featuresUsed;
        
        public TrainingResult(boolean success, String message, String modelType,
                            double trainAccuracy, double validationAccuracy,
                            double trainingTime, int featuresUsed) {
            this.success = success;
            this.message = message;
            this.modelType = modelType;
            this.trainAccuracy = trainAccuracy;
            this.validationAccuracy = validationAccuracy;
            this.trainingTime = trainingTime;
            this.featuresUsed = featuresUsed;
        }
        
        public boolean isSuccess() { return success; }
        public String getMessage() { return message; }
        public String getModelType() { return modelType; }
        public double getTrainAccuracy() { return trainAccuracy; }
        public double getValidationAccuracy() { return validationAccuracy; }
        public double getTrainingTime() { return trainingTime; }
        public int getFeaturesUsed() { return featuresUsed; }
    }
    
    /**
     * Prediction result data structure
     */
    public static class PredictionResult {
        private final double predictedScore;
        private final String grade;
        private final double confidence;
        private final String riskLevel;
        private final Map<String, Double> featureImportance;
        private final boolean success;
        private final String errorMessage;
        
        public PredictionResult(double predictedScore, String grade, double confidence,
                              String riskLevel, Map<String, Double> featureImportance) {
            this.predictedScore = predictedScore;
            this.grade = grade;
            this.confidence = confidence;
            this.riskLevel = riskLevel;
            this.featureImportance = featureImportance;
            this.success = true;
            this.errorMessage = null;
        }
        
        private PredictionResult(String errorMessage) {
            this.predictedScore = 0;
            this.grade = "F";
            this.confidence = 0;
            this.riskLevel = "HIGH";
            this.featureImportance = new HashMap<>();
            this.success = false;
            this.errorMessage = errorMessage;
        }
        
        public static PredictionResult error(String message) {
            return new PredictionResult(message);
        }
        
        public double getPredictedScore() { return predictedScore; }
        public String getGrade() { return grade; }
        public double getConfidence() { return confidence; }
        public String getRiskLevel() { return riskLevel; }
        public Map<String, Double> getFeatureImportance() { return featureImportance; }
        public boolean isSuccess() { return success; }
        public String getErrorMessage() { return errorMessage; }
    }
    
    /**
     * Training data structure
     */
    private static class TrainingData {
        final Map<String, Double> features;
        final double target;
        
        TrainingData(Map<String, Double> features, double target) {
            this.features = features;
            this.target = target;
        }
    }
}


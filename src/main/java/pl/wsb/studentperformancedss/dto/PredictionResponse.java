package pl.wsb.studentperformancedss.dto;

import java.util.Map;

public class PredictionResponse {
    private boolean success;
    private String message;
    private String studentId;
    private String subjectCode;
    private String semester;

    // Prediction results
    private Double predictedScore;
    private String predictedGrade;
    private Double confidence;
    private String riskLevel;

    // Detailed predictions
    private Map<String, Double> assessmentTypePredictions;
    private Map<String, Double> featureImportance;

    // Recommendations
    private String recommendations;
    private Map<String, String> improvementAreas;

    // Model info
    private String modelType;
    private Double modelAccuracy;
    
    // Training metrics
    private Double trainingAccuracy;
    private Double validationAccuracy;
    private Double trainingTime;
    private Integer featuresUsed;

    // Constructors
    public PredictionResponse() {}

    public PredictionResponse(boolean success, String message) {
        this.success = success;
        this.message = message;
    }

    // Getters and Setters
    public boolean isSuccess() { return success; }
    public void setSuccess(boolean success) { this.success = success; }

    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }

    public String getStudentId() { return studentId; }
    public void setStudentId(String studentId) { this.studentId = studentId; }

    public String getSubjectCode() { return subjectCode; }
    public void setSubjectCode(String subjectCode) { this.subjectCode = subjectCode; }

    public String getSemester() { return semester; }
    public void setSemester(String semester) { this.semester = semester; }

    public Double getPredictedScore() { return predictedScore; }
    public void setPredictedScore(Double predictedScore) { this.predictedScore = predictedScore; }

    public String getPredictedGrade() { return predictedGrade; }
    public void setPredictedGrade(String predictedGrade) { this.predictedGrade = predictedGrade; }

    public Double getConfidence() { return confidence; }
    public void setConfidence(Double confidence) { this.confidence = confidence; }

    public String getRiskLevel() { return riskLevel; }
    public void setRiskLevel(String riskLevel) { this.riskLevel = riskLevel; }

    public Map<String, Double> getAssessmentTypePredictions() { return assessmentTypePredictions; }
    public void setAssessmentTypePredictions(Map<String, Double> assessmentTypePredictions) { this.assessmentTypePredictions = assessmentTypePredictions; }

    public Map<String, Double> getFeatureImportance() { return featureImportance; }
    public void setFeatureImportance(Map<String, Double> featureImportance) { this.featureImportance = featureImportance; }

    public String getRecommendations() { return recommendations; }
    public void setRecommendations(String recommendations) { this.recommendations = recommendations; }

    public Map<String, String> getImprovementAreas() { return improvementAreas; }
    public void setImprovementAreas(Map<String, String> improvementAreas) { this.improvementAreas = improvementAreas; }

    public String getModelType() { return modelType; }
    public void setModelType(String modelType) { this.modelType = modelType; }

    public Double getModelAccuracy() { return modelAccuracy; }
    public void setModelAccuracy(Double modelAccuracy) { this.modelAccuracy = modelAccuracy; }
    
    public Double getTrainingAccuracy() { return trainingAccuracy; }
    public void setTrainingAccuracy(Double trainingAccuracy) { this.trainingAccuracy = trainingAccuracy; }
    
    public Double getValidationAccuracy() { return validationAccuracy; }
    public void setValidationAccuracy(Double validationAccuracy) { this.validationAccuracy = validationAccuracy; }
    
    public Double getTrainingTime() { return trainingTime; }
    public void setTrainingTime(Double trainingTime) { this.trainingTime = trainingTime; }
    
    public Integer getFeaturesUsed() { return featuresUsed; }
    public void setFeaturesUsed(Integer featuresUsed) { this.featuresUsed = featuresUsed; }

    @Override
    public String toString() {
        return "PredictionResponse{" +
                "success=" + success +
                ", message='" + message + '\'' +
                ", studentId='" + studentId + '\'' +
                ", subjectCode='" + subjectCode + '\'' +
                ", semester='" + semester + '\'' +
                ", predictedScore=" + predictedScore +
                ", predictedGrade='" + predictedGrade + '\'' +
                ", confidence=" + confidence +
                ", riskLevel='" + riskLevel + '\'' +
                ", assessmentTypePredictions=" + assessmentTypePredictions +
                ", featureImportance=" + featureImportance +
                ", recommendations='" + recommendations + '\'' +
                ", improvementAreas=" + improvementAreas +
                ", modelType='" + modelType + '\'' +
                ", modelAccuracy=" + modelAccuracy +
                '}';
    }
}

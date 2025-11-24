package pl.wsb.studentperformancedss.model;

import java.time.LocalDateTime;
import java.util.Map;

public class PerformancePrediction {
    private String studentId;
    private String studentName;
    private String subjectName;
    private String semester;

    // Prediction results
    private Double predictedScore;
    private String predictedGrade;
    private Double confidenceLevel;
    private String riskLevel; // LOW, MEDIUM, HIGH

    // Detailed predictions for different assessment types
    private Map<String, Double> assessmentTypePredictions; // EXAM, HOMEWORK, QUIZ, PROJECT

    // Feature importance
    private Map<String, Double> featureImportance;

    // Recommendations
    private String recommendations;
    private Map<String, String> improvementAreas;

    private LocalDateTime predictionDate;

    // Constructors
    public PerformancePrediction() {
        this.predictionDate = LocalDateTime.now();
    }

    public PerformancePrediction(String studentId, String studentName, String subjectName, String semester) {
        this();
        this.studentId = studentId;
        this.studentName = studentName;
        this.subjectName = subjectName;
        this.semester = semester;
    }

    // Getters and Setters
    public String getStudentId() { return studentId; }
    public void setStudentId(String studentId) { this.studentId = studentId; }

    public String getStudentName() { return studentName; }
    public void setStudentName(String studentName) { this.studentName = studentName; }

    public String getSubjectName() { return subjectName; }
    public void setSubjectName(String subjectName) { this.subjectName = subjectName; }

    public String getSemester() { return semester; }
    public void setSemester(String semester) { this.semester = semester; }

    public Double getPredictedScore() { return predictedScore; }
    public void setPredictedScore(Double predictedScore) { this.predictedScore = predictedScore; }

    public String getPredictedGrade() { return predictedGrade; }
    public void setPredictedGrade(String predictedGrade) { this.predictedGrade = predictedGrade; }

    public Double getConfidenceLevel() { return confidenceLevel; }
    public void setConfidenceLevel(Double confidenceLevel) { this.confidenceLevel = confidenceLevel; }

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

    public LocalDateTime getPredictionDate() { return predictionDate; }
    public void setPredictionDate(LocalDateTime predictionDate) { this.predictionDate = predictionDate; }
}
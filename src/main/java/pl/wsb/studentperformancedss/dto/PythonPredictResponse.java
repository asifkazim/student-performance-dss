package pl.wsb.studentperformancedss.dto;

import java.util.List;

/**
 * Response DTO for Python /predict endpoint
 */
public class PythonPredictResponse {
    private String student_id;
    private Integer subject_id;
    private Double predicted_percentage;
    private String predicted_grade;
    private List<String> recommendations;

    public PythonPredictResponse() {}

    public String getStudent_id() {
        return student_id;
    }

    public void setStudent_id(String student_id) {
        this.student_id = student_id;
    }

    public Integer getSubject_id() {
        return subject_id;
    }

    public void setSubject_id(Integer subject_id) {
        this.subject_id = subject_id;
    }

    public Double getPredicted_percentage() {
        return predicted_percentage;
    }

    public void setPredicted_percentage(Double predicted_percentage) {
        this.predicted_percentage = predicted_percentage;
    }

    public String getPredicted_grade() {
        return predicted_grade;
    }

    public void setPredicted_grade(String predicted_grade) {
        this.predicted_grade = predicted_grade;
    }

    public List<String> getRecommendations() {
        return recommendations;
    }

    public void setRecommendations(List<String> recommendations) {
        this.recommendations = recommendations;
    }
}


package pl.wsb.studentperformancedss.dto;

/**
 * Forecast item within PythonForecastResponse
 */
public class PythonForecastItem {
    private String semester;  // Format: "YYYY-S" (e.g., "2024-1", "2024-2")
    private Double predicted_percentage;
    private String predicted_grade;

    public PythonForecastItem() {}

    public String getSemester() {
        return semester;
    }

    public void setSemester(String semester) {
        this.semester = semester;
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
}


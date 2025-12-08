package pl.wsb.studentperformancedss.dto;

import java.util.List;

/**
 * Response DTO for Python /forecast endpoint
 */
public class PythonForecastResponse {
    private String student_id;
    private Integer subject_id;
    private List<PythonForecastItem> forecasts;

    public PythonForecastResponse() {}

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

    public List<PythonForecastItem> getForecasts() {
        return forecasts;
    }

    public void setForecasts(List<PythonForecastItem> forecasts) {
        this.forecasts = forecasts;
    }
}


package pl.wsb.studentperformancedss.dto;

/**
 * Request DTO for Python /nlp-analyze endpoint
 */
public class PythonNlpRequest {
    private String student_id;

    public PythonNlpRequest() {}

    public PythonNlpRequest(String studentId) {
        this.student_id = studentId;
    }

    public String getStudent_id() {
        return student_id;
    }

    public void setStudent_id(String student_id) {
        this.student_id = student_id;
    }
}


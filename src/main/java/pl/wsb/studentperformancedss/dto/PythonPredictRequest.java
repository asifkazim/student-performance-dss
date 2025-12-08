package pl.wsb.studentperformancedss.dto;

/**
 * Request DTO for Python /predict endpoint
 */
public class PythonPredictRequest {
    private String student_id;
    private Integer subject_id;

    public PythonPredictRequest() {}

    public PythonPredictRequest(String studentId, Integer subjectId) {
        this.student_id = studentId;
        this.subject_id = subjectId;
    }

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
}


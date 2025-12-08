package pl.wsb.studentperformancedss.dto;

/**
 * Request DTO for Python /forecast endpoint
 */
public class PythonForecastRequest {
    private String student_id;
    private Integer subject_id;
    private Integer n_future;

    public PythonForecastRequest() {}

    public PythonForecastRequest(String studentId, Integer subjectId, Integer nFuture) {
        this.student_id = studentId;
        this.subject_id = subjectId;
        this.n_future = nFuture;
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

    public Integer getN_future() {
        return n_future;
    }

    public void setN_future(Integer n_future) {
        this.n_future = n_future;
    }
}


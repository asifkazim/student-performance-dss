package pl.wsb.studentperformancedss.dto;

/**
 * Response DTO for Python /classify endpoint
 */
public class PythonClassificationResponse {
    private String student_id;
    private Integer subject_id;
    private Double prob_pass;
    private Double prob_fail;
    private String risk_level; // LOW_RISK, MEDIUM_RISK, HIGH_RISK

    public PythonClassificationResponse() {}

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

    public Double getProb_pass() {
        return prob_pass;
    }

    public void setProb_pass(Double prob_pass) {
        this.prob_pass = prob_pass;
    }

    public Double getProb_fail() {
        return prob_fail;
    }

    public void setProb_fail(Double prob_fail) {
        this.prob_fail = prob_fail;
    }

    public String getRisk_level() {
        return risk_level;
    }

    public void setRisk_level(String risk_level) {
        this.risk_level = risk_level;
    }
}


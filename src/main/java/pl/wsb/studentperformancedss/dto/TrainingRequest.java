package pl.wsb.studentperformancedss.dto;

/**
 * Request DTO for training models
 */
public class TrainingRequest {
    private String subject;
    
    public TrainingRequest() {}
    
    public TrainingRequest(String subject) {
        this.subject = subject;
    }
    
    public String getSubject() {
        return subject;
    }
    
    public void setSubject(String subject) {
        this.subject = subject;
    }
}


package pl.wsb.studentperformancedss.dto;

import java.util.List;

/**
 * Response DTO for Python /nlp-analyze endpoint
 */
public class PythonNlpResponse {
    private String student_id;
    private String sentiment_label; // "positive", "neutral", or "negative"
    private Double sentiment_score;
    private Integer feedback_count;
    private List<String> sample_feedbacks;

    public PythonNlpResponse() {}

    public String getStudent_id() {
        return student_id;
    }

    public void setStudent_id(String student_id) {
        this.student_id = student_id;
    }

    public String getSentiment_label() {
        return sentiment_label;
    }

    public void setSentiment_label(String sentiment_label) {
        this.sentiment_label = sentiment_label;
    }

    public Double getSentiment_score() {
        return sentiment_score;
    }

    public void setSentiment_score(Double sentiment_score) {
        this.sentiment_score = sentiment_score;
    }

    public Integer getFeedback_count() {
        return feedback_count;
    }

    public void setFeedback_count(Integer feedback_count) {
        this.feedback_count = feedback_count;
    }

    public List<String> getSample_feedbacks() {
        return sample_feedbacks;
    }

    public void setSample_feedbacks(List<String> sample_feedbacks) {
        this.sample_feedbacks = sample_feedbacks;
    }
}


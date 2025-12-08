package pl.wsb.studentperformancedss.dto;

/**
 * Error response DTO from Python FastAPI
 */
public class PythonErrorResponse {
    private String detail;

    public PythonErrorResponse() {}

    public String getDetail() {
        return detail;
    }

    public void setDetail(String detail) {
        this.detail = detail;
    }
}


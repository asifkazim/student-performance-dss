package pl.wsb.studentperformancedss.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;
import pl.wsb.studentperformancedss.dto.*;

/**
 * Service client for Python FastAPI ML service
 * Handles all communication with the Python backend at http://localhost:8000
 */
@Service
public class PythonDssClient {
    private static final Logger logger = LoggerFactory.getLogger(PythonDssClient.class);

    @Value("${python.ml.service.url:http://localhost:8000}")
    private String pythonServiceUrl;

    @Value("${python.ml.service.timeout.connect:5000}")
    private int connectTimeout;

    @Value("${python.ml.service.timeout.read:10000}")
    private int readTimeout;

    private final RestTemplate restTemplate;

    public PythonDssClient() {
        this.restTemplate = createRestTemplateWithTimeout();
    }

    private RestTemplate createRestTemplateWithTimeout() {
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(connectTimeout);
        factory.setReadTimeout(readTimeout);
        return new RestTemplate(factory);
    }

    public String getServiceUrl() {
        return pythonServiceUrl;
    }

    /**
     * Predict student performance in a subject
     */
    public PythonPredictResponse predict(String studentId, Integer subjectId) throws PythonServiceException {
        try {
            String url = pythonServiceUrl + "/predict";
            logger.info("Calling Python /predict for student: {}, subject: {}", studentId, subjectId);

            PythonPredictRequest request = new PythonPredictRequest(studentId, subjectId);
            HttpEntity<PythonPredictRequest> entity = createJsonEntity(request);

            ResponseEntity<PythonPredictResponse> response = restTemplate.exchange(
                    url, HttpMethod.POST, entity, PythonPredictResponse.class);

            logger.info("Prediction response received successfully");
            return response.getBody();

        } catch (HttpClientErrorException e) {
            handleHttpError(e, "prediction");
            if (isModelNotTrainedError(e)) {
                throw new ModelNotTrainedException("Prediction model not trained for this subject. Please train the model first.", e);
            }
            throw new PythonServiceException("Prediction failed: " + extractErrorDetail(e), e);
        } catch (RestClientException e) {
            logger.error("Connection error calling Python prediction service", e);
            throw new PythonServiceException("Python service unavailable. Please check if the service is running.", e);
        }
    }

    /**
     * Classify pass/fail risk for a student in a subject
     */
    public PythonClassificationResponse classify(String studentId, Integer subjectId) throws PythonServiceException {
        try {
            String url = pythonServiceUrl + "/classify";
            logger.info("Calling Python /classify for student: {}, subject: {}", studentId, subjectId);

            PythonPredictRequest request = new PythonPredictRequest(studentId, subjectId);
            HttpEntity<PythonPredictRequest> entity = createJsonEntity(request);

            ResponseEntity<PythonClassificationResponse> response = restTemplate.exchange(
                    url, HttpMethod.POST, entity, PythonClassificationResponse.class);

            logger.info("Classification response received successfully");
            return response.getBody();

        } catch (HttpClientErrorException e) {
            handleHttpError(e, "classification");
            if (isModelNotTrainedError(e)) {
                throw new ModelNotTrainedException("Classification model not trained for this subject. Please train the model first.", e);
            }
            throw new PythonServiceException("Classification failed: " + extractErrorDetail(e), e);
        } catch (RestClientException e) {
            logger.error("Connection error calling Python classification service", e);
            throw new PythonServiceException("Python service unavailable. Please check if the service is running.", e);
        }
    }

    /**
     * Cluster student into behavioral/performance groups
     */
    public PythonClusterResponse cluster(String studentId) throws PythonServiceException {
        try {
            String url = pythonServiceUrl + "/cluster";
            logger.info("Calling Python /cluster for student: {}", studentId);

            PythonClusterRequest request = new PythonClusterRequest(studentId);
            HttpEntity<PythonClusterRequest> entity = createJsonEntity(request);

            ResponseEntity<PythonClusterResponse> response = restTemplate.exchange(
                    url, HttpMethod.POST, entity, PythonClusterResponse.class);

            logger.info("Clustering response received successfully");
            return response.getBody();

        } catch (HttpClientErrorException e) {
            handleHttpError(e, "clustering");
            if (isModelNotTrainedError(e)) {
                throw new ModelNotTrainedException("Clustering model not trained. Please train the clustering model first.", e);
            }
            throw new PythonServiceException("Clustering failed: " + extractErrorDetail(e), e);
        } catch (RestClientException e) {
            logger.error("Connection error calling Python clustering service", e);
            throw new PythonServiceException("Python service unavailable. Please check if the service is running.", e);
        }
    }

    /**
     * Forecast future performance for a student in a subject
     */
    public PythonForecastResponse forecast(String studentId, Integer subjectId, Integer nFuture) throws PythonServiceException {
        try {
            String url = pythonServiceUrl + "/forecast";
            logger.info("Calling Python /forecast for student: {}, subject: {}, n_future: {}", studentId, subjectId, nFuture);

            PythonForecastRequest request = new PythonForecastRequest(studentId, subjectId, nFuture);
            HttpEntity<PythonForecastRequest> entity = createJsonEntity(request);

            ResponseEntity<PythonForecastResponse> response = restTemplate.exchange(
                    url, HttpMethod.POST, entity, PythonForecastResponse.class);

            logger.info("Forecast response received successfully");
            return response.getBody();

        } catch (HttpClientErrorException e) {
            handleHttpError(e, "forecasting");
            if (isModelNotTrainedError(e)) {
                throw new ModelNotTrainedException("Forecasting model not available. Historical data may be insufficient.", e);
            }
            throw new PythonServiceException("Forecasting failed: " + extractErrorDetail(e), e);
        } catch (RestClientException e) {
            logger.error("Connection error calling Python forecast service", e);
            throw new PythonServiceException("Python service unavailable. Please check if the service is running.", e);
        }
    }

    /**
     * Analyze sentiment of student feedback using NLP
     */
    public PythonNlpResponse analyzeNlp(String studentId) throws PythonServiceException {
        try {
            String url = pythonServiceUrl + "/nlp-analyze";
            logger.info("Calling Python /nlp-analyze for student: {}", studentId);

            PythonNlpRequest request = new PythonNlpRequest(studentId);
            HttpEntity<PythonNlpRequest> entity = createJsonEntity(request);

            ResponseEntity<PythonNlpResponse> response = restTemplate.exchange(
                    url, HttpMethod.POST, entity, PythonNlpResponse.class);

            logger.info("NLP analysis response received successfully");
            return response.getBody();

        } catch (HttpClientErrorException e) {
            handleHttpError(e, "NLP analysis");
            throw new PythonServiceException("NLP analysis failed: " + extractErrorDetail(e), e);
        } catch (RestClientException e) {
            logger.error("Connection error calling Python NLP service", e);
            throw new PythonServiceException("Python service unavailable. Please check if the service is running.", e);
        }
    }

    /**
     * Train prediction models (admin/optional)
     */
    public String trainPrediction() throws PythonServiceException {
        try {
            String url = pythonServiceUrl + "/train-prediction";
            logger.info("Calling Python /train-prediction");

            HttpEntity<Void> entity = createJsonEntity(null);
            ResponseEntity<String> response = restTemplate.exchange(
                    url, HttpMethod.POST, entity, String.class);

            logger.info("Training response received");
            return response.getBody();

        } catch (RestClientException e) {
            logger.error("Error calling Python training service", e);
            throw new PythonServiceException("Training failed: " + e.getMessage(), e);
        }
    }

    /**
     * Train classification models (admin/optional)
     */
    public String trainClassification() throws PythonServiceException {
        try {
            String url = pythonServiceUrl + "/train-classification";
            logger.info("Calling Python /train-classification");

            HttpEntity<Void> entity = createJsonEntity(null);
            ResponseEntity<String> response = restTemplate.exchange(
                    url, HttpMethod.POST, entity, String.class);

            logger.info("Classification training response received");
            return response.getBody();

        } catch (RestClientException e) {
            logger.error("Error calling Python classification training service", e);
            throw new PythonServiceException("Training failed: " + e.getMessage(), e);
        }
    }

    /**
     * Train clustering model (admin/optional)
     */
    public String trainClustering() throws PythonServiceException {
        try {
            String url = pythonServiceUrl + "/train-clustering";
            logger.info("Calling Python /train-clustering");

            HttpEntity<Void> entity = createJsonEntity(null);
            ResponseEntity<String> response = restTemplate.exchange(
                    url, HttpMethod.POST, entity, String.class);

            logger.info("Clustering training response received");
            return response.getBody();

        } catch (RestClientException e) {
            logger.error("Error calling Python clustering training service", e);
            throw new PythonServiceException("Training failed: " + e.getMessage(), e);
        }
    }

    /**
     * Check if Python ML service is online and accessible
     * Returns true if service is reachable, false otherwise
     */
    public boolean checkServiceHealth() {
        try {
            // Try to access the FastAPI docs endpoint as a health check
            // FastAPI automatically provides /docs endpoint
            String url = pythonServiceUrl + "/docs";
            ResponseEntity<String> response = restTemplate.exchange(
                    url, HttpMethod.GET, null, String.class);
            logger.debug("Python service health check successful");
            return response.getStatusCode().is2xxSuccessful();
        } catch (RestClientException e) {
            logger.debug("Python service health check failed: {}", e.getMessage());
            return false;
        }
    }

    // Helper methods

    private <T> HttpEntity<T> createJsonEntity(T body) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        return new HttpEntity<>(body, headers);
    }

    private void handleHttpError(HttpClientErrorException e, String operation) {
        logger.error("HTTP error during {}: Status={}, Body={}", operation, e.getStatusCode(), e.getResponseBodyAsString());
    }

    /**
     * Check if error indicates model is not trained (404 or specific error messages)
     */
    private boolean isModelNotTrainedError(HttpClientErrorException e) {
        if (e.getStatusCode().value() == 404) {
            return true;
        }
        String errorDetail = extractErrorDetail(e);
        return errorDetail != null && (
            errorDetail.contains("not found") ||
            errorDetail.contains("not trained") ||
            errorDetail.contains("FileNotFoundError") ||
            errorDetail.contains("model not found")
        );
    }

    private String extractErrorDetail(HttpClientErrorException e) {
        try {
            // Try to parse error response as PythonErrorResponse
            String responseBody = e.getResponseBodyAsString();
            if (responseBody != null && responseBody.contains("\"detail\"")) {
                // Simple extraction - could use ObjectMapper for proper parsing
                int detailStart = responseBody.indexOf("\"detail\"");
                if (detailStart != -1) {
                    int valueStart = responseBody.indexOf("\"", detailStart + 8) + 1;
                    int valueEnd = responseBody.indexOf("\"", valueStart);
                    if (valueEnd > valueStart) {
                        return responseBody.substring(valueStart, valueEnd);
                    }
                }
            }
            return e.getResponseBodyAsString();
        } catch (Exception ex) {
            return e.getMessage();
        }
    }

    /**
     * Custom exception for Python service errors
     */
    public static class PythonServiceException extends Exception {
        public PythonServiceException(String message) {
            super(message);
        }

        public PythonServiceException(String message, Throwable cause) {
            super(message, cause);
        }
    }

    /**
     * Exception indicating that a model is not trained
     */
    public static class ModelNotTrainedException extends PythonServiceException {
        public ModelNotTrainedException(String message) {
            super(message);
        }

        public ModelNotTrainedException(String message, Throwable cause) {
            super(message, cause);
        }
    }
}


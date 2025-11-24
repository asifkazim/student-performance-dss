package pl.wsb.studentperformancedss.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import pl.wsb.studentperformancedss.dto.PredictionRequest;
import pl.wsb.studentperformancedss.dto.PredictionResponse;
import pl.wsb.studentperformancedss.dto.TrainingRequest;

@Service
public class MLServiceClient {
    private static final Logger logger = LoggerFactory.getLogger(MLServiceClient.class);

    @Value("${ml.service.url:http://localhost:8080/api/ml}")
    private String mlServiceUrl;

    private final RestTemplate restTemplate;

    public MLServiceClient() {
        this.restTemplate = new RestTemplate();
    }

    public PredictionResponse predictPerformance(PredictionRequest request) {
        try {
            String url = mlServiceUrl + "/predict";
            logger.info("Sending prediction request to ML service: {}", url);

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);


            logger.info("REQUEST --- {}",request);
            HttpEntity<PredictionRequest> entity = new HttpEntity<>(request, headers);

            ResponseEntity<PredictionResponse> response = restTemplate.postForEntity(
                    url, entity, PredictionResponse.class);

            logger.info("Prediction response received: {}", response.getBody());
            return response.getBody();
        } catch (Exception e) {
            logger.error("ML Service prediction request failed: {}", e.getMessage());
            PredictionResponse errorResponse = new PredictionResponse();
            errorResponse.setSuccess(false);
            errorResponse.setMessage("ML Service unavailable: " + e.getMessage());
            return errorResponse;
        }
    }

    public PredictionResponse trainModel(String subjectCode) {
        try {
            String url = mlServiceUrl + "/train";
            
            logger.info("Sending training request to ML service for subject: {}", 
                       subjectCode != null ? subjectCode : "ALL");

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);

            // Create request object with subject parameter
            TrainingRequest trainingRequest = new TrainingRequest(subjectCode);

            HttpEntity<TrainingRequest> entity = new HttpEntity<>(trainingRequest, headers);

            ResponseEntity<PredictionResponse> response = restTemplate.postForEntity(
                    url, entity, PredictionResponse.class);

            logger.info("Training response received: {}", response.getBody().isSuccess());
            return response.getBody();
        } catch (Exception e) {
            logger.error("ML Service training request failed: {}", e.getMessage());
            PredictionResponse errorResponse = new PredictionResponse();
            errorResponse.setSuccess(false);
            errorResponse.setMessage("ML Service unavailable: " + e.getMessage());
            return errorResponse;
        }
    }

    public PredictionResponse getModelStatus(String subjectCode) {
        try {
            String url = mlServiceUrl + "/status";
            if (subjectCode != null) {
                url += "?subject=" + subjectCode;
            }

            logger.info("Sending status request to ML service: {}", url);

            ResponseEntity<PredictionResponse> response = restTemplate.getForEntity(
                    url, PredictionResponse.class);

            return response.getBody();
        } catch (Exception e) {
            logger.error("ML Service status request failed: {}", e.getMessage());
            PredictionResponse errorResponse = new PredictionResponse();
            errorResponse.setSuccess(false);
            errorResponse.setMessage("ML Service unavailable: " + e.getMessage());
            return errorResponse;
        }
    }

    public PredictionResponse getFeatureImportance(String subjectCode) {
        try {
            String url = mlServiceUrl + "/features/importance";
            if (subjectCode != null) {
                url += "?subject=" + subjectCode;
            }

            ResponseEntity<PredictionResponse> response = restTemplate.getForEntity(
                    url, PredictionResponse.class);

            return response.getBody();
        } catch (Exception e) {
            logger.error("ML Service feature importance request failed: {}", e.getMessage());
            PredictionResponse errorResponse = new PredictionResponse();
            errorResponse.setSuccess(false);
            errorResponse.setMessage("ML Service unavailable: " + e.getMessage());
            return errorResponse;
        }
    }
}
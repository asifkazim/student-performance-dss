package pl.wsb.studentperformancedss.ml;

import org.apache.commons.math3.stat.regression.OLSMultipleLinearRegression;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

/**
 * Machine Learning Model for Student Performance Prediction
 * DEPRECATED: This Java-based ML model is no longer used.
 * All ML operations now use the Python ML service.
 * This class is kept for backward compatibility but should not be used for new code.
 * 
 * @deprecated Use Python ML service via PythonDssClient instead
 */
@Deprecated
public class MLModel {
    private static final Logger logger = LoggerFactory.getLogger(MLModel.class);
    
    // Model metadata
    private final String subjectCode;
    private final String modelName;
    private boolean isTrained;
    private long trainedDate;
    private Map<String, Double> trainingMetrics;
    
    // OLS Regression model
    private OLSMultipleLinearRegression regressionModel;
    
    // Feature normalization parameters
    private final Map<String, Double> featureMeans;
    private final Map<String, Double> featureStds;
    private final List<String> featureOrder; // Maintain feature order for prediction
    
    // Model coefficients (intercept + feature weights)
    private double intercept;
    private final Map<String, Double> featureWeights;
    
    // Feature importance (coefficient magnitudes)
    private final Map<String, Double> featureImportance;
    
    public MLModel(String subjectCode, String modelName) {
        this.subjectCode = subjectCode;
        this.modelName = modelName;
        this.isTrained = false;
        this.trainedDate = 0;
        this.trainingMetrics = new HashMap<>();
        this.featureMeans = new HashMap<>();
        this.featureStds = new HashMap<>();
        this.featureOrder = new ArrayList<>();
        this.featureWeights = new HashMap<>();
        this.featureImportance = new HashMap<>();
        this.regressionModel = new OLSMultipleLinearRegression();
        this.intercept = 0.0;
    }
    
    /**
     * Train model using historical data with proper OLS regression
     * @deprecated Use Python ML service training instead
     */
    @Deprecated
    public void train(List<TrainingExample> trainingData) {
        if (trainingData == null || trainingData.isEmpty()) {
            logger.warn("Cannot train model with empty data");
            return;
        }
        
        logger.info("Training {} model for subject {} with {} examples", 
            modelName, subjectCode, trainingData.size());
        
        long startTime = System.currentTimeMillis();
        
        try {
            // Split data into train and test sets (80/20)
            Collections.shuffle(trainingData, new Random(42)); // Reproducible shuffle
            int splitIndex = (int) (trainingData.size() * 0.8);
            List<TrainingExample> trainData = trainingData.subList(0, splitIndex);
            List<TrainingExample> testData = trainingData.subList(splitIndex, trainingData.size());
            
            logger.info("Train set: {} examples, Test set: {} examples", trainData.size(), testData.size());
            
            // Get all feature names and establish order
            Set<String> allFeatures = new HashSet<>();
            for (TrainingExample ex : trainData) {
                allFeatures.addAll(ex.getFeatures().keySet());
            }
            featureOrder.addAll(allFeatures.stream().sorted().collect(Collectors.toList()));
            
            if (featureOrder.isEmpty()) {
                logger.warn("No features found in training data");
                return;
            }
            
            // Calculate feature statistics for normalization (using training data only)
            calculateFeatureStatistics(trainData);
            
            // Prepare training data with normalized features
            double[][] X_train = prepareFeatureMatrix(trainData);
            double[] y_train = trainData.stream().mapToDouble(TrainingExample::getTarget).toArray();
            
            // Prepare test data with normalized features
            double[][] X_test = prepareFeatureMatrix(testData);
            double[] y_test = testData.stream().mapToDouble(TrainingExample::getTarget).toArray();
            
            // Train OLS regression model
            regressionModel.newSampleData(y_train, X_train);
            
            // Extract coefficients
            double[] coefficients = regressionModel.estimateRegressionParameters();
            if (coefficients.length > 0) {
                intercept = coefficients[0]; // First coefficient is intercept
                
                // Store feature weights
                for (int i = 0; i < featureOrder.size() && i < coefficients.length - 1; i++) {
                    double weight = coefficients[i + 1]; // Skip intercept
                    featureWeights.put(featureOrder.get(i), weight);
                    featureImportance.put(featureOrder.get(i), Math.abs(weight));
                }
            }
            
            // Calculate metrics
            double trainR2 = calculateR2(X_train, y_train);
            double testR2 = calculateR2(X_test, y_test);
            double trainRMSE = calculateRMSE(X_train, y_train);
            double testRMSE = calculateRMSE(X_test, y_test);
            
            long trainingTime = System.currentTimeMillis() - startTime;
            
            // Store metrics
            trainingMetrics.put("train_r2", trainR2);
            trainingMetrics.put("test_r2", testR2);
            trainingMetrics.put("train_rmse", trainRMSE);
            trainingMetrics.put("test_rmse", testRMSE);
            trainingMetrics.put("training_time", trainingTime / 1000.0); // Convert to seconds
            trainingMetrics.put("n_features", (double) featureOrder.size());
            trainingMetrics.put("n_train_samples", (double) trainData.size());
            trainingMetrics.put("n_test_samples", (double) testData.size());
            
            this.isTrained = true;
            this.trainedDate = System.currentTimeMillis();
            
            logger.info("Model training completed. Train R2: {}, Test R2: {}, Train RMSE: {}, Test RMSE: {}", 
                String.format("%.3f", trainR2), String.format("%.3f", testR2), 
                String.format("%.2f", trainRMSE), String.format("%.2f", testRMSE));
            
        } catch (Exception e) {
            logger.error("Error training model", e);
            this.isTrained = false;
        }
    }
    
    /**
     * Calculate feature statistics (mean and std) for normalization
     */
    private void calculateFeatureStatistics(List<TrainingExample> data) {
        featureMeans.clear();
        featureStds.clear();
        
        for (String feature : featureOrder) {
            List<Double> values = data.stream()
                .filter(ex -> ex.getFeatures().containsKey(feature) && 
                            ex.getFeatures().get(feature) != null)
                .map(ex -> ex.getFeatures().get(feature))
                .collect(Collectors.toList());
            
            if (!values.isEmpty()) {
                double mean = values.stream().mapToDouble(Double::doubleValue).average().orElse(0.0);
                double variance = values.stream()
                    .mapToDouble(v -> Math.pow(v - mean, 2))
                    .average()
                    .orElse(0.0);
                double std = Math.sqrt(variance);
                
                featureMeans.put(feature, mean);
                featureStds.put(feature, std > 0 ? std : 1.0); // Avoid division by zero
            } else {
                featureMeans.put(feature, 0.0);
                featureStds.put(feature, 1.0);
            }
        }
    }
    
    /**
     * Prepare feature matrix with normalized features
     */
    private double[][] prepareFeatureMatrix(List<TrainingExample> data) {
        double[][] matrix = new double[data.size()][featureOrder.size()];
        
        for (int i = 0; i < data.size(); i++) {
            TrainingExample ex = data.get(i);
            for (int j = 0; j < featureOrder.size(); j++) {
                String feature = featureOrder.get(j);
                Double value = ex.getFeatures().get(feature);
                
                if (value == null) {
                    // Impute missing values with mean
                    value = featureMeans.getOrDefault(feature, 0.0);
                }
                
                // Normalize: (x - mean) / std
                double mean = featureMeans.getOrDefault(feature, 0.0);
                double std = featureStds.getOrDefault(feature, 1.0);
                matrix[i][j] = (value - mean) / std;
            }
        }
        
        return matrix;
    }
    
    /**
     * Predict student performance based on features
     * @deprecated Use PythonDssClient.predict() instead
     */
    @Deprecated
    public double predict(Map<String, Double> features) {
        if (!isTrained || regressionModel == null) {
            logger.warn("Model not trained for subject {}, using fallback prediction", subjectCode);
            return fallbackPrediction(features);
        }
        
        try {
            // Prepare feature vector with normalization
            double[] featureVector = new double[featureOrder.size()];
            
            for (int i = 0; i < featureOrder.size(); i++) {
                String feature = featureOrder.get(i);
                Double value = features.get(feature);
                
                if (value == null) {
                    // Impute missing values with mean
                    value = featureMeans.getOrDefault(feature, 0.0);
                }
                
                // Normalize: (x - mean) / std
                double mean = featureMeans.getOrDefault(feature, 0.0);
                double std = featureStds.getOrDefault(feature, 1.0);
                featureVector[i] = (value - mean) / std;
            }
            
            // Predict: intercept + sum(weight * normalized_feature)
            double prediction = intercept;
            for (int i = 0; i < featureOrder.size(); i++) {
                String feature = featureOrder.get(i);
                Double weight = featureWeights.get(feature);
                if (weight != null) {
                    prediction += weight * featureVector[i];
                }
            }
            
            // Clamp to 0-100 range
            double finalPrediction = Math.max(0.0, Math.min(100.0, prediction));
            
            logger.debug("Prediction for subject {}: raw={}, clamped={}", 
                subjectCode, String.format("%.2f", prediction), String.format("%.2f", finalPrediction));
            
            return finalPrediction;
            
        } catch (Exception e) {
            logger.error("Error making prediction, using fallback", e);
            return fallbackPrediction(features);
        }
    }
    
    /**
     * Calculate R2 score
     */
    private double calculateR2(double[][] X, double[] y) {
        if (X.length == 0 || !isTrained) return 0.0;
        
        try {
            double[] predictions = new double[y.length];
            for (int i = 0; i < y.length; i++) {
                // Create feature map for this sample
                Map<String, Double> sampleFeatures = new HashMap<>();
                for (int j = 0; j < featureOrder.size(); j++) {
                    // Denormalize for prediction (but predict expects normalized)
                    // Actually, we need to use the normalized values directly
                    double normalizedValue = X[i][j];
                    // We'll predict using the normalized values
                    sampleFeatures.put(featureOrder.get(j), normalizedValue);
                }
                
                // Predict using normalized features
                double pred = intercept;
                for (int j = 0; j < featureOrder.size(); j++) {
                    String feature = featureOrder.get(j);
                    Double weight = featureWeights.get(feature);
                    if (weight != null) {
                        pred += weight * X[i][j];
                    }
                }
                predictions[i] = pred;
            }
            
            double meanY = Arrays.stream(y).average().orElse(0.0);
            double ssRes = IntStream.range(0, y.length)
                .mapToDouble(i -> Math.pow(y[i] - predictions[i], 2))
                .sum();
            double ssTot = Arrays.stream(y)
                .map(yi -> Math.pow(yi - meanY, 2))
                .sum();
            
            if (ssTot == 0) return 0.0;
            return 1.0 - (ssRes / ssTot);
            
        } catch (Exception e) {
            logger.error("Error calculating R2", e);
            return 0.0;
        }
    }
    
    /**
     * Calculate RMSE (Root Mean Squared Error)
     */
    private double calculateRMSE(double[][] X, double[] y) {
        if (X.length == 0 || !isTrained) return 0.0;
        
        try {
            double[] predictions = new double[y.length];
            for (int i = 0; i < y.length; i++) {
                double pred = intercept;
                for (int j = 0; j < featureOrder.size(); j++) {
                    String feature = featureOrder.get(j);
                    Double weight = featureWeights.get(feature);
                    if (weight != null) {
                        pred += weight * X[i][j];
                    }
                }
                predictions[i] = pred;
            }
            
            double mse = IntStream.range(0, y.length)
                .mapToDouble(i -> Math.pow(y[i] - predictions[i], 2))
                .average()
                .orElse(0.0);
            
            return Math.sqrt(mse);
            
        } catch (Exception e) {
            logger.error("Error calculating RMSE", e);
            return 0.0;
        }
    }
    
    /**
     * Calculate confidence score based on feature availability and model quality
     */
    public double getConfidence(Map<String, Double> features) {
        if (!isTrained) return 0.65;
        
        // Base confidence on test R2
        double testR2 = trainingMetrics.getOrDefault("test_r2", 0.0);
        double baseConfidence = Math.max(0.5, Math.min(0.95, 0.5 + testR2 * 0.45));
        
        // Adjust based on feature availability
        long availableFeatures = featureOrder.stream()
            .filter(features::containsKey)
            .filter(f -> features.get(f) != null)
            .count();
        
        long totalFeatures = featureOrder.size();
        
        if (totalFeatures == 0) return baseConfidence;
        
        double featureCoverage = (double) availableFeatures / totalFeatures;
        double coverageAdjustment = (featureCoverage - 0.8) * 0.2; // Penalize if < 80% features available
        
        return Math.max(0.5, Math.min(0.95, baseConfidence + coverageAdjustment));
    }
    
    /**
     * Get feature importance map
     */
    public Map<String, Double> getFeatureImportance() {
        return new HashMap<>(featureImportance);
    }
    
    /**
     * Fallback prediction when model not trained
     */
    private double fallbackPrediction(Map<String, Double> features) {
        logger.info("Using fallback prediction. Features: {}", features);
        
        // Try to get overall average
        double baseScore = features.getOrDefault("overallAverage", 70.0);
        
        // Apply adjustments
        double adjustments = 0.0;
        
        // Exam score adjustment
        Double examScore = features.get("averageExamScore");
        if (examScore != null && examScore > 0) {
            double examAdj = (examScore - baseScore) * 0.2;
            adjustments += examAdj;
        }
        
        // Homework score adjustment
        Double homeworkScore = features.get("averageHomeworkScore");
        if (homeworkScore != null && homeworkScore > 0) {
            double hwAdj = (homeworkScore - baseScore) * 0.15;
            adjustments += hwAdj;
        }
        
        // Attendance adjustment
        Double attendance = features.get("overallAttendanceRate");
        if (attendance != null) {
            if (attendance > 90) {
                adjustments += 2.0;
            } else if (attendance < 75) {
                adjustments -= 3.0;
            }
        }
        
        // Class participation adjustment
        Double participation = features.get("averageClassParticipation");
        if (participation != null) {
            if (participation > 8) {
                adjustments += 1.5;
            } else if (participation < 5) {
                adjustments -= 2.0;
            }
        }
        
        double finalScore = Math.max(0.0, Math.min(100.0, baseScore + adjustments));
        logger.info("Fallback prediction: base={}, adjustments={}, final={}", 
            String.format("%.2f", baseScore), String.format("%.2f", adjustments), String.format("%.2f", finalScore));
        
        return finalScore;
    }
    
    // Getters
    public String getSubjectCode() { return subjectCode; }
    public String getModelName() { return modelName; }
    public boolean isTrained() { return isTrained; }
    public long getTrainedDate() { return trainedDate; }
    public Map<String, Double> getTrainingMetrics() { return new HashMap<>(trainingMetrics); }
    
    /**
     * Training example data structure
     */
    public static class TrainingExample {
        private final Map<String, Double> features;
        private final double target;
        
        public TrainingExample(Map<String, Double> features, double target) {
            this.features = new HashMap<>(features);
            this.target = target;
        }
        
        public Map<String, Double> getFeatures() { return features; }
        public double getTarget() { return target; }
    }
}

# Technical Report – Student Performance DSS

This report explains the system architecture, key Spring Boot components, Python FastAPI ML service, data flow, and how the code works. It is intended as the “well‑documented source code” deliverable.

---

## 1) System Architecture (High-Level)
- **Spring Boot app (port 8085)**: UI, student management, business logic, calls Python ML.
- **Python FastAPI ML service (port 8000)**: All 5 ML models (prediction, classification, clustering, forecasting, NLP).
- **PostgreSQL**: Shared database for both services.
- **Communication**: Spring uses `RestTemplate` (`PythonDssClient`) to call FastAPI JSON endpoints.
- **UI**: Thymeleaf templates render results and model training controls.

---

## 2) Spring Boot Side (Java)

### 2.1 Controllers
- `controller/PythonMLController.java`
  - **Purpose**: Unified AI Analysis page (`/ml/analyze`) and result rendering.
  - **Flows**:
    - GET `/ml/analyze`: loads subjects, model types, and Python service health (`pythonDssClient.checkServiceHealth()`).
    - POST `/ml/analyze`: routes to the proper handler based on `modelType`:
      - Prediction → `pythonDssClient.predict(...)`
      - Classification → `pythonDssClient.classify(...)`
      - Clustering → `pythonDssClient.cluster(...)`
      - Forecasting → `pythonDssClient.forecast(...)`
      - NLP → `pythonDssClient.analyzeNlp(...)`
    - Training endpoints: POST `/ml/train-prediction`, `/ml/train-classification`, `/ml/train-clustering` delegate to Python.
- `controller/StudentController.java`
  - **Purpose**: Student pages (list, add, profile, performance, prediction view).
  - **ML integration**:
    - Profile view: clustering info + NLP sentiment are fetched and shown.
    - Performance page: per-subject classification risks, assessments, performance table.
    - Prediction page: combines prediction, classification, forecasting; handles “model not trained” gracefully.

### 2.2 Service Layer
- `service/PythonDssClient.java`
  - **Purpose**: Typed HTTP client to FastAPI.
  - **Key methods**:
    - `predict`, `classify`, `cluster`, `forecast`, `analyzeNlp`
    - Training: `trainPrediction`, `trainClassification`, `trainClustering`
    - Health: `checkServiceHealth()` (calls `/docs`)
  - **Error handling**:
    - Converts HTTP errors to `PythonServiceException`; detects untrained models (`ModelNotTrainedException`) on 404/detail text.
    - Timeouts configurable via `application.properties` (`python.ml.service.timeout.*`).
  - **Serialization**: Uses DTOs (`PythonPredictRequest/Response`, etc.) for strict typing.
- `service/StudentService.java`
  - **Purpose**: Orchestrates student data + ML calls.
  - Wraps Python ML responses into domain objects (e.g., `PerformancePrediction`).
  - Provides helper methods for clustering descriptions, classification for all subjects, forecasting, NLP.
  - Gracefully handles untrained models (returns null/flags so UI can show “train model” prompts).

### 2.3 DTOs (Java)
- Located in `dto/` (e.g., `PythonPredictResponse`, `PythonClassificationResponse`, `PythonForecastItem`, etc.).
- Mirror the FastAPI schemas for type-safe JSON mapping.

### 2.4 Templates (Thymeleaf)
- `templates/ml/analyze.html`: Unified AI Analysis page with service status and training buttons.
- `templates/ml/analyze-result.html`: Displays results per model type.
- `templates/students/view.html`: Student profile with clustering + NLP cards.
- `templates/students/performance.html`: Per-subject classifications and performance table.
- `templates/students/prediction.html`: Prediction + classification + forecasting with model-not-trained guard.
- `templates/layout.html`: Navigation (AI Analysis only; ML Service link removed/redirects).

---

## 3) Python FastAPI ML Service

### 3.1 FastAPI Entrypoint
- `ml-service/app/main.py`
  - Endpoints:
    - POST `/train-prediction` → trains per-subject regression models.
    - POST `/predict` → returns `predicted_percentage`, `predicted_grade`, `recommendations`.
    - POST `/train-classification` → trains per-subject classifiers.
    - POST `/classify` → returns `prob_pass`, `prob_fail`, `risk_level`.
    - POST `/train-clustering` → trains k-means clustering.
    - POST `/cluster` → returns `cluster_id`.
    - POST `/forecast` → future semesters (list of `{semester, predicted_percentage, predicted_grade}`).
    - POST `/nlp-analyze` → sentiment label/score, feedback count, sample feedbacks.
  - Uses Pydantic models to strictly define request/response payloads.
  - Raises `HTTPException` with clear status codes (404 for untrained/missing models, 400 for bad input).

### 3.2 ML Logic
- `ml-service/app/ml_models.py`
  - **Pipelines**:
    - Prediction: `RandomForestRegressor` with `ColumnTransformer` (numeric + categorical), median/mode imputers.
    - Classification: `RandomForestClassifier` with similar preprocessing.
    - Clustering: `KMeans` on normalized numeric academic/behavioral features.
    - NLP: VADER sentiment (`nltk.sentiment.SentimentIntensityAnalyzer`).
    - Forecasting: Time-series helper (`forecast_student_subject_performance`) using historical assessments (implementation in this file).
  - **Training data**:
    - SQL source: `ml-service/sql/training_dataset.sql`; models saved to `ml-service/models/subject_{id}.joblib`, clustering model `students_cluster.joblib`.
    - `train_all_subject_models` groups by `subject_id` and trains per-subject regressors; skips if not enough samples.
  - **Feature engineering**:
    - Student-level features from `Student_Features` (study time, attendance, homework timeliness, participation, mental/physical metrics, etc.).
    - Subject-specific aggregates from `Student_Assessments` (avg scores, quiz/exam averages, submission rate, assessment count).
    - Enrollment check before building feature row; raises `ValueError` if not enrolled.

### 3.3 Data Access
- `ml-service/app/db.py`
  - `fetch_dataframe(query)` and `fetch_one_dict(query, params)` using psycopg2 with `RealDictCursor`.
  - Context-managed connections; errors wrap with query context.
- `ml-service/app/config.py`
  - Environment-driven DB settings (`DB_HOST`, `DB_PORT`, `DB_NAME`, `DB_USER`, `DB_PASSWORD`), models dir.

### 3.4 Error Semantics (FastAPI)
- 404: Model file missing/untrained.
- 400: Bad input (e.g., student not enrolled, missing features).
- 500: Training/processing errors.
Spring detects 404 + detail and surfaces “model not trained” messages; other errors show friendly UI alerts.

---

## 4) End-to-End Flow (Example: Prediction)
1. User opens `/ml/analyze`, selects **Prediction**, enters Student ID + Subject, submits.
2. `PythonMLController` routes to `handlePrediction` → calls `pythonDssClient.predict(...)`.
3. `PythonDssClient` POSTs to FastAPI `/predict` with `{student_id, subject_id}`.
4. FastAPI loads model file, builds feature row from DB, predicts percentage/grade, returns JSON.
5. Spring maps JSON to `PythonPredictResponse`, renders `ml/analyze-result.html` with results and recommendations.

Other models follow the same pattern with their respective endpoints and DTOs.

---

## 5) Model Training Flows
- Trigger from UI (`/ml/analyze` buttons) or direct POST:
  - `/ml/train-prediction`
  - `/ml/train-classification`
  - `/ml/train-clustering`
- FastAPI trains and stores models under `ml-service/models/`.
- Spring surfaces success/error via flash messages; untrained models show a “train model” prompt in UI.

---

## 6) Configuration References
- **Spring**: `src/main/resources/application.properties`
  - `python.ml.service.url=http://localhost:8000`
  - `python.ml.service.timeout.connect=5000`
  - `python.ml.service.timeout.read=10000`
  - DB config, JPA, Thymeleaf cache, logging.
- **Python**: `ml-service/app/config.py` or environment variables for DB and models directory.
- **Docs**: FastAPI Swagger at `http://localhost:8000/docs`.

---

## 7) Error Handling & Resilience
- Timeouts on all Python calls (connect/read).
- Distinguishes “model not trained” (404) from other failures; UI renders fallback messages.
- Student pages do not block if ML calls fail; they continue rendering with partial data.
- Validation: Student ID required; subject required for prediction/classification/forecasting; enrollment enforced in Python.

---

## 8) How to Extend
- **New ML endpoint**: add FastAPI route + Pydantic models → add method in `PythonDssClient` → expose via `PythonMLController` → render in a template.
- **New features**: extend `NUMERIC_COLS/CATEGORICAL_COLS` and ensure training SQL provides them.
- **New UI cards**: update relevant Thymeleaf templates; add null checks to avoid SpEL errors.

---

## 9) Quick File Map (Key Artifacts)
- **Spring Boot**
  - Controllers: `controller/PythonMLController.java`, `controller/StudentController.java`
  - Services: `service/PythonDssClient.java`, `service/StudentService.java`
  - DTOs: `dto/PythonPredictResponse.java`, `dto/PythonClassificationResponse.java`, `dto/PythonForecastResponse.java`, `dto/PythonNlpResponse.java`, etc.
  - Templates: `templates/ml/analyze.html`, `templates/ml/analyze-result.html`, `templates/students/view.html`, `templates/students/performance.html`, `templates/students/prediction.html`
- **Python ML Service**
  - Entrypoint: `ml-service/app/main.py`
  - ML logic: `ml-service/app/ml_models.py`
  - DB/config: `ml-service/app/db.py`, `ml-service/app/config.py`
  - Training SQL: `ml-service/sql/training_dataset.sql`
  - Models output: `ml-service/models/*.joblib`

---

## 10) Validation & Submission Checklist
- Spring Boot runs on 8085; FastAPI on 8000; DB reachable.
- `./mvnw clean verify` passes.
- `pip install -r ml-service/requirements.txt` done; `nltk` VADER downloaded.
- FastAPI docs reachable at `http://localhost:8000/docs`.
- UI pages load without SpEL or nesting errors; charts render.
- Model training buttons work from `/ml/analyze`; untrained models show guidance.

---

## 11) Notes for Reviewers
- For a fast sanity check, open `/ml/analyze` to see service status and training actions.
- To verify ML paths: run prediction/classification on sample student `S001` with an existing subject ID; ensure models are trained first.
- Logs: Spring (console) and FastAPI (uvicorn) will show errors if models are missing or DB is unreachable.

---

# 12) Key Code Walkthrough (Spring Boot)

## 12.1 Unified AI Analysis Controller

```startLine:endLine:src/main/java/pl/wsb/studentperformancedss/controller/PythonMLController.java
@GetMapping("/analyze")
public String showAnalyzePage(Model model) {
    List<Subject> subjects = subjectRepository.findAll();
    model.addAttribute("subjects", subjects);
    model.addAttribute("modelTypes", getModelTypes());

    // Check service health
    boolean serviceOnline = pythonDssClient.checkServiceHealth();
    model.addAttribute("serviceOnline", serviceOnline);
    model.addAttribute("serviceUrl", pythonDssClient.getServiceUrl());

    return "ml/analyze";
}
```
*Purpose*: Renders the unified AI Analysis page with dropdowns and service status. Health is checked by calling the Python service `/docs` endpoint.

```startLine:endLine:src/main/java/pl/wsb/studentperformancedss/controller/PythonMLController.java
switch (modelType) {
    case "PREDICTION":
        return handlePrediction(studentId, subjectId, subject, model, redirectAttributes);
    case "CLASSIFICATION":
        return handleClassification(studentId, subjectId, subject, model, redirectAttributes);
    case "CLUSTERING":
        return handleClustering(studentId, model, redirectAttributes);
    case "FORECASTING":
        return handleForecasting(studentId, subjectId, nFuture, subject, model, redirectAttributes);
    case "NLP":
        return handleNlp(studentId, model, redirectAttributes);
    default:
        redirectAttributes.addFlashAttribute("errorMessage", "Invalid model type selected.");
        return "redirect:/ml/analyze";
}
```
*Purpose*: Dispatches user requests to the correct ML operation, each handler calling the Python service through `PythonDssClient`.

## 12.2 Python Service HTTP Client

```startLine:endLine:src/main/java/pl/wsb/studentperformancedss/service/PythonDssClient.java
public PythonPredictResponse predict(String studentId, Integer subjectId) throws PythonServiceException {
    try {
        String url = pythonServiceUrl + "/predict";
        PythonPredictRequest request = new PythonPredictRequest(studentId, subjectId);
        HttpEntity<PythonPredictRequest> entity = createJsonEntity(request);
        ResponseEntity<PythonPredictResponse> response =
                restTemplate.exchange(url, HttpMethod.POST, entity, PythonPredictResponse.class);
        return response.getBody();
    } catch (HttpClientErrorException e) {
        if (isModelNotTrainedError(e)) {
            throw new ModelNotTrainedException("Prediction model not trained for this subject. Please train the model first.", e);
        }
        throw new PythonServiceException("Prediction failed: " + extractErrorDetail(e), e);
    } catch (RestClientException e) {
        throw new PythonServiceException("Python service unavailable. Please check if the service is running.", e);
    }
}
```
*Purpose*: Posts to FastAPI `/predict`, maps JSON to DTO, surfaces untrained-model and connectivity errors distinctly.

```startLine:endLine:src/main/java/pl/wsb/studentperformancedss/service/PythonDssClient.java
public boolean checkServiceHealth() {
    try {
        String url = pythonServiceUrl + "/docs";
        ResponseEntity<String> response = restTemplate.exchange(url, HttpMethod.GET, null, String.class);
        return response.getStatusCode().is2xxSuccessful();
    } catch (RestClientException e) {
        return false;
    }
}
```
*Purpose*: Lightweight health probe used by the UI to show ONLINE/OFFLINE status.

## 12.3 Student Controller (Combines ML Outputs)

```startLine:endLine:src/main/java/pl/wsb/studentperformancedss/controller/StudentController.java
@GetMapping("/{studentId}/predict/{subjectCode}")
public String predictPerformance(..., Model model) {
    try {
        PerformancePrediction prediction = studentService.predictPerformance(studentId, subjectCode, semester);
        var classification = studentService.getClassification(studentId, subjectCode);
        var forecasting = studentService.getForecasting(studentId, subjectCode, nFuture);

        model.addAttribute("prediction", prediction);
        model.addAttribute("classification", classification);
        model.addAttribute("forecasting", forecasting);
        model.addAttribute("predictionModelTrained", true);
        model.addAttribute("classificationModelTrained", classification != null);
        model.addAttribute("forecastingModelTrained", forecasting != null);
        return "students/prediction";
    } catch (RuntimeException e) {
        if (e.getMessage() != null && e.getMessage().contains("not trained")) {
            model.addAttribute("predictionModelTrained", false);
            model.addAttribute("modelNotTrainedMessage", e.getMessage());
            var classification = studentService.getClassification(studentId, subjectCode);
            var forecasting = studentService.getForecasting(studentId, subjectCode, nFuture);
            model.addAttribute("classification", classification);
            model.addAttribute("forecasting", forecasting);
            model.addAttribute("classificationModelTrained", classification != null);
            model.addAttribute("forecastingModelTrained", forecasting != null);
            return "students/prediction";
        }
        model.addAttribute("errorMessage", "Prediction failed: " + e.getMessage());
        return "redirect:/students/" + studentId + "/performance";
    }
}
```
*Purpose*: Aggregates prediction, classification, and forecasting in one view; handles “model not trained” gracefully so the page still renders.

## 12.4 Student Service (Clustering with Meaning)

```startLine:endLine:src/main/java/pl/wsb/studentperformancedss/service/StudentService.java
public Map<String, Object> getClusteringWithDescription(String studentId) {
    try {
        PythonClusterResponse clustering = pythonDssClient.cluster(studentId);
        Map<String, Object> result = new HashMap<>();
        result.put("cluster_id", clustering.getCluster_id());
        result.put("cluster_name", getClusterName(clustering.getCluster_id()));
        result.put("cluster_description", getClusterDescription(clustering.getCluster_id()));
        result.put("cluster_characteristics", getClusterCharacteristics(clustering.getCluster_id()));
        return result;
    } catch (PythonDssClient.ModelNotTrainedException e) {
        return null;
    }
}
```
*Purpose*: Wraps raw cluster ID into human-friendly labels, descriptions, and characteristics for the UI.

---

# 13) Key Code Walkthrough (Python FastAPI)

## 13.1 FastAPI Endpoints

```startLine:endLine:ml-service/app/main.py
@app.post("/predict", response_model=PredictResponse)
def predict(req: PredictRequest):
    model = load_subject_model(req.subject_id)  # 404 if not trained
    df_row = build_feature_row(req.student_id, req.subject_id)  # 400 if not enrolled or features missing
    pred = float(model.predict(df_row)[0])
    grade = percentage_to_grade(pred)
    recs = generate_recommendations(df_row.iloc[0], pred)
    return PredictResponse(
        student_id=req.student_id,
        subject_id=req.subject_id,
        predicted_percentage=pred,
        predicted_grade=grade,
        recommendations=recs,
    )
```
*Purpose*: Core prediction path: load model, build features from DB, predict percentage/grade, and return recommendations.

```startLine:endLine:ml-service/app/main.py
@app.post("/classify", response_model=ClassificationResponse)
def classify(req: PredictRequest):
    clf = load_subject_classification_model(req.subject_id)  # 404 if not trained
    df_row = build_feature_row(req.student_id, req.subject_id)
    proba = clf.predict_proba(df_row)[0]  # [fail, pass]
    prob_fail = float(proba[0]); prob_pass = float(proba[1])
    risk = classification_risk_label(prob_fail)
    return ClassificationResponse(
        student_id=req.student_id,
        subject_id=req.subject_id,
        prob_pass=prob_pass,
        prob_fail=prob_fail,
        risk_level=risk,
    )
```
*Purpose*: Pass/fail risk classification with probabilities and risk label.

```startLine:endLine:ml-service/app/main.py
@app.post("/cluster", response_model=ClusterResponse)
def cluster_student(req: ClusterRequest):
    model = load_clustering_model()  # 404 if not trained
    df_row = build_clustering_feature_row(req.student_id)
    cluster_id = int(model.predict(df_row)[0])
    return ClusterResponse(student_id=req.student_id, cluster_id=cluster_id)
```
*Purpose*: Assigns a student to a cluster using k-means model; Spring decorates this with labels/descriptions.

```startLine:endLine:ml-service/app/main.py
@app.post("/forecast", response_model=ForecastResponse)
def forecast(req: ForecastRequest):
    results = forecast_student_subject_performance(req.student_id, req.subject_id, req.n_future)
    items = [
        ForecastItem(
            semester=r["semester"],
            predicted_percentage=r["predicted_percentage"],
            predicted_grade=r["predicted_grade"],
        )
        for r in results
    ]
    return ForecastResponse(student_id=req.student_id, subject_id=req.subject_id, forecasts=items)
```
*Purpose*: Returns a list of future semester predictions.

```startLine:endLine:ml-service/app/main.py
@app.post("/nlp-analyze", response_model=NLPResponse)
def nlp_analyze(req: NLPRequest):
    result = analyze_student_feedback_sentiment(req.student_id)
    return NLPResponse(
        student_id=result["student_id"],
        sentiment_label=result["sentiment_label"],
        sentiment_score=result["avg_compound"],
        feedback_count=result["feedback_count"],
        sample_feedbacks=result["samples"],
    )
```
*Purpose*: Sentiment analysis using VADER; returns label, score, count, and sample texts.

## 13.2 Training (Python)

```startLine:endLine:ml-service/app/ml_models.py
def train_all_subject_models(min_samples: int = 10) -> List[Dict[str, Any]]:
    df = load_training_data()
    grouped = df.groupby("subject_id")
    for group_key in grouped.groups.keys():
        df_sub = grouped.get_group(group_key)
        if len(df_sub) < min_samples:
            continue
        X = df_sub[NUMERIC_COLS + CATEGORICAL_COLS]
        y = df_sub["target_percentage"]
        pipe = create_model_pipeline()
        pipe.fit(X, y)
        model_path = MODELS_DIR / f"subject_{int(subject_id)}.joblib"
        joblib.dump(pipe, model_path)
        models_info.append({"subject_id": int(subject_id), "samples": int(len(df_sub)), "model_path": str(model_path)})
    return models_info
```
*Purpose*: Trains per-subject regression models, skips subjects with too few samples, saves joblib files.

```startLine:endLine:ml-service/app/ml_models.py
def build_feature_row(student_id: str, subject_id: int) -> pd.DataFrame:
    if not is_student_enrolled_in_subject(student_id, subject_id):
        raise ValueError(f"Student {student_id} is not enrolled in subject {subject_id}.")
    features = fetch_one_dict(q_features, (student_id,))
    if features is None:
        raise ValueError(f"No Student_Features found for student_id={student_id}")
    subject_feats = get_subject_specific_features(student_id, subject_id)
    features.update(subject_feats)
    student = fetch_one_dict(q_student, (student_id,))
    features.update(student)
    # fill categorical defaults
    for cat in CATEGORICAL_COLS:
        features.setdefault(cat, "unknown")
    df_row = pd.DataFrame([features])
    return df_row
```
*Purpose*: Builds the single-row DataFrame used for prediction/classification; enforces enrollment and presence of features.

```startLine:endLine:ml-service/app/ml_models.py
def analyze_student_feedback_sentiment(student_id: str) -> dict:
    feedbacks = fetch_feedback(student_id)
    if not feedbacks:
        raise ValueError(f"No feedback found for student {student_id}")
    sia = SentimentIntensityAnalyzer()
    scores = [sia.polarity_scores(fb)["compound"] for fb in feedbacks]
    avg_compound = sum(scores) / len(scores)
    sentiment_label = (
        "positive" if avg_compound > 0.05 else
        "negative" if avg_compound < -0.05 else
        "neutral"
    )
    samples = feedbacks[:5]
    return {
        "student_id": student_id,
        "sentiment_label": sentiment_label,
        "avg_compound": avg_compound,
        "feedback_count": len(feedbacks),
        "samples": samples,
    }
```
*Purpose*: NLP sentiment pipeline using VADER; returns label, score, sample feedbacks; errors if no feedback is found (Spring handles gracefully).

---

# 14) How to Use These Snippets
- Cite these snippets in presentations or the project report to show concrete implementation of the five ML flows, health checks, and error handling.
- Point reviewers to the corresponding files/paths; the snippets are already mapped to files for quick navigation in the codebase.


# 15) Additional Spring Boot Code (DTOs & Responses)

These DTOs mirror FastAPI responses for strict JSON mapping and reduce serialization errors.

```startLine:endLine:src/main/java/pl/wsb/studentperformancedss/dto/PythonPredictResponse.java
public class PythonPredictResponse {
    private String student_id;
    private Integer subject_id;
    private Double predicted_percentage;
    private String predicted_grade;
    private List<String> recommendations;
}
```
*Business/tech*: Carries prediction outputs and recommendations from Python to the UI. Typed fields prevent mismatches.

```startLine:endLine:src/main/java/pl/wsb/studentperformancedss/dto/PythonClassificationResponse.java
public class PythonClassificationResponse {
    private String student_id;
    private Integer subject_id;
    private Double prob_pass;
    private Double prob_fail;
    private String risk_level; // LOW_RISK, MEDIUM_RISK, HIGH_RISK
}
```
*Business*: Drives risk badges on performance pages to flag at-risk students early.

```startLine:endLine:src/main/java/pl/wsb/studentperformancedss/dto/PythonForecastResponse.java
public class PythonForecastResponse {
    private String student_id;
    private Integer subject_id;
    private List<PythonForecastItem> forecasts;
}
```
*Business*: Supports future planning (e.g., advising, workload balancing) using semester forecasts.

```startLine:endLine:src/main/java/pl/wsb/studentperformancedss/dto/PythonClusterResponse.java
public class PythonClusterResponse {
    private String student_id;
    private Integer cluster_id;
}
```
*Business*: Cluster IDs are converted to meaningful labels/descriptions in `StudentService` for counseling/segmentation.

```startLine:endLine:src/main/java/pl/wsb/studentperformancedss/dto/PythonNlpResponse.java
public class PythonNlpResponse {
    private String student_id;
    private String sentiment_label;
    private Double sentiment_score;
    private Integer feedback_count;
    private List<String> sample_feedbacks;
}
```
*Business*: Surfaces student sentiment so advisors can intervene on negative feedback signals.

```startLine:endLine:src/main/java/pl/wsb/studentperformancedss/dto/PythonForecastItem.java
public class PythonForecastItem {
    private String semester;  // "YYYY-S"
    private Double predicted_percentage;
    private String predicted_grade;
}
```
*Business*: Individual forecast items rendered as cards/charts on the prediction page.


# 16) Deeper Python ML Code (Pipelines, Training, Features)

## 16.1 Prediction Training & Features

```startLine:endLine:ml-service/app/ml_models.py
def train_all_subject_models(min_samples: int = 10) -> List[Dict[str, Any]]:
    df = load_training_data()
    grouped = df.groupby("subject_id")
    for group_key in grouped.groups.keys():
        df_sub = grouped.get_group(group_key)
        if len(df_sub) < min_samples:
            continue
        X = df_sub[NUMERIC_COLS + CATEGORICAL_COLS]
        y = df_sub["target_percentage"]
        pipe = create_model_pipeline()  # RF regressor + preprocess
        pipe.fit(X, y)
        model_path = MODELS_DIR / f"subject_{int(subject_id)}.joblib"
        joblib.dump(pipe, model_path)
```
*Tech*: scikit-learn `RandomForestRegressor`, `ColumnTransformer`, `SimpleImputer`, `OneHotEncoder`; `joblib` for persistence.  
*Business*: Trains per-subject regressors; skips subjects with too few samples to avoid weak models.

```startLine:endLine:ml-service/app/ml_models.py
def build_feature_row(student_id: str, subject_id: int) -> pd.DataFrame:
    if not is_student_enrolled_in_subject(student_id, subject_id):
        raise ValueError("Student ... is not enrolled ...")
    features = fetch_one_dict(q_features, (student_id,))
    student = fetch_one_dict(q_student, (student_id,))
    subj = fetch_one_dict(q_subj, (student_id, subject_id)) or {...}
    subj_agg = get_subject_specific_features(student_id, subject_id)
    full = {}; full.update(features); full.update(student); full.update(subj); full.update(subj_agg)
    for col in NUMERIC_COLS + CATEGORICAL_COLS:
        full.setdefault(col, None)
    return pd.DataFrame([full], columns=NUMERIC_COLS + CATEGORICAL_COLS)
```
*Tech*: pandas DataFrame assembly; defensive defaults; enrollment validation.  
*Business*: Ensures only enrolled students are scored; merges holistic (student) + subject-specific signals.

```startLine:endLine:ml-service/app/ml_models.py
def generate_recommendations(row: pd.Series, pred: float) -> List[str]:
    if pred < 60: tips.append("... focus more ...")
    if row["study_time_weekly"] < 5: tips.append("Increase weekly study time ...")
    if attendance low: tips.append("Attend more classes ...")
    if sleep low: tips.append("Sleep >=7h ...")
    ...
    if not tips: tips.append("Your current habits look good ...")
    return tips
```
*Tech*: Rule-based post-processor.  
*Business*: Actionable guidance tied to risk factors to support interventions.

## 16.2 Classification (Pass/Fail Risk)

```startLine:endLine:ml-service/app/ml_models.py
def train_all_subject_classification_models(min_samples: int = 10, pass_threshold: float = 60.0):
    df = load_training_data()
    grouped = df.groupby("subject_id")
    for subject_id, df_sub in grouped:
        if len(df_sub) < min_samples:
            continue
        y = (df_sub["target_percentage"] >= pass_threshold).astype(int)
        if y.nunique() < 2:
            continue
        X = df_sub[NUMERIC_COLS + CATEGORICAL_COLS]
        pipe = create_classifier_pipeline()  # RF classifier + preprocess
        pipe.fit(X, y)
        joblib.dump(pipe, MODELS_DIR / f"subject_{int(subject_id)}_clf.joblib")
```
*Tech*: scikit-learn `RandomForestClassifier`; same preprocessing as regression. Skips imbalanced/no-variance subjects.  
*Business*: Provides early-warning risk flags per subject.

```startLine:endLine:ml-service/app/ml_models.py
def classification_risk_label(prob_fail: float) -> str:
    if prob_fail >= 0.7: return "HIGH_RISK"
    elif prob_fail >= 0.4: return "MEDIUM_RISK"
    else: return "LOW_RISK"
```
*Business*: Simple thresholding to categorize intervention urgency.

## 16.3 Clustering (Behavioral Segmentation)

```startLine:endLine:ml-service/app/ml_models.py
def train_clustering_model(n_clusters: int = 3, min_samples: int = 10) -> Dict[str, Any]:
    df = load_clustering_data()
    if len(df) < min_samples:
        raise ValueError("Not enough samples ...")
    X = df[CLUSTER_NUMERIC_COLS].copy()
    pipe = Pipeline([
        ("imputer", SimpleImputer(strategy="median")),
        ("scaler", StandardScaler()),
        ("model", KMeans(n_clusters=n_clusters, random_state=42, n_init=10)),
    ])
    pipe.fit(X)
    joblib.dump(pipe, MODELS_DIR / "students_cluster.joblib")
```
*Tech*: scikit-learn `KMeans` with scaling + imputation.  
*Business*: Segments students (High performers / Average / At-risk) for targeted support.

```startLine:endLine:ml-service/app/ml_models.py
def build_clustering_feature_row(student_id: str) -> pd.DataFrame:
    q = """
        SELECT sf.overall_average, sf.average_exam_score, ... , sf.online_learning_hours, st.age
        FROM Student_Features sf JOIN Students st ON st.student_id = sf.student_id
        WHERE sf.student_id = %s
        ORDER BY sf.feature_extracted_at DESC LIMIT 1
    """
    row = fetch_one_dict(q, (student_id,))
    if row is None:
        raise ValueError(f"No Student_Features found for student {student_id}")
    for col in CLUSTER_NUMERIC_COLS:
        row.setdefault(col, None)
    return pd.DataFrame([row], columns=CLUSTER_NUMERIC_COLS)
```
*Tech*: Pulls latest features; fills missing to align with clustering pipeline.  
*Business*: Ensures clustering uses up-to-date behavioral signals.

## 16.4 Forecasting & NLP (Highlights)
- **Forecasting** (`forecast_student_subject_performance`, invoked by `/forecast`): Uses historical subject assessments to project future semesters, returning semester-tagged percentages/grades.  
  *Business*: Supports medium-term academic planning and advisor conversations.
- **NLP** (`analyze_student_feedback_sentiment`):
  - *Tech*: NLTK VADER sentiment; aggregates compound scores; labels positive/neutral/negative; returns sample feedbacks.
  - *Business*: Surfaces student satisfaction/concerns for pastoral or academic intervention.

## 16.5 Data Access & Config
- **psycopg2** (`db.py`): Context-managed connections; `RealDictCursor` for dict rows.
- **pandas**: Feature frame construction and grouping for training.
- **joblib**: Model serialization for fast load by FastAPI endpoints.
- **nltk**: `SentimentIntensityAnalyzer` for sentiment scoring.
- **Config** (`config.py`): Environment-driven DB creds and model path; enables deployment flexibility.


# 17) Tech Stack References (What & Why)
- **Spring Boot (Java)**: Web MVC, Thymeleaf server-side rendering, `RestTemplate` for Python calls, Spring Data JPA for DB.
- **FastAPI (Python)**: Typed, fast JSON APIs for ML; automatic docs at `/docs`.
- **scikit-learn**: RandomForest (regression/classification) for robustness and feature handling; KMeans for clustering.
- **pandas**: Data wrangling for training and feature assembly.
- **joblib**: Persist trained models efficiently.
- **nltk / VADER**: Lightweight, domain-agnostic sentiment analysis for student feedback.
- **psycopg2**: Direct, performant PostgreSQL access from Python.
- **Maven**: Build and dependency management on the Java side.
- **Thymeleaf + Chart.js**: UI rendering and charting (not shown in code snippets here).


# 18) Business Perspective (Why This Matters)
- **Early intervention**: Classification and clustering highlight at-risk students for timely support.
- **Personalized guidance**: Prediction + recommendations give student-specific actions (study time, attendance, sleep, submissions).
- **Planning**: Forecasting informs advisors about future semesters; sentiment analysis reveals hidden concerns.
- **Efficiency**: Per-subject models respect subject difficulty patterns; clustering gives macro segments for program-level action.
- **Resilience**: Untrained-model handling and timeouts keep the UI usable even when ML artifacts are missing.




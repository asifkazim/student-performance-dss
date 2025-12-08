package pl.wsb.studentperformancedss.dto;

/**
 * Response DTO for Python /cluster endpoint
 */
public class PythonClusterResponse {
    private String student_id;
    private Integer cluster_id;

    public PythonClusterResponse() {}

    public String getStudent_id() {
        return student_id;
    }

    public void setStudent_id(String student_id) {
        this.student_id = student_id;
    }

    public Integer getCluster_id() {
        return cluster_id;
    }

    public void setCluster_id(Integer cluster_id) {
        this.cluster_id = cluster_id;
    }
}


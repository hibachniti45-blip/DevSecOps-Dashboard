package com.example.devsecops;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "pipelines")
public class Pipeline {

    @Id
    private Long id; // ID venant de GitLab (clé primaire)

    @Column(nullable = false)
    private String ref;

    @Column(nullable = false)
    private String status;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @Column(name = "project_id")
    private Long projectId;

    // ================= CONSTRUCTEURS =================

    public Pipeline() {
    }

    public Pipeline(Long id, String ref, String status, LocalDateTime createdAt, Long projectId) {
        this.id = id;
        this.ref = ref;
        this.status = status;
        this.createdAt = createdAt;
        this.projectId = projectId;
    }

    // ================= GETTERS & SETTERS =================

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getRef() {
        return ref;
    }

    public void setRef(String ref) {
        this.ref = ref;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public Long getProjectId() {
        return projectId;
    }

    public void setProjectId(Long projectId) {
        this.projectId = projectId;
    }

    // ================= TO STRING =================

    @Override
    public String toString() {
        return "Pipeline{" +
                "id=" + id +
                ", ref='" + ref + '\'' +
                ", status='" + status + '\'' +
                ", createdAt=" + createdAt +
                ", projectId=" + projectId +
                '}';
    }
}

package com.teratech.model.platform;

import com.teratech.annotations.Action;
import com.teratech.model.generic.AbstractItem;
import jakarta.persistence.*;

import java.time.LocalDateTime;
import java.util.Objects;

@Action("platformDefaultAction")
@Entity
@Table(name = "adm_install_history")
public class PlatformInstallHistoryModel extends AbstractItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne
    @JoinColumn(name = "step")
    private PlatformInstallStepModel step;
    @ManyToOne
    @JoinColumn(name = "status")
    private PlatformInstallStatusModel status;
    @Column(name = "started_at")
    private LocalDateTime startedAt;
    @Column(name = "completed_at")
    private LocalDateTime completedAt;
    @Column(name = "last_error")
    private String error;

    public PlatformInstallHistoryModel() {
    }

    public Long getId() {
        return id;
    }

    public PlatformInstallHistoryModel setId(Long id) {
        this.id = id;
        return this;
    }

    public PlatformInstallStepModel getStep() {
        return step;
    }

    public PlatformInstallHistoryModel setStep(PlatformInstallStepModel step) {
        this.step = step;
        return this;
    }

    public PlatformInstallStatusModel getStatus() {
        return status;
    }

    public PlatformInstallHistoryModel setStatus(PlatformInstallStatusModel status) {
        this.status = status;
        return this;
    }

    public LocalDateTime getStartedAt() {
        return startedAt;
    }

    public PlatformInstallHistoryModel setStartedAt(LocalDateTime startedAt) {
        this.startedAt = startedAt;
        return this;
    }

    public LocalDateTime getCompletedAt() {
        return completedAt;
    }

    public PlatformInstallHistoryModel setCompletedAt(LocalDateTime completedAt) {
        this.completedAt = completedAt;
        return this;
    }

    public String getError() {
        return error;
    }

    public PlatformInstallHistoryModel setError(String error) {
        this.error = error;
        return this;
    }

    @Override
    public Object getPk() {
        return id;
    }

    @Override
    public void toStringValue() {
        stringValue = Objects.nonNull(id) ? id.toString() : "";
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        PlatformInstallHistoryModel that = (PlatformInstallHistoryModel) o;
        return Objects.equals(step, that.step);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(step);
    }
}

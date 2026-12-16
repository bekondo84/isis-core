package com.teratech.model.platform;

import com.teratech.annotations.Action;
import com.teratech.model.generic.AbstractItem;
import jakarta.persistence.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Action("platformDefaultAction")
@Entity
@Table(name = "adm_install")
public class PlatformInstallModel extends AbstractItem {

    @Id
    private String id;
    @ManyToOne
    @JoinColumn(name = "status")
    private PlatformInstallStatusModel status;
    @Column(name = "started_at")
    private LocalDateTime startedAt;
    @Column(name = "completed_at")
    private LocalDateTime completedAt;
    @Column(name = "last_error")
    private String error;

    @OneToMany(mappedBy = "install")
    private List<PlatformInstallHistoryModel> histories = new ArrayList<>();


    public PlatformInstallModel() {
    }

    public PlatformInstallModel(String id) {
        this.id = id;
    }

    public String getId() {
        return id;
    }

    public PlatformInstallModel setId(String id) {
        this.id = id;
        return this;
    }

    public PlatformInstallStatusModel getStatus() {
        return status;
    }

    public PlatformInstallModel setStatus(PlatformInstallStatusModel status) {
        this.status = status;
        return this;
    }

    public LocalDateTime getStartedAt() {
        return startedAt;
    }

    public PlatformInstallModel setStartedAt(LocalDateTime startedAt) {
        this.startedAt = startedAt;
        return this;
    }

    public LocalDateTime getCompletedAt() {
        return completedAt;
    }

    public PlatformInstallModel setCompletedAt(LocalDateTime completedAt) {
        this.completedAt = completedAt;
        return this;
    }

    public String getError() {
        return error;
    }

    public PlatformInstallModel setError(String error) {
        this.error = error;
        return this;
    }

    public List<PlatformInstallHistoryModel> getHistories() {
        return Collections.unmodifiableList(histories);
    }

    public void setHistories(List<PlatformInstallHistoryModel> histories) {
        this.histories = histories;
    }

    public void addHistory(PlatformInstallHistoryModel history) {
        if (histories.contains(history)) {
            histories.remove(history);
            histories.add(history);
        } else {
            histories.add(history);
        }
    }

    @Override
    public Object getPk() {
        return id;
    }

    @Override
    public void toStringValue() {
         stringValue = id ;
    }
}

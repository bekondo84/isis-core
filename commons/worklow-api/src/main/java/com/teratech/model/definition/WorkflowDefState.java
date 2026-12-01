package com.teratech.model.definition;

import com.teratech.model.generic.AbstractItem;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "adm_wfdef_state")
public class WorkflowDefState extends AbstractItem {
    public static final WorkflowDefState VALID = new WorkflowDefState("VALID");
    public static final WorkflowDefState INVALID = new WorkflowDefState("INVALID");
    public static final WorkflowDefState LOAD = new WorkflowDefState("LOAD");
    public static final WorkflowDefState UNLOAD = new WorkflowDefState("UNLOAD");

    @Id
    protected String code;
    protected String description;

    public WorkflowDefState() {
    }

    public WorkflowDefState(String code) {
        this.code = code;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    @Override
    public Object getPk() {
        return code;
    }

    @Override
    public void toStringValue() {
         stringValue = code;
    }
}

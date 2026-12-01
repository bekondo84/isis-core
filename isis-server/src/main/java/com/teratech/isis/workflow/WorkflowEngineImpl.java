package com.teratech.isis.workflow;

import com.teratech.engine.WorkflowEngine;
import com.teratech.model.AbstractWorkflow;
import com.teratech.model.definition.WorkflowDefModel;
import org.springframework.stereotype.Component;

@Component
public class WorkflowEngineImpl implements WorkflowEngine {

    @Override
    public <T extends AbstractWorkflow> void execute(T workflow, WorkflowDefModel definition) throws Exception {

    }
}

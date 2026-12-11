package com.teratech.actions;

import com.teratech.metadata.ActionContextData;
import com.teratech.model.cms.ActionModel;
import com.teratech.model.cms.ActionType;

public interface ActionService {

    ActionContextData invoke(final ActionModel action, String method, ActionType methodType, final ActionContextData context) throws Exception;

    default String getCurrentTenantId(){
        return null;
    }
}

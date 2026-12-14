package com.teratech.actions;

import com.teratech.metadata.ActionContextData;
import com.teratech.model.cms.ActionModel;
import com.teratech.model.cms.ActionType;
import com.teratech.utils.ApplicationConstans;

public interface ActionService {

    ActionContextData invoke(final ActionModel action, String method, ActionType methodType, final ActionContextData context) throws Exception;

    default String getSessionTenant(ActionContextData context){
        return (String) context.get(ApplicationConstans.Actions.TENANT_HEADER);
    }
}

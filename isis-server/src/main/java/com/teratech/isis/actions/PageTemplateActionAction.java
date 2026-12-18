package com.teratech.isis.actions;

import com.teratech.actions.AbstractAction;
import com.teratech.actions.annotations.Action;
import com.teratech.dao.FlexibleSearch;
import com.teratech.dao.PersistenceManager;
import com.teratech.metadata.ActionContextData;
import com.teratech.model.PluginModel;
import com.teratech.model.cms.PageTemplateActionModel;
import com.teratech.model.cms.PageTemplateId;
import com.teratech.model.cms.PageTemplateModel;
import com.teratech.utils.ApplicationConstans;
import org.pf4j.PluginManager;
import org.springframework.transaction.support.TransactionTemplate;
import tools.jackson.databind.ObjectMapper;

@Action("pageTemplateActionAction")
public class PageTemplateActionAction extends AbstractAction {
    /**
     *
     * @param pluginManager
     * @param flexibleSearch
     * @param persistenceManager
     * @param transactionTemplate
     */
    protected PageTemplateActionAction(PluginManager pluginManager, FlexibleSearch flexibleSearch, PersistenceManager persistenceManager, TransactionTemplate transactionTemplate) {
        super(pluginManager, flexibleSearch, persistenceManager, transactionTemplate);
    }

    @Override
    public ActionContextData getItem(ActionContextData context) throws Exception {
        Object data =  context.get(ApplicationConstans.Actions.DATA);
        ObjectMapper mapper = new ObjectMapper();
        PageTemplateActionModel pageAction = mapper.convertValue(data, PageTemplateActionModel.class);
        PluginModel plugin = mapper.convertValue(context.get(ApplicationConstans.Actions.PLUGIN), PluginModel.class);
        PageTemplateModel page = flexibleSearch.find(new PageTemplateModel(pageAction.getPage().getCode(), plugin));
        context.put(ApplicationConstans.Actions.DATA, flexibleSearch.find(new PageTemplateActionModel(pageAction.getCode(), page)));
        return super.getItem(context);
    }
}

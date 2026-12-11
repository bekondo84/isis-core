package com.teratech.isis.actions;

import com.teratech.actions.AbstractAction;
import com.teratech.actions.annotations.Action;
import com.teratech.dao.FlexibleSearch;
import com.teratech.dao.PersistenceManager;
import com.teratech.isis.converter.UserProfilSelfConvertor;
import com.teratech.isis.converter.UserSelfConvertor;
import com.teratech.metadata.ActionContextData;
import com.teratech.model.security.UserModel;
import com.teratech.utils.ApplicationConstans;
import org.pf4j.PluginManager;
import org.springframework.transaction.support.TransactionTemplate;
import tools.jackson.databind.ObjectMapper;

import static com.teratech.utils.ApplicationConstans.Actions.DATA;

@Action("userAction")
public class UserAction extends AbstractAction
{

    private final UserSelfConvertor convertor ;
    /**
     *
     * @param pluginManager
     * @param flexibleSearch
     * @param persistenceManager
     * @param transactionTemplate
     */
    protected UserAction(PluginManager pluginManager, FlexibleSearch flexibleSearch, PersistenceManager persistenceManager, TransactionTemplate transactionTemplate, UserProfilSelfConvertor convertor, UserSelfConvertor convertor1) {
        super(pluginManager, flexibleSearch, persistenceManager, transactionTemplate);
        this.convertor = convertor1;
    }

    @Override
    public ActionContextData getItem(ActionContextData context) throws Exception {
        final Object object =  context.get(DATA);
        final ObjectMapper mapper = new ObjectMapper();
        //mapper.isEnabled(SerializationFeature.FA)
        UserModel entity = mapper.convertValue(object, UserModel.class);
        //Update the data context with the entity data fetch from database
        context.put(DATA, convertor.convert(flexibleSearch.find((UserModel) entity)));
        return context;
    }

    @Override
    public String getCurrentTenantId() {
        return ApplicationConstans.Actions.SYSTEM_TENANT_ID;
    }
}

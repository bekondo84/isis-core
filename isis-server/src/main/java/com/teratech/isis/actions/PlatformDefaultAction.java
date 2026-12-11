package com.teratech.isis.actions;

import com.teratech.actions.AbstractAction;
import com.teratech.actions.annotations.Action;
import com.teratech.dao.FlexibleSearch;
import com.teratech.dao.PersistenceManager;
import org.pf4j.PluginManager;
import org.springframework.transaction.support.TransactionTemplate;

import static com.teratech.utils.ApplicationConstans.Actions.SYSTEM_TENANT_ID;

@Action("platformDefaultAction")
public class PlatformDefaultAction extends AbstractAction {

    /**
     *
     * @param pluginManager
     * @param flexibleSearch
     * @param persistenceManager
     * @param transactionTemplate
     */
    protected PlatformDefaultAction(PluginManager pluginManager, FlexibleSearch flexibleSearch, PersistenceManager persistenceManager, TransactionTemplate transactionTemplate) {
        super(pluginManager, flexibleSearch, persistenceManager, transactionTemplate);
    }

    @Override
    public String getCurrentTenantId() {
        return SYSTEM_TENANT_ID;
    }
}

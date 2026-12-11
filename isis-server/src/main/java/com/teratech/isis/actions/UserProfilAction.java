package com.teratech.isis.actions;

import com.teratech.actions.AbstractAction;
import com.teratech.actions.annotations.Action;
import com.teratech.actions.annotations.ActionMethod;
import com.teratech.dao.FlexibleSearch;
import com.teratech.dao.PersistenceManager;
import com.teratech.metadata.ActionContextData;
import com.teratech.model.PluginModel;
import com.teratech.model.cms.ActionType;
import com.teratech.model.cms.MenuItemModel;
import com.teratech.model.security.UserProfilModel;
import com.teratech.model.security.UserRigthModel;
import com.teratech.tools.persistence.RestrictionsContainer;
import com.teratech.utils.ApplicationConstans;
import org.pf4j.PluginManager;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.util.CollectionUtils;
import tools.jackson.databind.ObjectMapper;

import java.util.*;

import static com.teratech.utils.ApplicationConstans.*;
import static com.teratech.utils.ApplicationConstans.Actions.DATA;

@Action("userProfilAction")
public class UserProfilAction extends AbstractAction {
    /**
     *
     * @param pluginManager
     * @param flexibleSearch
     * @param persistenceManager
     * @param transactionTemplate
     */
    protected UserProfilAction(PluginManager pluginManager, FlexibleSearch flexibleSearch, PersistenceManager persistenceManager, TransactionTemplate transactionTemplate) {
        super(pluginManager, flexibleSearch, persistenceManager, transactionTemplate);
    }

    @Override
    public ActionContextData getItem(ActionContextData context) throws Exception {
        final Object object =  context.get(DATA);
        final Class clazz = getClassFromContext(context);
        //Convert Json String to instance of clazz
        final ObjectMapper mapper = new ObjectMapper();
        //mapper.isEnabled(SerializationFeature.FA)
        UserProfilModel entity = mapper.convertValue(object, UserProfilModel.class);
        //Update the data context with the entity data fetch from database
        entity = flexibleSearch.find((UserProfilModel) entity);
        if (!CollectionUtils.isEmpty(entity.getUserRigths())) {
            entity.getUserRigths().sort(Comparator.comparing(UserRigthModel::getCode));
        }
        context.put(DATA, entity);
        return context;
    }

    @ActionMethod(value = "handlerMenusRigth", scope = ActionType.POST)
    public ActionContextData handlerMenusRigth (ActionContextData context) throws Exception{
        Object data = context.get(Actions.DATA);

        if (Objects.isNull(data)) {
            throw new Exception("No data provided");
        }
        ObjectMapper mapper = new ObjectMapper();
        PluginModel plugin = mapper.convertValue(data, PluginModel.class);
        RestrictionsContainer container = new RestrictionsContainer();
        container.addEq("plugin.id", plugin.getId());
        container.addEq("plugin.version", plugin.getVersion());
        List<UserRigthModel> menusRigth = new ArrayList<>();

        List<MenuItemModel> menuItems = flexibleSearch.doSearch(MenuItemModel.class, container, new HashMap<>(), new HashSet<>(), 0, -1);
        if (!CollectionUtils.isEmpty(menuItems)) {
            for (MenuItemModel menuItem : menuItems) {
                final UserRigthModel rigth = new UserRigthModel();
                rigth.setCode(menuItem.getCode())
                        .setName(menuItem.getLabel())
                        .setRead(false)
                        .setWrite(false)
                        .setDelete(false);
                menusRigth.add(rigth);
            }
        }
        context.put(Actions.DATA, menusRigth);
        return context;
    }

    @Override
    public String getCurrentTenantId() {
        return ApplicationConstans.Actions.SYSTEM_TENANT_ID;
    }
}

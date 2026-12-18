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
import com.teratech.model.cms.PageTemplateActionModel;
import com.teratech.model.security.UserActionRigthModel;
import com.teratech.model.security.UserProfilModel;
import com.teratech.model.security.UserRigthModel;
import com.teratech.services.I18NService;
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

    private final I18NService i18NService;
    /**
     *
     * @param pluginManager
     * @param flexibleSearch
     * @param persistenceManager
     * @param transactionTemplate
     */
    protected UserProfilAction(PluginManager pluginManager, FlexibleSearch flexibleSearch, PersistenceManager persistenceManager, TransactionTemplate transactionTemplate, I18NService i18NService) {
        super(pluginManager, flexibleSearch, persistenceManager, transactionTemplate);
        this.i18NService = i18NService;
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

    @ActionMethod(value = "handlerActions", scope = ActionType.POST)
    public ActionContextData handlerActions(ActionContextData context) throws Exception {
        Object data = context.get(Actions.DATA);
        Object pluginObj = context.get(Actions.PLUGIN);

        if (Objects.isNull(data)) {
            throw new Exception("No data provided");
        }
        ObjectMapper mapper = new ObjectMapper();
        PluginModel contextPlugin = mapper.convertValue(pluginObj, PluginModel.class);
        PluginModel plugin = mapper.convertValue(data, PluginModel.class);

        RestrictionsContainer container = new RestrictionsContainer();
        container.addEq("page.plugin.id", plugin.getId());
        container.addEq("page.plugin.version", plugin.getVersion());
        List<PageTemplateActionModel> actions = flexibleSearch.doSearch(PageTemplateActionModel.class, container, new HashMap<>(), new HashSet<>(), 0, -1);
        List<UserActionRigthModel>  actionRigths = new ArrayList<>();

        if (!CollectionUtils.isEmpty(actions)) {
            for (PageTemplateActionModel action : actions) {
                UserActionRigthModel  actionRigth = new UserActionRigthModel();
                actionRigth.setCode(action.getCode());
                actionRigth.setName(i18NService.getMessage(contextPlugin.getId(), action.getCode()));
                actionRigth.setAvailable(false);
                actionRigths.add(actionRigth);
            }
        }
        context.put (DATA, actionRigths);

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
                rigth.setCode(menuItem.getCode());
                rigth.setName(menuItem.getLabel());
                rigth.setRead(false)
                        .setWrite(false)
                        .setDelete(false);

                menusRigth.add(rigth);
            }
        }
        context.put(Actions.DATA, menusRigth);
        return context;
    }

}

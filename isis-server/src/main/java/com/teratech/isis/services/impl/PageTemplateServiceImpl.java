package com.teratech.isis.services.impl;

import com.teratech.dao.FlexibleSearch;
import com.teratech.dao.PersistenceManager;
import com.teratech.exceptions.ModelServiceException;
import com.teratech.metadata.ActionData;
import com.teratech.metadata.EditorAreaData;
import com.teratech.metadata.MetaData;
import com.teratech.model.PluginModel;
import com.teratech.model.cms.MetaTypeModel;
import com.teratech.model.cms.PageTemplateActionModel;
import com.teratech.model.cms.PageTemplateModel;
import com.teratech.services.MetaDataService;
import com.teratech.services.PageTemplateService;
import com.teratech.tools.persistence.RestrictionsContainer;
import org.apache.commons.lang.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.util.*;

@Service
public class PageTemplateServiceImpl implements PageTemplateService {

    private final FlexibleSearch flexibleSearch;
    private final MetaDataService metaDataService;
    private final PersistenceManager persistenceManager;
    /**
     *
     * @param flexibleSearch
     */
    public PageTemplateServiceImpl(FlexibleSearch flexibleSearch, MetaDataService metaDataService, PersistenceManager persistenceManager) {
        this.flexibleSearch = flexibleSearch;
        this.metaDataService = metaDataService;
        this.persistenceManager = persistenceManager;
    }


    @Override
    public void createTemplate(MetaTypeModel metaType) throws Exception{

        if (StringUtils.isBlank(metaType.getTemplate()))
            return;
        PageTemplateModel pageTemplate = new PageTemplateModel();
        pageTemplate.setCode(metaType.getCode());
        pageTemplate.setPlugin(metaType.getPlugin());
        pageTemplate.setDescription(metaType.getStringValue());
        persistenceManager.save(pageTemplate);
        //Creation des actions associées
        MetaData metaData = metaDataService.buildMetaDataFrom(metaType);
        //Traitement des actions associées au formulaire Edition
        if (Objects.nonNull(metaData.getEditorarea())
           && Objects.nonNull(metaData.getEditorarea().getActions())
           && !CollectionUtils.isEmpty(metaData.getEditorarea().getActions().getActions())) {
            List<ActionData> actions = metaData.getEditorarea().getActions().getActions();
            createPageTemplateActions(actions, pageTemplate);
        }
        //Actions associées au formulaire List
        if (Objects.nonNull(metaData.getListView())
          && Objects.nonNull(metaData.getListView().getActions())
          &&  !CollectionUtils.isEmpty(metaData.getListView().getActions().getActions())) {
            List<ActionData> actions = metaData.getListView().getActions().getActions();
            createPageTemplateActions(actions, pageTemplate);
        }
        //Actions associées au formulaire des Kaban
        if (Objects.nonNull(metaData.getKabanView())
          &&  !CollectionUtils.isEmpty(metaData.getKabanView().getActions())) {
            createPageTemplateActions(metaData.getKabanView().getActions(), pageTemplate);
        }
    }

    @Override
    public void deleteTemplate(MetaTypeModel metaType) throws Exception {
        final String CLEAN_ACTION = "DELETE FROM PageTemplateActionModel p WHERE  p.page.code = :pageCode AND p.page.plugin.id = :pluginId AND p.page.plugin.version = :pluginVersion";
        final PageTemplateModel pageTemplate = flexibleSearch.find(new PageTemplateModel(metaType.getCode(), metaType.getPlugin()));
        if (Objects.nonNull(pageTemplate)) {
            persistenceManager.executeUpdate(CLEAN_ACTION, Map.of("pageCode", pageTemplate.getCode(), "pluginId", pageTemplate.getPlugin().getId(), "pluginVersion", pageTemplate.getPlugin().getVersion()));
            persistenceManager.delete(pageTemplate);
        }
    }

    @Override
    public void createPluginTemplates(PluginModel plugin) throws Exception {
        List<MetaTypeModel> metatypes = getPluginMetaTypes(plugin);

        if (CollectionUtils.isEmpty(metatypes))
            return;
        for (MetaTypeModel metaType : metatypes) {
            createTemplate(metaType);
        }
    }


    @Override
    public void cleanPluginTemplates(PluginModel plugin) throws Exception {
          List<MetaTypeModel> metatypes = getPluginMetaTypes(plugin);
          if (CollectionUtils.isEmpty(metatypes))
            return;
          for (MetaTypeModel metaType : metatypes) {
              deleteTemplate(metaType);
          }
    }

    /**
     *
     * @param plugin
     * @return
     * @throws IllegalAccessException
     */
    private List<MetaTypeModel> getPluginMetaTypes(PluginModel plugin) throws IllegalAccessException {
        RestrictionsContainer container = new RestrictionsContainer();
        container.addEq("plugin.id", plugin.getId());
        container.addEq("plugin.version", plugin.getVersion());
        List<MetaTypeModel> metatypes = flexibleSearch.doSearch(MetaTypeModel.class, container, new HashMap<>(), new HashSet<>(), 0, -1);
        return metatypes;
    }

    /**
     *
     * @param actions
     * @param pageTemplate
     * @throws ModelServiceException
     * @throws IllegalAccessException
     * @throws NoSuchFieldException
     */
    private void createPageTemplateActions(List<ActionData> actions, PageTemplateModel pageTemplate) throws ModelServiceException, IllegalAccessException, NoSuchFieldException {
        for (ActionData actionData : actions) {
            PageTemplateActionModel pageAction = new PageTemplateActionModel(actionData.getCode(), pageTemplate);
            pageAction.setAction(actionData.getAction())
                    .setType(actionData.getType())
                    .setAskconfirmation(actionData.isAskconfirmation())
                    .setIcon(actionData.getIcon())
                    .setColor(actionData.getColor())
                    .setMethod(actionData.getMethod())
                    .setOperation(actionData.getOpeation())
                    .setPosition(actionData.getPosition())
                    .setTypeCode(actionData.getTypeCode())
                    .setTypeCode(actionData.getTypeCode())
                    .setVisibleWhen(actionData.getVisibleWhen());
            persistenceManager.save(pageAction);
        }
    }
}

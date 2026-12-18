INSERT INTO cms_metatype (code, class_name, concrete, descrip, plugin_id, plugin_version, createdat, template)
VALUES ('Plugin', 'com.teratech.model.PluginModel', true, '', 'backoffice', '1.0.0', now(), 'Plugin.xml')
ON CONFLICT (code, plugin_id, plugin_version) DO NOTHING;
INSERT INTO cms_metatype (code, class_name, concrete, descrip, plugin_id, plugin_version, createdat)
VALUES ('PluginCategory', 'com.teratech.model.PluginCategoryModel', true, '', 'backoffice', '1.0.0', now())
    ON CONFLICT (code, plugin_id, plugin_version) DO NOTHING;;
INSERT INTO cms_metatype (code, class_name, concrete, descrip, plugin_id, plugin_version, createdat)
VALUES ('PluginType', 'com.teratech.model.PluginTypeModel', true, '', 'backoffice', '1.0.0', now())
    ON CONFLICT (code, plugin_id, plugin_version) DO NOTHING;
INSERT INTO cms_metatype (code, class_name, concrete, descrip, plugin_id, plugin_version, createdat)
VALUES ('PluginState', 'com.teratech.model.PluginStateModel', true, '', 'backoffice', '1.0.0', now())
    ON CONFLICT (code, plugin_id, plugin_version) DO NOTHING;
INSERT INTO cms_metatype (code, class_name, concrete, descrip, plugin_id, plugin_version, createdat, template)
VALUES ('PluginDepends', 'com.teratech.model.PluginDependsModel', true, '', 'backoffice', '1.0.0', now(), 'pluginDepends.xml')
    ON CONFLICT (code, plugin_id, plugin_version) DO NOTHING;
INSERT INTO cms_metatype (code, class_name, concrete, descrip, plugin_id, plugin_version, createdat, template)
VALUES ('Business', 'com.teratech.model.security.BusinessModel', true, '', 'backoffice', '1.0.0', now(), 'Business.xml')
    ON CONFLICT (code, plugin_id, plugin_version) DO NOTHING;
INSERT INTO cms_metatype (code, class_name, concrete, descrip, plugin_id, plugin_version, createdat)
VALUES ('BusinessContact', 'com.teratech.model.security.BusinessContactModel', true, '', 'backoffice', '1.0.0', now())
    ON CONFLICT (code, plugin_id, plugin_version) DO NOTHING;
INSERT INTO cms_metatype (code, class_name, concrete, descrip, plugin_id, plugin_version, createdat, template)
VALUES ('User', 'com.teratech.model.security.UserModel', true, '', 'backoffice', '1.0.0', now(), 'User.xml')
    ON CONFLICT (code, plugin_id, plugin_version) DO NOTHING;
INSERT INTO cms_metatype (code, class_name, concrete, descrip, plugin_id, plugin_version, createdat, template)
VALUES ('UserRigth', 'com.teratech.model.security.UserRigthModel', true, '', 'backoffice', '1.0.0', now(), 'UserRigth.xml')
    ON CONFLICT (code, plugin_id, plugin_version) DO NOTHING;
INSERT INTO cms_metatype (code, class_name, concrete, descrip, plugin_id, plugin_version, createdat, template)
VALUES ('UserActionRigth', 'com.teratech.model.security.UserActionRigthModel', true, '', 'backoffice', '1.0.0', now(), 'UserActionRigth.xml')
    ON CONFLICT (code, plugin_id, plugin_version) DO NOTHING;
INSERT INTO cms_metatype (code, class_name, concrete, descrip, plugin_id, plugin_version, createdat, template)
VALUES ('UserProfil', 'com.teratech.model.security.UserProfilModel', true, '', 'backoffice', '1.0.0', now(), 'UserProfil.xml')
    ON CONFLICT (code, plugin_id, plugin_version) DO NOTHING;
INSERT INTO cms_metatype (code, class_name, concrete, descrip, plugin_id, plugin_version, createdat)
VALUES ('BusinessRule', 'com.teratech.model.rules.BusinessRuleModel', true, '', 'backoffice', '1.0.0', now())
    ON CONFLICT (code, plugin_id, plugin_version) DO NOTHING;
INSERT INTO cms_metatype (code, class_name, concrete, descrip, plugin_id, plugin_version, createdat)
VALUES ('Catalog', 'com.teratech.model.media.CatalogModel', true, '', 'backoffice', '1.0.0', now())
    ON CONFLICT (code, plugin_id, plugin_version) DO NOTHING;
INSERT INTO cms_metatype (code, class_name, concrete, descrip, plugin_id, plugin_version, createdat)
VALUES ('Version', 'com.teratech.model.media.VersionModel', true, '', 'backoffice', '1.0.0', now())
    ON CONFLICT (code, plugin_id, plugin_version) DO NOTHING;
INSERT INTO cms_metatype (code, class_name, concrete, descrip, plugin_id, plugin_version, createdat)
VALUES ('CatalogVersion', 'com.teratech.model.media.CatalogVersionModel', true, '', 'backoffice', '1.0.0', now())
    ON CONFLICT (code, plugin_id, plugin_version) DO NOTHING;
INSERT INTO cms_metatype (code, class_name, concrete, descrip, plugin_id, plugin_version, createdat)
VALUES ('CronJob', 'com.teratech.model.jobs.CronJobModel', true, '', 'backoffice', '1.0.0', now())
    ON CONFLICT (code, plugin_id, plugin_version) DO NOTHING;
INSERT INTO cms_metatype (code, class_name, concrete, descrip, plugin_id, plugin_version, createdat)
VALUES ('CronJobHistory', 'com.teratech.model.jobs.CronJobHistoryModel', true, '', 'backoffice', '1.0.0', now())
    ON CONFLICT (code, plugin_id, plugin_version) DO NOTHING;
INSERT INTO cms_metatype (code, class_name, concrete, descrip, plugin_id, plugin_version, createdat)
VALUES ('CronJobResult', 'com.teratech.model.jobs.CronJobResultModel', true, '', 'backoffice', '1.0.0', now())
    ON CONFLICT (code, plugin_id, plugin_version) DO NOTHING;
INSERT INTO cms_metatype (code, class_name, concrete, descrip, plugin_id, plugin_version, createdat)
VALUES ('CronJobState', 'com.teratech.model.jobs.CronJobStateModel', true, '', 'backoffice', '1.0.0', now())
    ON CONFLICT (code, plugin_id, plugin_version) DO NOTHING;
INSERT INTO cms_metatype (code, class_name, concrete, descrip, plugin_id, plugin_version, createdat)
VALUES ('Local', 'com.teratech.model.i18n.LocalModel', true, '', 'backoffice', '1.0.0', now())
    ON CONFLICT (code, plugin_id, plugin_version) DO NOTHING;
INSERT INTO cms_metatype (code, class_name, concrete, descrip, plugin_id, plugin_version, createdat)
VALUES ('Menu', 'com.teratech.model.cms.MenuModel', true, '', 'backoffice', '1.0.0', now())
    ON CONFLICT (code, plugin_id, plugin_version) DO NOTHING;
INSERT INTO cms_metatype (code, class_name, concrete, descrip, plugin_id, plugin_version, createdat)
VALUES ('MenuItem', 'com.teratech.model.cms.MenuItemModel', true, '', 'backoffice', '1.0.0', now())
    ON CONFLICT (code, plugin_id, plugin_version) DO NOTHING;
INSERT INTO cms_metatype (code, class_name, concrete, descrip, plugin_id, plugin_version, createdat)
VALUES ('AbstractMenu', 'com.teratech.model.cms.AbstractMenu', true, '', 'backoffice', '1.0.0', now())
    ON CONFLICT (code, plugin_id, plugin_version) DO NOTHING;
INSERT INTO cms_metatype (code, class_name, concrete, descrip, plugin_id, plugin_version, createdat)
VALUES ('Action', 'com.teratech.model.cms.ActionModel', true, '', 'backoffice', '1.0.0', now())
    ON CONFLICT (code, plugin_id, plugin_version) DO NOTHING;
INSERT INTO cms_metatype (code, class_name, concrete, descrip, plugin_id, plugin_version, createdat)
VALUES ('MetaType', 'com.teratech.model.cms.MetaTypeModel', true, '', 'backoffice', '1.0.0', now())
    ON CONFLICT (code, plugin_id, plugin_version) DO NOTHING;
INSERT INTO cms_metatype (code, class_name, concrete, descrip, plugin_id, plugin_version, createdat)
VALUES ('MetaField', 'com.teratech.model.cms.MetaFieldModel', true, '', 'backoffice', '1.0.0', now())
    ON CONFLICT (code, plugin_id, plugin_version) DO NOTHING;
INSERT INTO cms_metatype (code, class_name, concrete, descrip, plugin_id, plugin_version, createdat, template)
VALUES ('PageTemplate', 'com.teratech.model.cms.PageTemplateModel', true, '', 'backoffice', '1.0.0', now(), 'pageTemplate.xml')
    ON CONFLICT (code, plugin_id, plugin_version) DO NOTHING;
INSERT INTO cms_metatype (code, class_name, concrete, descrip, plugin_id, plugin_version, createdat, template)
VALUES ('PageTemplateAction', 'com.teratech.model.cms.PageTemplateActionModel', true, '', 'backoffice', '1.0.0', now(), 'PageTemplateAction.xml')
    ON CONFLICT (code, plugin_id, plugin_version) DO NOTHING;
INSERT INTO cms_metatype (code, class_name, concrete, descrip, plugin_id, plugin_version, createdat, template)
VALUES ('Settings', 'com.teratech.model.settings.SettingsModel', true, '', 'backoffice', '1.0.0', now(),'Settings.xml')
    ON CONFLICT (code, plugin_id, plugin_version) DO NOTHING;
INSERT INTO cms_metatype (code, class_name, concrete, descrip, plugin_id, plugin_version, createdat)
VALUES ('Media', 'com.teratech.model.media.MediaModel', true, '', 'backoffice', '1.0.0', now())
    ON CONFLICT (code, plugin_id, plugin_version) DO NOTHING;
INSERT INTO cms_metatype (code, class_name, concrete, descrip, plugin_id, plugin_version, createdat)
VALUES ('File', 'com.teratech.model.media.FileModel', true, '', 'backoffice', '1.0.0', now())
    ON CONFLICT (code, plugin_id, plugin_version) DO NOTHING;
INSERT INTO cms_metatype (code, class_name, concrete, descrip, plugin_id, plugin_version, createdat)
VALUES ('Currency', 'com.teratech.model.settings.CurrencyModel', true, '', 'backoffice', '1.0.0', now())
    ON CONFLICT (code, plugin_id, plugin_version) DO NOTHING;
INSERT INTO cms_metatype (code, class_name, concrete, descrip, plugin_id, plugin_version, createdat, template)
VALUES ('Filter', 'com.teratech.model.settings.FilterModel', true, '', 'backoffice', '1.0.0', now(), 'Filter.xml')
    ON CONFLICT (code, plugin_id, plugin_version) DO NOTHING;
INSERT INTO cms_metatype (code, class_name, concrete, descrip, plugin_id, plugin_version, createdat)
VALUES ('Dashboard', 'com.teratech.model.cms.DashboardModel', true, '', 'backoffice', '1.0.0', now())
    ON CONFLICT (code, plugin_id, plugin_version) DO NOTHING;
INSERT INTO cms_metatype (code, class_name, concrete, descrip, plugin_id, plugin_version, createdat, template)
VALUES ('UserUiThemeSpec', 'com.teratech.model.settings.UserUiThemeSpecModel', true, '', 'backoffice', '1.0.0', now(), 'UserUiThemeSpec.xml')
    ON CONFLICT (code, plugin_id, plugin_version) DO NOTHING;
INSERT INTO cms_metatype (code, class_name, concrete, descrip, plugin_id, plugin_version, createdat, template)
VALUES ('GlobalUiThemeSpec', 'com.teratech.model.settings.GlobalUiThemeSpecModel', true, '', 'backoffice', '1.0.0', now(), 'GlobalUiThemeSpec.xml')
    ON CONFLICT (code, plugin_id, plugin_version) DO NOTHING;
INSERT INTO cms_metatype (code, class_name, concrete, descrip, plugin_id, plugin_version, createdat, template)
VALUES ('WorkflowDef', 'com.teratech.model.definition.WorkflowDefModel', true, '', 'backoffice', '1.0.0', now(), 'WorkflowDef.xml')
    ON CONFLICT (code, plugin_id, plugin_version) DO NOTHING;
INSERT INTO cms_metatype (code, class_name, concrete, descrip, plugin_id, plugin_version, createdat, template)
VALUES ('TaskDef', 'com.teratech.model.definition.TaskDefModel', true, '', 'backoffice', '1.0.0', now(), 'TaskDef.xml')
    ON CONFLICT (code, plugin_id, plugin_version) DO NOTHING;
INSERT INTO cms_metatype (code, class_name, concrete, descrip, plugin_id, plugin_version, createdat, template)
VALUES ('SequenceFlowDef', 'com.teratech.model.definition.SequenceFlowDefModel', true, '', 'backoffice', '1.0.0', now(), 'SequenceFlowDef.xml')
    ON CONFLICT (code, plugin_id, plugin_version) DO NOTHING;
INSERT INTO cms_metatype (code, class_name, concrete, descrip, plugin_id, plugin_version, createdat, template)
VALUES ('TaskType', 'com.teratech.model.definition.TaskTypeModel', true, '', 'backoffice', '1.0.0', now(), null)
    ON CONFLICT (code, plugin_id, plugin_version) DO NOTHING;
INSERT INTO cms_metatype (code, class_name, concrete, descrip, plugin_id, plugin_version, createdat, template)
VALUES ('TimerCycle', 'com.teratech.model.definition.TimerCycleModel', true, '', 'backoffice', '1.0.0', now(), null)
    ON CONFLICT (code, plugin_id, plugin_version) DO NOTHING;
INSERT INTO cms_metatype (code, class_name, concrete, descrip, plugin_id, plugin_version, createdat, template)
VALUES ('EventType', 'com.teratech.model.definition.EventTypeModel', true, '', 'backoffice', '1.0.0', now(), null)
    ON CONFLICT (code, plugin_id, plugin_version) DO NOTHING;

---Create the default action
INSERT INTO cms_action (code, descrip, bean, plugin_id, plugin_version, createdat,stringvalue)
VALUES ('defaultAction', 'Action par défaut', 'defaultAction', null, null, NOW(), 'defaultAction');
---PluginAction
INSERT INTO cms_action (code, descrip, bean, plugin_id, plugin_version, createdat,stringvalue)
VALUES ('pluginAction', 'Action permettant effectuer des actions sur un plugin', 'pluginAction', null, null, NOW(), 'pluginAction');
----cronJobAction
INSERT INTO cms_action (code, descrip, bean, plugin_id, plugin_version, createdat,stringvalue)
VALUES ('cronJobAction', 'Action gerant les opérations sur le cronJob', 'cronJobAction', null, null, NOW(), 'cronJobAction');
INSERT INTO cms_action (code, descrip, bean, plugin_id, plugin_version, createdat,stringvalue)
VALUES ('filterAction', 'Action gerant les filtres', 'filterAction', null, null, NOW(), 'filterAction');
INSERT INTO cms_action (code, descrip, bean, plugin_id, plugin_version, createdat,stringvalue)
VALUES ('settingsAction', 'gestion des configurations', 'settingsAction', null, null, NOW(), 'settingsAction');
INSERT INTO cms_action (code, descrip, bean, plugin_id, plugin_version, createdat,stringvalue)
VALUES ('backofficeDashboardAction', 'Gestion du dashboard du backoffice', 'backofficeDashboardAction', null, null, NOW(), 'backofficeDashboardAction');
INSERT INTO cms_action (code, descrip, bean, plugin_id, plugin_version, createdat,stringvalue)
VALUES ('workflowDefAction', 'Valider le schema du workflow', 'workflowDefAction', null, null, NOW(), 'workflowDefAction');
INSERT INTO cms_action (code, descrip, bean, plugin_id, plugin_version, createdat,stringvalue)
VALUES ('userProfilAction', 'autorisations des utilisateurs sur un module', 'userProfilAction', null, null, NOW(), 'userProfilAction');
INSERT INTO cms_action (code, descrip, bean, plugin_id, plugin_version, createdat,stringvalue)
VALUES ('userAction', 'Action gestion des comptes des utilisateurs', 'userAction', null, null, NOW(), 'userAction');

-------------Plugin Install Status ------------
INSERT INTO adm_install_status (code, description, createdat,stringvalue)
VALUES ('NOT_INSTALLED', 'Non installé', NOW(), 'Non installé');
INSERT INTO adm_install_status (code, description, createdat,stringvalue)
VALUES ('IN_PROGRESS', 'Installation en cours', NOW(), 'Installation en cours');
INSERT INTO adm_install_status (code, description, createdat,stringvalue)
VALUES ('FAILLED', 'Echec installation', NOW(), 'Echec installation');
INSERT INTO adm_install_status (code, description, createdat,stringvalue)
VALUES ('COMPLETED', 'Installation terminée', NOW(), 'Installation terminée');
----Ccron_state
INSERT INTO cron_state (code, description, createdat,stringvalue)
VALUES ('CREATE', 'Nouveau', NOW(), 'Nouveau');
INSERT INTO cron_state (code, description, createdat,stringvalue)
VALUES ('UNKNOWN', 'Inconnu', NOW(), 'Inconnu');
INSERT INTO cron_state (code, description, createdat,stringvalue)
VALUES ('RUNNING', 'En cours', NOW(), 'En cours');
INSERT INTO cron_state (code, description, createdat,stringvalue)
VALUES ('PAUSED', 'En Arrêt', NOW(), 'En arrêt');
INSERT INTO cron_state (code, description, createdat,stringvalue)
VALUES ('ABORTED', 'Interrompu', NOW(), 'Interrompu');
INSERT INTO cron_state (code, description, createdat,stringvalue)
VALUES ('FINISHED', 'Terminé', NOW(), 'Terminé');
------Update cron_result --------
INSERT INTO cron_result (code, description, createdat, stringvalue)
VALUES ('ERROR', 'En erreur', NOW(), 'En Erreur');
INSERT INTO cron_result (code, description, createdat, stringvalue)
VALUES ('FAILURE', 'En échec', NOW(), 'En Echec');
INSERT INTO cron_result (code, description, createdat, stringvalue)
VALUES ('SUCCESS', 'Succès', NOW(), 'Succès');
INSERT INTO cron_result (code, description, createdat, stringvalue)
VALUES ('UNKNOWN', 'Indeterminé', NOW(), 'Indeterminé');
----Update adm_plugin_category --------------
INSERT INTO adm_plugin_category (code, title, createdat, stringvalue)
VALUES ('system', 'Systèmes', NOW(), 'Systèmes');
INSERT INTO adm_plugin_category (code, title, createdat, stringvalue)
VALUES ('sales', 'Ventes', NOW(), 'Ventes');
INSERT INTO adm_plugin_category (code, title, createdat, stringvalue)
VALUES ('purchase', 'Achats', NOW(), 'Achats');
INSERT INTO adm_plugin_category (code, title, createdat, stringvalue)
VALUES ('system', 'Administration', NOW(), 'Administration');
INSERT INTO adm_plugin_category (code, title, createdat, stringvalue)
VALUES ('operations', 'Opérations & Logistique', NOW(), 'Opérations & Logistique');
INSERT INTO adm_plugin_category (code, title, createdat, stringvalue)
VALUES ('finance', 'Finances & Factures', NOW(), 'Finances & Factures');
INSERT INTO adm_plugin_category (code, title, createdat, stringvalue)
VALUES ('human_resources', 'Ressource humaines', NOW(), 'Ressource humaines');
----------TASK Type value -----------
INSERT INTO adm_task_type (code, description, createdat, stringvalue)
VALUES ('STARTEVENT', 'Start event', now(), 'Start event');
INSERT INTO adm_task_type (code, description, createdat, stringvalue)
VALUES ('USERTASK', 'User task', now(), 'User task');
INSERT INTO adm_task_type (code, description, createdat, stringvalue)
VALUES ('SERVICETASK', 'Service task', now(), 'Service task');
INSERT INTO adm_task_type (code, description, createdat, stringvalue)
VALUES ('EXCLUSIVEGATEWAY', 'Exclusive gateway', now(), 'Exclusive gateway');
INSERT INTO adm_task_type (code, description, createdat, stringvalue)
VALUES ('PARALLELGATEWAY', 'Parallel gateway', now(), 'Parallel gateway');
INSERT INTO adm_task_type (code, description, createdat, stringvalue)
VALUES ('TIMEREVENT', 'Timer event', now(), 'Timer event');
INSERT INTO adm_task_type (code, description, createdat, stringvalue)
VALUES ('INTERMEDIATECATCHEVENT', 'Intermediate catch event', now(), 'Intermediate catch event');
INSERT INTO adm_task_type (code, description, createdat, stringvalue)
VALUES ('BOUNDARYEVENT', 'Boundary event', now(), 'Boundary event');
INSERT INTO adm_task_type (code, description, createdat, stringvalue)
VALUES ('ENDEVENT', 'End event', now(), 'End event');
--------------TimerCycle ----------------
INSERT INTO adm_timer_cycle (code, description, createdat, stringvalue)
VALUES ('DATE', 'Date', now(), 'Date');
INSERT INTO adm_timer_cycle (code, description, createdat, stringvalue)
VALUES ('DURATION', 'Duration', now(), 'Duration');
INSERT INTO adm_timer_cycle (code, description, createdat, stringvalue)
VALUES ('CYCLE', 'Cycle', now(), 'Cycle');
--------------Event type ----------------
INSERT INTO adm_event_type (code, description, createdat, stringvalue)
VALUES ('TIMEEVENT', 'Time event', now(), 'Time event');
INSERT INTO adm_event_type (code, description, createdat, stringvalue)
VALUES ('MESSAGEEVENT', 'Message event', now(), 'Message event');
INSERT INTO adm_event_type (code, description, createdat, stringvalue)
VALUES ('SIGNALVENT', 'Signal event', now(), 'Signal event');
-------------adm_plugin_state ----------------
INSERT INTO adm_plugin_state (code, description, createdat, stringvalue)
VALUES ('AVAILABLE', 'Disponible', now(), 'Disponible');
INSERT INTO adm_plugin_state (code, description, createdat, stringvalue)
VALUES ('UNINSTALL', 'Non installé', now(), 'Non installé');
INSERT INTO adm_plugin_state (code, description, createdat, stringvalue)
VALUES ('INSTALL', 'Installé', now(), 'Installé');
-----------Plugin Type ------------------------
INSERT INTO adm_plugin_type (code, description, createdat, stringvalue)
VALUES ('ADDON', 'Extension', now(), 'Extension');
INSERT INTO adm_plugin_type (code, description, createdat, stringvalue)
VALUES ('LIBRARY', 'Bibliothèque logicielle', now(), 'Bibliothèque logicielle');
INSERT INTO adm_plugin_type (code, description, createdat, stringvalue)
VALUES ('WEBAPP', 'Application web', now(), 'Application web');
-------------------Workflow definition status -----
INSERT INTO adm_wfdef_state (code, description, createdAt, stringvalue)
VALUES ('INVALID', 'Validation échouée', now(), 'Validation échouée');
INSERT INTO adm_wfdef_state (code, description, createdAt, stringvalue)
VALUES ('VALID', 'Validé', now(), 'Validé');
INSERT INTO adm_wfdef_state (code, description, createdAt, stringvalue)
VALUES ('LOAD', 'Chargé', now(), 'Chargé');
INSERT INTO adm_wfdef_state (code, description, createdAt, stringvalue)
VALUES ('UNLOAD', 'Non Chargé', now(), 'Non Chargé');
------Settings-------------
INSERT INTO adm_settings (key, value, name, type, createdat, stringvalue)
VALUES ('PAGE_SIZE', '10', 'Pagination: taille des pages', '1', NOW(), 'PAGE_SIZE');
-- Fake Module
INSERT INTO public.adm_plugin(
	id, version, name, icon, color, sequence, autoinstall, summary, description, category, email, website, phone, install, instaldate, createdat, lastmodif)
	VALUES ('crm','1.0.0', 'CRM', 'Briefcase', '#10b981', 10, false, 'Suivi des pistes, opportunités et prévisions de ventes.', 'Suivi des pistes, opportunités et prévisions de ventes.', 'sales', 'teratech@gmmail.com', 'www.teratech.cm', null, true, now(), now (), null);
INSERT INTO public.adm_plugin(
	id, version, name, icon, color, sequence, autoinstall, summary, description, category, email, website, phone, install, instaldate, createdat, lastmodif)
	VALUES ('sales','1.0.0', 'Ventes', 'ShoppingCart', '#2563eb', 10, false, 'Création de devis, factures proforma et contrats clients.', 'Création de devis, factures proforma et contrats clients.', 'sales', 'teratech@gmmail.com', 'www.teratech.cm', null, true, now(), now (), null);
INSERT INTO public.adm_plugin(
	id, version, name, icon, color, sequence, autoinstall, summary, description, category, email, website, phone, install, instaldate, createdat, lastmodif)
	VALUES ('inventory','1.0.0', 'Inventaire', 'Package', '#f59e0b', 10, false, 'Gestion des stocks en double entrée et traçabilité.', 'Gestion des stocks en double entrée et traçabilité.', 'operations', 'teratech@gmmail.com', 'www.teratech.cm', null, true, now(), now (), null);
INSERT INTO public.adm_plugin(
	id, version, name, icon, color, sequence, autoinstall, summary, description, category, email, website, phone, install, instaldate, createdat, lastmodif)
	VALUES ('accounting','1.0.0', 'Comptabilité', 'BarChart3', '#dc2626', 10, false, 'Suivi bancaire, bilans et rapports financiers automatisés.', 'Suivi bancaire, bilans et rapports financiers automatisés.', 'finance', 'teratech@gmmail.com', 'www.teratech.cm', null, true, now(), now (), null);
INSERT INTO public.adm_plugin(
	id, version, name, icon, color, sequence, autoinstall, summary, description, category, email, website, phone, install, instaldate, createdat, lastmodif)
	VALUES ('hr','1.0.0', 'Employés / RH', 'Users', '#7c3aed', 10, false, 'Gestion des contrats, présences et fiches de paie.', 'Gestion des contrats, présences et fiches de paie.', 'human_resources', 'teratech@gmmail.com', 'www.teratech.cm', null, true, now(), now (), null);
INSERT INTO public.adm_plugin(
	id, version, name, icon, color, sequence, autoinstall, summary, description, category, email, website, phone, install, instaldate, createdat, lastmodif)
	VALUES ('invoicing','1.0.0', 'Facturation', 'FileText', '#06b6d4', 10, false, 'Édition de factures clients et suivi des paiements.', 'Édition de factures clients et suivi des paiements.', 'finance', 'teratech@gmmail.com', 'www.teratech.cm', null, true, now(), now (), null);
INSERT INTO public.adm_plugin(
	id, version, name, icon, color, sequence, autoinstall, summary, description, category, email, website, phone, install, instaldate, createdat, lastmodif)
	VALUES ('purchase','1.0.0', 'Achats', 'Truck', '#ea580c', 10, false, 'Gestion des appels offres et commandes fournisseurs.', 'Gestion des appels offres et commandes fournisseurs.', 'operations', 'teratech@gmmail.com', 'www.teratech.cm', null, true, now(), now (), null);

---------------------MEta type declaration
INSERT INTO cms_metatype (code, class_name, concrete, descrip, plugin_id, plugin_version, createdat, template)
VALUES ('Plugin', 'com.teratech.model.PluginModel', true, '', 'backoffice', '1.0.0', now(), 'Plugin.xml');
INSERT INTO cms_metatype (code, class_name, concrete, descrip, plugin_id, plugin_version, createdat)
VALUES ('PluginCategory', 'com.teratech.model.PluginCategoryModel', true, '', 'backoffice', '1.0.0', now());
INSERT INTO cms_metatype (code, class_name, concrete, descrip, plugin_id, plugin_version, createdat)
VALUES ('PluginType', 'com.teratech.model.PluginTypeModel', true, '', 'backoffice', '1.0.0', now());
INSERT INTO cms_metatype (code, class_name, concrete, descrip, plugin_id, plugin_version, createdat)
VALUES ('PluginState', 'com.teratech.model.PluginStateModel', true, '', 'backoffice', '1.0.0', now());
INSERT INTO cms_metatype (code, class_name, concrete, descrip, plugin_id, plugin_version, createdat, template)
VALUES ('PluginDepends', 'com.teratech.model.PluginDependsModel', true, '', 'backoffice', '1.0.0', now(), 'pluginDepends.xml');
INSERT INTO cms_metatype (code, class_name, concrete, descrip, plugin_id, plugin_version, createdat, template)
VALUES ('Business', 'com.teratech.model.security.BusinessModel', true, '', 'backoffice', '1.0.0', now(), 'Business.xml');
INSERT INTO cms_metatype (code, class_name, concrete, descrip, plugin_id, plugin_version, createdat)
VALUES ('BusinessContact', 'com.teratech.model.security.BusinessContactModel', true, '', 'backoffice', '1.0.0', now());
INSERT INTO cms_metatype (code, class_name, concrete, descrip, plugin_id, plugin_version, createdat, template)
VALUES ('User', 'com.teratech.model.security.UserModel', true, '', 'backoffice', '1.0.0', now(), 'User.xml');
INSERT INTO cms_metatype (code, class_name, concrete, descrip, plugin_id, plugin_version, createdat, template)
VALUES ('UserRigth', 'com.teratech.model.security.UserRigthModel', true, '', 'backoffice', '1.0.0', now(), 'UserRigth.xml');
INSERT INTO cms_metatype (code, class_name, concrete, descrip, plugin_id, plugin_version, createdat, template)
VALUES ('UserProfil', 'com.teratech.model.security.UserProfilModel', true, '', 'backoffice', '1.0.0', now(), 'UserProfil.xml');
INSERT INTO cms_metatype (code, class_name, concrete, descrip, plugin_id, plugin_version, createdat)
VALUES ('BusinessRule', 'com.teratech.model.rules.BusinessRuleModel', true, '', 'backoffice', '1.0.0', now());
INSERT INTO cms_metatype (code, class_name, concrete, descrip, plugin_id, plugin_version, createdat)
VALUES ('Catalog', 'com.teratech.model.media.CatalogModel', true, '', 'backoffice', '1.0.0', now());
INSERT INTO cms_metatype (code, class_name, concrete, descrip, plugin_id, plugin_version, createdat)
VALUES ('Version', 'com.teratech.model.media.VersionModel', true, '', 'backoffice', '1.0.0', now());
INSERT INTO cms_metatype (code, class_name, concrete, descrip, plugin_id, plugin_version, createdat)
VALUES ('CatalogVersion', 'com.teratech.model.media.CatalogVersionModel', true, '', 'backoffice', '1.0.0', now());
INSERT INTO cms_metatype (code, class_name, concrete, descrip, plugin_id, plugin_version, createdat)
VALUES ('CronJob', 'com.teratech.model.jobs.CronJobModel', true, '', 'backoffice', '1.0.0', now());
INSERT INTO cms_metatype (code, class_name, concrete, descrip, plugin_id, plugin_version, createdat)
VALUES ('CronJobHistory', 'com.teratech.model.jobs.CronJobHistoryModel', true, '', 'backoffice', '1.0.0', now());
INSERT INTO cms_metatype (code, class_name, concrete, descrip, plugin_id, plugin_version, createdat)
VALUES ('CronJobResult', 'com.teratech.model.jobs.CronJobResultModel', true, '', 'backoffice', '1.0.0', now());
INSERT INTO cms_metatype (code, class_name, concrete, descrip, plugin_id, plugin_version, createdat)
VALUES ('CronJobState', 'com.teratech.model.jobs.CronJobStateModel', true, '', 'backoffice', '1.0.0', now());
INSERT INTO cms_metatype (code, class_name, concrete, descrip, plugin_id, plugin_version, createdat)
VALUES ('Local', 'com.teratech.model.i18n.LocalModel', true, '', 'backoffice', '1.0.0', now());
INSERT INTO cms_metatype (code, class_name, concrete, descrip, plugin_id, plugin_version, createdat)
VALUES ('Menu', 'com.teratech.model.cms.MenuModel', true, '', 'backoffice', '1.0.0', now());
INSERT INTO cms_metatype (code, class_name, concrete, descrip, plugin_id, plugin_version, createdat)
VALUES ('MenuItem', 'com.teratech.model.cms.MenuItemModel', true, '', 'backoffice', '1.0.0', now());
INSERT INTO cms_metatype (code, class_name, concrete, descrip, plugin_id, plugin_version, createdat)
VALUES ('AbstractMenu', 'com.teratech.model.cms.AbstractMenu', true, '', 'backoffice', '1.0.0', now());
INSERT INTO cms_metatype (code, class_name, concrete, descrip, plugin_id, plugin_version, createdat)
VALUES ('Action', 'com.teratech.model.cms.ActionModel', true, '', 'backoffice', '1.0.0', now());
INSERT INTO cms_metatype (code, class_name, concrete, descrip, plugin_id, plugin_version, createdat)
VALUES ('MetaType', 'com.teratech.model.cms.MetaTypeModel', true, '', 'backoffice', '1.0.0', now());
INSERT INTO cms_metatype (code, class_name, concrete, descrip, plugin_id, plugin_version, createdat)
VALUES ('MetaField', 'com.teratech.model.cms.MetaFieldModel', true, '', 'backoffice', '1.0.0', now());
INSERT INTO cms_metatype (code, class_name, concrete, descrip, plugin_id, plugin_version, createdat)
VALUES ('PageTemplate', 'com.teratech.model.cms.PageTemplateModel', true, '', 'backoffice', '1.0.0', now());
INSERT INTO cms_metatype (code, class_name, concrete, descrip, plugin_id, plugin_version, createdat, template)
VALUES ('Settings', 'com.teratech.model.settings.SettingsModel', true, '', 'backoffice', '1.0.0', now(),'Settings.xml');
INSERT INTO cms_metatype (code, class_name, concrete, descrip, plugin_id, plugin_version, createdat)
VALUES ('Media', 'com.teratech.model.media.MediaModel', true, '', 'backoffice', '1.0.0', now());
INSERT INTO cms_metatype (code, class_name, concrete, descrip, plugin_id, plugin_version, createdat)
VALUES ('File', 'com.teratech.model.media.FileModel', true, '', 'backoffice', '1.0.0', now());
INSERT INTO cms_metatype (code, class_name, concrete, descrip, plugin_id, plugin_version, createdat)
VALUES ('Currency', 'com.teratech.model.settings.CurrencyModel', true, '', 'backoffice', '1.0.0', now());
INSERT INTO cms_metatype (code, class_name, concrete, descrip, plugin_id, plugin_version, createdat)
VALUES ('Filter', 'com.teratech.model.settings.FilterModel', true, '', 'backoffice', '1.0.0', now());
INSERT INTO cms_metatype (code, class_name, concrete, descrip, plugin_id, plugin_version, createdat)
VALUES ('Dashboard', 'com.teratech.model.cms.DashboardModel', true, '', 'backoffice', '1.0.0', now());
INSERT INTO cms_metatype (code, class_name, concrete, descrip, plugin_id, plugin_version, createdat, template)
VALUES ('UserUiThemeSpec', 'com.teratech.model.settings.UserUiThemeSpecModel', true, '', 'backoffice', '1.0.0', now(), 'UserUiThemeSpec.xml');
INSERT INTO cms_metatype (code, class_name, concrete, descrip, plugin_id, plugin_version, createdat, template)
VALUES ('GlobalUiThemeSpec', 'com.teratech.model.settings.GlobalUiThemeSpecModel', true, '', 'backoffice', '1.0.0', now(), 'GlobalUiThemeSpec.xml');
INSERT INTO cms_metatype (code, class_name, concrete, descrip, plugin_id, plugin_version, createdat, template)
VALUES ('WorkflowDef', 'com.teratech.model.definition.WorkflowDefModel', true, '', 'backoffice', '1.0.0', now(), 'WorkflowDef.xml');
INSERT INTO cms_metatype (code, class_name, concrete, descrip, plugin_id, plugin_version, createdat, template)
VALUES ('TaskDef', 'com.teratech.model.definition.TaskDefModel', true, '', 'backoffice', '1.0.0', now(), 'TaskDef.xml');
INSERT INTO cms_metatype (code, class_name, concrete, descrip, plugin_id, plugin_version, createdat, template)
VALUES ('SequenceFlowDef', 'com.teratech.model.definition.SequenceFlowDefModel', true, '', 'backoffice', '1.0.0', now(), 'SequenceFlowDef.xml');
INSERT INTO cms_metatype (code, class_name, concrete, descrip, plugin_id, plugin_version, createdat, template)
VALUES ('TaskType', 'com.teratech.model.definition.TaskTypeModel', true, '', 'backoffice', '1.0.0', now(), null);
INSERT INTO cms_metatype (code, class_name, concrete, descrip, plugin_id, plugin_version, createdat, template)
VALUES ('TimerCycle', 'com.teratech.model.definition.TimerCycleModel', true, '', 'backoffice', '1.0.0', now(), null);
INSERT INTO cms_metatype (code, class_name, concrete, descrip, plugin_id, plugin_version, createdat, template)
VALUES ('EventType', 'com.teratech.model.definition.EventTypeModel', true, '', 'backoffice', '1.0.0', now(), null);
-------------Dashboard entry
INSERT INTO  cms_dashboard (code, descrip, template, plugin_id, plugin_version, stringvalue, createdAt)
VALUES ('backoffice.dashboard', 'Tableau de bord du module admin', 'dashboard.xml', 'backoffice','1.0.0', 'Tableau de bord du module admin', now());

INSERT INTO adm_wf_def (id, name, version, template, plugin_id, version_id, createdAt)
VALUES ('order_process', 'Processus metier de traitement pour une commande', '1.0', 'order_preocess.xml', 'backoffice', '1.0.0', now());
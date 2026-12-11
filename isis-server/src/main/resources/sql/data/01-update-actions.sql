---Create the default action platformDefaultAction
INSERT INTO isis_config.cms_action (code, descrip, bean, plugin_id, plugin_version, createdat,stringvalue)
VALUES ('platformDefaultAction', 'Action par défaut pour le tenant isis_config', 'platformDefaultAction', null, null, NOW(), 'platformDefaultAction');
INSERT INTO isis_config.cms_action (code, descrip, bean, plugin_id, plugin_version, createdat,stringvalue)
VALUES ('defaultAction', 'Action par défaut', 'defaultAction', null, null, NOW(), 'defaultAction');
---PluginAction
INSERT INTO isis_config.cms_action (code, descrip, bean, plugin_id, plugin_version, createdat,stringvalue)
VALUES ('pluginAction', 'Action permettant effectuer des actions sur un plugin', 'pluginAction', null, null, NOW(), 'pluginAction');
----cronJobAction
INSERT INTO isis_config.cms_action (code, descrip, bean, plugin_id, plugin_version, createdat,stringvalue)
VALUES ('cronJobAction', 'Action gerant les opérations sur le cronJob', 'cronJobAction', null, null, NOW(), 'cronJobAction');
INSERT INTO isis_config.cms_action (code, descrip, bean, plugin_id, plugin_version, createdat,stringvalue)
VALUES ('filterAction', 'Action gerant les filtres', 'filterAction', null, null, NOW(), 'filterAction');
INSERT INTO isis_config.cms_action (code, descrip, bean, plugin_id, plugin_version, createdat,stringvalue)
VALUES ('settingsAction', 'gestion des configurations', 'settingsAction', null, null, NOW(), 'settingsAction');
INSERT INTO isis_config.cms_action (code, descrip, bean, plugin_id, plugin_version, createdat,stringvalue)
VALUES ('backofficeDashboardAction', 'Gestion du dashboard du backoffice', 'backofficeDashboardAction', null, null, NOW(), 'backofficeDashboardAction');
INSERT INTO isis_config.cms_action (code, descrip, bean, plugin_id, plugin_version, createdat,stringvalue)
VALUES ('workflowDefAction', 'Valider le schema du workflow', 'workflowDefAction', null, null, NOW(), 'workflowDefAction');
INSERT INTO isis_config.cms_action (code, descrip, bean, plugin_id, plugin_version, createdat,stringvalue)
VALUES ('userProfilAction', 'autorisations des utilisateurs sur un module', 'userProfilAction', null, null, NOW(), 'userProfilAction');
INSERT INTO isis_config.cms_action (code, descrip, bean, plugin_id, plugin_version, createdat,stringvalue)
VALUES ('userAction', 'Action gestion des comptes des utilisateurs', 'userAction', null, null, NOW(), 'userAction');
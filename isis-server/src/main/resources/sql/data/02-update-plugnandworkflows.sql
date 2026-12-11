-------------Plugin Install Status ------------
INSERT INTO isis_config.adm_install_status (code, description, createdat,stringvalue)
VALUES ('NOT_INSTALLED', 'Non installé', NOW(), 'Non installé');
INSERT INTO isis_config.adm_install_status (code, description, createdat,stringvalue)
VALUES ('IN_PROGRESS', 'Installation en cours', NOW(), 'Installation en cours');
INSERT INTO isis_config.adm_install_status (code, description, createdat,stringvalue)
VALUES ('FAILLED', 'Echec installation', NOW(), 'Echec installation');
INSERT INTO isis_config.adm_install_status (code, description, createdat,stringvalue)
VALUES ('COMPLETED', 'Installation terminée', NOW(), 'Installation terminée');
----Ccron_state
INSERT INTO isis_config.cron_state (code, description, createdat,stringvalue)
VALUES ('CREATE', 'Nouveau', NOW(), 'Nouveau');
INSERT INTO isis_config.cron_state (code, description, createdat,stringvalue)
VALUES ('UNKNOWN', 'Inconnu', NOW(), 'Inconnu');
INSERT INTO isis_config.cron_state (code, description, createdat,stringvalue)
VALUES ('RUNNING', 'En cours', NOW(), 'En cours');
INSERT INTO isis_config.cron_state (code, description, createdat,stringvalue)
VALUES ('PAUSED', 'En Arrêt', NOW(), 'En arrêt');
INSERT INTO isis_config.cron_state (code, description, createdat,stringvalue)
VALUES ('ABORTED', 'Interrompu', NOW(), 'Interrompu');
INSERT INTO isis_config.cron_state (code, description, createdat,stringvalue)
VALUES ('FINISHED', 'Terminé', NOW(), 'Terminé');
------Update cron_result --------
INSERT INTO isis_config.cron_result (code, description, createdat, stringvalue)
VALUES ('ERROR', 'En erreur', NOW(), 'En Erreur');
INSERT INTO isis_config.cron_result (code, description, createdat, stringvalue)
VALUES ('FAILURE', 'En échec', NOW(), 'En Echec');
INSERT INTO isis_config.cron_result (code, description, createdat, stringvalue)
VALUES ('SUCCESS', 'Succès', NOW(), 'Succès');
INSERT INTO isis_config.cron_result (code, description, createdat, stringvalue)
VALUES ('UNKNOWN', 'Indeterminé', NOW(), 'Indeterminé');
----Update adm_plugin_category --------------
INSERT INTO isis_config.adm_plugin_category (code, title, createdat, stringvalue)
VALUES ('system', 'Systèmes', NOW(), 'Systèmes');
INSERT INTO isis_config.adm_plugin_category (code, title, createdat, stringvalue)
VALUES ('sales', 'Ventes', NOW(), 'Ventes');
INSERT INTO isis_config.adm_plugin_category (code, title, createdat, stringvalue)
VALUES ('purchase', 'Achats', NOW(), 'Achats');
INSERT INTO isis_config.adm_plugin_category (code, title, createdat, stringvalue)
VALUES ('system', 'Administration', NOW(), 'Administration');
INSERT INTO isis_config.adm_plugin_category (code, title, createdat, stringvalue)
VALUES ('operations', 'Opérations & Logistique', NOW(), 'Opérations & Logistique');
INSERT INTO isis_config.adm_plugin_category (code, title, createdat, stringvalue)
VALUES ('finance', 'Finances & Factures', NOW(), 'Finances & Factures');
INSERT INTO isis_config.adm_plugin_category (code, title, createdat, stringvalue)
VALUES ('human_resources', 'Ressource humaines', NOW(), 'Ressource humaines');
----------TASK Type value -----------
INSERT INTO isis_config.adm_task_type (code, description, createdat, stringvalue)
VALUES ('STARTEVENT', 'Start event', now(), 'Start event');
INSERT INTO isis_config.adm_task_type (code, description, createdat, stringvalue)
VALUES ('USERTASK', 'User task', now(), 'User task');
INSERT INTO isis_config.adm_task_type (code, description, createdat, stringvalue)
VALUES ('SERVICETASK', 'Service task', now(), 'Service task');
INSERT INTO isis_config.adm_task_type (code, description, createdat, stringvalue)
VALUES ('EXCLUSIVEGATEWAY', 'Exclusive gateway', now(), 'Exclusive gateway');
INSERT INTO isis_config.adm_task_type (code, description, createdat, stringvalue)
VALUES ('PARALLELGATEWAY', 'Parallel gateway', now(), 'Parallel gateway');
INSERT INTO isis_config.adm_task_type (code, description, createdat, stringvalue)
VALUES ('TIMEREVENT', 'Timer event', now(), 'Timer event');
INSERT INTO isis_config.adm_task_type (code, description, createdat, stringvalue)
VALUES ('INTERMEDIATECATCHEVENT', 'Intermediate catch event', now(), 'Intermediate catch event');
INSERT INTO isis_config.adm_task_type (code, description, createdat, stringvalue)
VALUES ('BOUNDARYEVENT', 'Boundary event', now(), 'Boundary event');
INSERT INTO isis_config.adm_task_type (code, description, createdat, stringvalue)
VALUES ('ENDEVENT', 'End event', now(), 'End event');
--------------TimerCycle ----------------
INSERT INTO isis_config.adm_timer_cycle (code, description, createdat, stringvalue)
VALUES ('DATE', 'Date', now(), 'Date');
INSERT INTO isis_config.adm_timer_cycle (code, description, createdat, stringvalue)
VALUES ('DURATION', 'Duration', now(), 'Duration');
INSERT INTO isis_config.adm_timer_cycle (code, description, createdat, stringvalue)
VALUES ('CYCLE', 'Cycle', now(), 'Cycle');
--------------Event type ----------------
INSERT INTO isis_config.adm_event_type (code, description, createdat, stringvalue)
VALUES ('TIMEEVENT', 'Time event', now(), 'Time event');
INSERT INTO isis_config.adm_event_type (code, description, createdat, stringvalue)
VALUES ('MESSAGEEVENT', 'Message event', now(), 'Message event');
INSERT INTO isis_config.adm_event_type (code, description, createdat, stringvalue)
VALUES ('SIGNALVENT', 'Signal event', now(), 'Signal event');
-------------adm_plugin_state ----------------
INSERT INTO isis_config.adm_plugin_state (code, description, createdat, stringvalue)
VALUES ('AVAILABLE', 'Disponible', now(), 'Disponible');
INSERT INTO isis_config.adm_plugin_state (code, description, createdat, stringvalue)
VALUES ('UNINSTALL', 'Non installé', now(), 'Non installé');
INSERT INTO isis_config.adm_plugin_state (code, description, createdat, stringvalue)
VALUES ('INSTALL', 'Installé', now(), 'Installé');
-----------Plugin Type ------------------------
INSERT INTO isis_config.adm_plugin_type (code, description, createdat, stringvalue)
VALUES ('ADDON', 'Extension', now(), 'Extension');
INSERT INTO isis_config.adm_plugin_type (code, description, createdat, stringvalue)
VALUES ('LIBRARY', 'Bibliothèque logicielle', now(), 'Bibliothèque logicielle');
INSERT INTO isis_config.adm_plugin_type (code, description, createdat, stringvalue)
VALUES ('WEBAPP', 'Application web', now(), 'Application web');
-------------------Workflow definition status -----
INSERT INTO isis_config.adm_wfdef_state (code, description, createdAt, stringvalue)
VALUES ('INVALID', 'Validation échouée', now(), 'Validation échouée');
INSERT INTO isis_config.adm_wfdef_state (code, description, createdAt, stringvalue)
VALUES ('VALID', 'Validé', now(), 'Validé');
INSERT INTO isis_config.adm_wfdef_state (code, description, createdAt, stringvalue)
VALUES ('LOAD', 'Chargé', now(), 'Chargé');
INSERT INTO isis_config.adm_wfdef_state (code, description, createdAt, stringvalue)
VALUES ('UNLOAD', 'Non Chargé', now(), 'Non Chargé');
------Settings-------------
INSERT INTO isis_config.adm_settings (key, value, name, type, createdat, stringvalue)
VALUES ('PAGE_SIZE', '10', 'Pagination: taille des pages', '1', NOW(), 'PAGE_SIZE');
-------------Dashboard entry
INSERT INTO  isis_config.cms_dashboard (code, descrip, template, plugin_id, plugin_version, stringvalue, createdAt)
VALUES ('backoffice.dashboard', 'Tableau de bord du module admin', 'dashboard.xml', 'backoffice','1.0.0', 'Tableau de bord du module admin', now());

INSERT INTO isis_config.adm_wf_def (id, name, version, template, plugin_id, version_id, createdAt)
VALUES ('order_process', 'Processus metier de traitement pour une commande', '1.0', 'order_preocess.xml', 'backoffice', '1.0.0', now());
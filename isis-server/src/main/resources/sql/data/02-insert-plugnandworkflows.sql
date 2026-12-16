-----Ccron_state
INSERT INTO cron_state (code, description, createdat,stringvalue)
VALUES ('CREATE', 'Nouveau', NOW(), 'Nouveau')
    ON CONFLICT (code) DO NOTHING;
INSERT INTO cron_state (code, description, createdat,stringvalue)
VALUES ('UNKNOWN', 'Inconnu', NOW(), 'Inconnu')
    ON CONFLICT (code) DO NOTHING;
INSERT INTO cron_state (code, description, createdat,stringvalue)
VALUES ('RUNNING', 'En cours', NOW(), 'En cours')
    ON CONFLICT (code) DO NOTHING;
INSERT INTO cron_state (code, description, createdat,stringvalue)
VALUES ('PAUSED', 'En Arrêt', NOW(), 'En arrêt')
    ON CONFLICT (code) DO NOTHING;
INSERT INTO cron_state (code, description, createdat,stringvalue)
VALUES ('ABORTED', 'Interrompu', NOW(), 'Interrompu')
    ON CONFLICT (code) DO NOTHING;
INSERT INTO cron_state (code, description, createdat,stringvalue)
VALUES ('FINISHED', 'Terminé', NOW(), 'Terminé')
    ON CONFLICT (code) DO NOTHING;
------Update cron_result --------
INSERT INTO cron_result (code, description, createdat, stringvalue)
VALUES ('ERROR', 'En erreur', NOW(), 'En Erreur')
    ON CONFLICT (code) DO NOTHING;
INSERT INTO cron_result (code, description, createdat, stringvalue)
VALUES ('FAILURE', 'En échec', NOW(), 'En Echec')
    ON CONFLICT (code) DO NOTHING;
INSERT INTO cron_result (code, description, createdat, stringvalue)
VALUES ('SUCCESS', 'Succès', NOW(), 'Succès')
    ON CONFLICT (code) DO NOTHING;
INSERT INTO cron_result (code, description, createdat, stringvalue)
VALUES ('UNKNOWN', 'Indeterminé', NOW(), 'Indeterminé')
    ON CONFLICT (code) DO NOTHING;
----Update adm_plugin_category --------------
INSERT INTO adm_plugin_category (code, title, createdat, stringvalue)
VALUES ('sales', 'Ventes', NOW(), 'Ventes')
    ON CONFLICT (code) DO NOTHING;
INSERT INTO adm_plugin_category (code, title, createdat, stringvalue)
VALUES ('purchase', 'Achats', NOW(), 'Achats')
    ON CONFLICT (code) DO NOTHING;
INSERT INTO adm_plugin_category (code, title, createdat, stringvalue)
VALUES ('system', 'Administration', NOW(), 'Administration')
    ON CONFLICT (code) DO NOTHING;
INSERT INTO adm_plugin_category (code, title, createdat, stringvalue)
VALUES ('operations', 'Opérations & Logistique', NOW(), 'Opérations & Logistique')
    ON CONFLICT (code) DO NOTHING;
INSERT INTO adm_plugin_category (code, title, createdat, stringvalue)
VALUES ('finance', 'Finances & Factures', NOW(), 'Finances & Factures')
    ON CONFLICT (code) DO NOTHING;
INSERT INTO adm_plugin_category (code, title, createdat, stringvalue)
VALUES ('human_resources', 'Ressource humaines', NOW(), 'Ressource humaines')
    ON CONFLICT (code) DO NOTHING;
----------TASK Type value -----------
INSERT INTO adm_task_type (code, description, createdat, stringvalue)
VALUES ('STARTEVENT', 'Start event', now(), 'Start event')
    ON CONFLICT (code) DO NOTHING;
INSERT INTO adm_task_type (code, description, createdat, stringvalue)
VALUES ('USERTASK', 'User task', now(), 'User task')
    ON CONFLICT (code) DO NOTHING;
INSERT INTO adm_task_type (code, description, createdat, stringvalue)
VALUES ('SERVICETASK', 'Service task', now(), 'Service task')
    ON CONFLICT (code) DO NOTHING;
INSERT INTO adm_task_type (code, description, createdat, stringvalue)
VALUES ('EXCLUSIVEGATEWAY', 'Exclusive gateway', now(), 'Exclusive gateway')
    ON CONFLICT (code) DO NOTHING;
INSERT INTO adm_task_type (code, description, createdat, stringvalue)
VALUES ('PARALLELGATEWAY', 'Parallel gateway', now(), 'Parallel gateway')
    ON CONFLICT (code) DO NOTHING;
INSERT INTO adm_task_type (code, description, createdat, stringvalue)
VALUES ('TIMEREVENT', 'Timer event', now(), 'Timer event')
    ON CONFLICT (code) DO NOTHING;
INSERT INTO adm_task_type (code, description, createdat, stringvalue)
VALUES ('INTERMEDIATECATCHEVENT', 'Intermediate catch event', now(), 'Intermediate catch event')
    ON CONFLICT (code) DO NOTHING;
INSERT INTO adm_task_type (code, description, createdat, stringvalue)
VALUES ('BOUNDARYEVENT', 'Boundary event', now(), 'Boundary event')
    ON CONFLICT (code) DO NOTHING;
INSERT INTO adm_task_type (code, description, createdat, stringvalue)
VALUES ('ENDEVENT', 'End event', now(), 'End event')
    ON CONFLICT (code) DO NOTHING;
--------------TimerCycle ----------------
INSERT INTO adm_timer_cycle (code, description, createdat, stringvalue)
VALUES ('DATE', 'Date', now(), 'Date')
    ON CONFLICT (code) DO NOTHING;
INSERT INTO adm_timer_cycle (code, description, createdat, stringvalue)
VALUES ('DURATION', 'Duration', now(), 'Duration')
    ON CONFLICT (code) DO NOTHING;
INSERT INTO adm_timer_cycle (code, description, createdat, stringvalue)
VALUES ('CYCLE', 'Cycle', now(), 'Cycle')
    ON CONFLICT (code) DO NOTHING;
--------------Event type ----------------
INSERT INTO adm_event_type (code, description, createdat, stringvalue)
VALUES ('TIMEEVENT', 'Time event', now(), 'Time event')
    ON CONFLICT (code) DO NOTHING;
INSERT INTO adm_event_type (code, description, createdat, stringvalue)
VALUES ('MESSAGEEVENT', 'Message event', now(), 'Message event')
    ON CONFLICT (code) DO NOTHING;
INSERT INTO adm_event_type (code, description, createdat, stringvalue)
VALUES ('SIGNALVENT', 'Signal event', now(), 'Signal event')
    ON CONFLICT (code) DO NOTHING;
-------------adm_plugin_state ----------------
INSERT INTO adm_plugin_state (code, description, createdat, stringvalue)
VALUES ('AVAILABLE', 'Disponible', now(), 'Disponible')
    ON CONFLICT (code) DO NOTHING;
INSERT INTO adm_plugin_state (code, description, createdat, stringvalue)
VALUES ('UNINSTALL', 'Non installé', now(), 'Non installé')
    ON CONFLICT (code) DO NOTHING;
INSERT INTO adm_plugin_state (code, description, createdat, stringvalue)
VALUES ('INSTALL', 'Installé', now(), 'Installé')
    ON CONFLICT (code) DO NOTHING;
-----------Plugin Type ------------------------
INSERT INTO adm_plugin_type (code, description, createdat, stringvalue)
VALUES ('ADDON', 'Extension', now(), 'Extension')
    ON CONFLICT (code) DO NOTHING;
INSERT INTO adm_plugin_type (code, description, createdat, stringvalue)
VALUES ('LIBRARY', 'Bibliothèque logicielle', now(), 'Bibliothèque logicielle')
    ON CONFLICT (code) DO NOTHING;
INSERT INTO adm_plugin_type (code, description, createdat, stringvalue)
VALUES ('WEBAPP', 'Application web', now(), 'Application web')
    ON CONFLICT (code) DO NOTHING;
-------------------Workflow definition status -----
INSERT INTO adm_wfdef_state (code, description, createdAt, stringvalue)
VALUES ('INVALID', 'Validation échouée', now(), 'Validation échouée')
    ON CONFLICT (code) DO NOTHING;
INSERT INTO adm_wfdef_state (code, description, createdAt, stringvalue)
VALUES ('VALID', 'Validé', now(), 'Validé')
    ON CONFLICT (code) DO NOTHING;
INSERT INTO adm_wfdef_state (code, description, createdAt, stringvalue)
VALUES ('LOAD', 'Chargé', now(), 'Chargé')
    ON CONFLICT (code) DO NOTHING;
INSERT INTO adm_wfdef_state (code, description, createdAt, stringvalue)
VALUES ('UNLOAD', 'Non Chargé', now(), 'Non Chargé')
    ON CONFLICT (code) DO NOTHING;
------Settings-------------
INSERT INTO adm_settings (key, value, name, type, createdat, stringvalue)
VALUES ('PAGE_SIZE', '10', 'Pagination: taille des pages', '1', NOW(), 'PAGE_SIZE')
    ON CONFLICT (key) DO NOTHING;

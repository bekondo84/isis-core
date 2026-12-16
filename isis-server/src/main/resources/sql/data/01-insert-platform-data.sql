-------------Platform Install Status ------------
INSERT INTO isis_config.adm_install_status (code, description, createdat,stringvalue)
VALUES ('NOT_INSTALLED', 'Non installé', NOW(), 'Non installé')
    ON CONFLICT (code) DO NOTHING;
INSERT INTO isis_config.adm_install_status (code, description, createdat,stringvalue)
VALUES ('IN_PROGRESS', 'Installation en cours', NOW(), 'Installation en cours')
    ON CONFLICT (code) DO NOTHING;
INSERT INTO isis_config.adm_install_status (code, description, createdat,stringvalue)
VALUES ('FAILLED', 'Echec installation', NOW(), 'Echec installation')
    ON CONFLICT (code) DO NOTHING;
INSERT INTO isis_config.adm_install_status (code, description, createdat,stringvalue)
VALUES ('COMPLETED', 'Installation terminée', NOW(), 'Installation terminée')
    ON CONFLICT (code) DO NOTHING;
----------------Platform Install History Step
INSERT INTO isis_config.adm_install_step (code, description, createdAt, stringvalue)
VALUES ('INIT_SCHEME', 'Initialisation de la base de données', now(), 'Initialisation de la base de données')
ON CONFLICT (code) DO NOTHING;
INSERT INTO isis_config.adm_install_step (code, description, createdAt, stringvalue)
VALUES ('SEED_DATA', 'Mise à jour des données de référence', now(), 'Mise à jour des données de référence')
    ON CONFLICT (code) DO NOTHING;
INSERT INTO isis_config.adm_install_step (code, description, createdAt, stringvalue)
VALUES ('CREATE_ORG', 'Création de organisation', now(), 'Création de organisation')
    ON CONFLICT (code) DO NOTHING;
INSERT INTO isis_config.adm_install_step (code, description, createdAt, stringvalue)
VALUES ('CREATE_ADMIN', 'Création du compte administrateur', now(), 'Création du compte administrateur')
    ON CONFLICT (code) DO NOTHING;
INSERT INTO isis_config.adm_install_step (code, description, createdAt, stringvalue)
VALUES ('INSTALL_PLUGIN', 'Installation des plugins backoffice', now(), 'Installation des plugins backoffice')
    ON CONFLICT (code) DO NOTHING;
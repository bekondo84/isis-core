INSERT INTO adm_plugin(
    id, version, name, icon, color, sequence, autoinstall, summary, description, category, state, type, email, website, phone, install, instaldate, createdat, lastmodif)
VALUES ('backoffice','1.0.0', 'Administration de la plateforme', 'MonitorCog', '#10b981', 10, true, 'Sécurité, utilisateurs, sociétés et référentiels de base.', 'Sécurité, utilisateurs, sociétés et référentiels de base.', 'system', 'AVAILABLE', 'ADDON', 'teratech@gmmail.com', 'www.teratech.cm', '(+237) ', true, now(), now (), null)
ON CONFLICT (id, version) DO NOTHING;
-------------Dashboard entry
INSERT INTO  cms_dashboard (code, descrip, template, plugin_id, plugin_version, stringvalue, createdAt)
VALUES ('backoffice.dashboard', 'Tableau de bord du module admin', 'dashboard.xml', 'backoffice','1.0.0', 'Tableau de bord du module admin', now())
    ON CONFLICT (code) DO NOTHING;

INSERT INTO adm_wf_def (id, name, version, template, plugin_id, version_id, createdAt)
VALUES ('order_process', 'Processus metier de traitement pour une commande', '1.0', 'order_process.xml', 'backoffice', '1.0.0', now())
    ON CONFLICT (id) DO NOTHING;
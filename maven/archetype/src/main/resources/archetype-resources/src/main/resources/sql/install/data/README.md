Ce repertoire contient essentiellement les scripts de mise à jour des données:
- Format du nom de fichier : <sequence>_[insert | update | delete]_<sequence>.sql
Exp: 001_insert_metatypes.sql, 100_update_PluginNameAndType.sql, 012_delete_remove_contact.sql

NB: La sequence determine l'ordre d'éxécution des fichiers, aussi il faudra s'assurer que l'ordre garantit le respect des contraintes d'intégrités.

Ce repertoire contient les scripts de mise à jour du schema, il s'agit notament des scripts de création, modification de schema :
- Format de nom du fichier : <sequence>_[create | alter]_<sequence>.sql
 Exp: 001_create_tables.sql, 002_create_sequences.sql, 003_create_constraints.sql,004_create_indexes.sql
001_alter_addColumnNameToPLUGIN.sql

NB: Pour chaque catégorie, la séquence perment de déterminer l'ordre d'execution des scripts.
Et il est egalement important de s'assurer que dans un fichier l'ordre des dépendances dans la creation des scripts est scrupuleusement respecté, au risque d'echec.
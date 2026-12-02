ISIS-MAVEN PLUGIN:
Un plugin maven a été mis en place pour faciliter la mise en place d'un plugin isis
pour executer le plugin veiller pour placer sur le repertoire de votre projet et executer la commande :

mvn archetype:generate -DarchetypeGroupId="com.teratech" -DarchetypeArtifactId="isis-plugin-archetype" -DarchetypeVersion="1.0-SNAPSHOT" -DgroupId="com.teratech.isis.plugins" -DartifactId="mon-plugin" -Dversion="1.0-SNAPSHOT" [-DinteractiveMode=false]
DgroupId: replacer com.teratech.isis.plugins par le package de votre plugin
DartifactId: remplacer mon-plugin par le nom de votre plugin
-Dversion: remplacer 1.0-SNAPSHOT par la version e votre plugin
-Ajouter -DinteractiveMode=false si vous voulez désactiver le mode interactif.

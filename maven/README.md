Dieunedort Bekondo
2 minutes ago

L’archetype maven a été crée avec les paramètres ci-après :

    groupId = com.teratech

    artifactId = isis-plugin-archetype

    version = 1.0.0

L’archetype necessite que l’on précise les clés pluginId et pluginProvider:

    pluginId = nom du plugin sans espace ou tabulation, par défaut mon-plugin sera affiché

    pluginProvider: Fournisseur du plugin par défaut Taratech

exemple :

mvn archetype:generate -DarchetypeGroupId="com.teratech" -DarchetypeArtifactId="isis-plugin-archetype" -DarchetypeVersion="1.0-SNAPSHOT" -DgroupId="com.teratech" -DartifactId="isis-agenda" -Dversion="1.0.0" -DpluginId="isis-agenda" -DpluginProvider="Megatim Group"  -DinteractiveMode=false

Vous pouvez ignorer l’option -DinteractiveMode=false dans ce cas le mode interactif sera activié par défaut

Chaque plugin généré, vous pouvez utiliser la commande maven
mvn clean package -DpackageZip=true
Pour la génération d'une archive déployable
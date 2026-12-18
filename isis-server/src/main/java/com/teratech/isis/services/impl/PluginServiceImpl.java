package com.teratech.isis.services.impl;

import com.teratech.config.TenantContext;
import com.teratech.model.PluginTypeModel;
import com.teratech.beans.PluginCategoryData;
import com.teratech.beans.PluginData;
import com.teratech.dao.PersistenceManager;
import com.teratech.exceptions.ApplicationException;
import com.teratech.exceptions.ModelServiceException;
import com.teratech.dao.FlexibleSearch;
import com.teratech.extensions.PluginExtensionPoint;
import com.teratech.extensions.ServiceExtensionPoint;
import com.teratech.isis.dao.PluginDao;
import com.teratech.isis.popultor.PluginJAXBPopulator;
import com.teratech.isis.popultor.PluginPopulator;
import com.teratech.isis.utils.ZipPackageUtils;
import com.teratech.model.PluginCategoryModel;
import com.teratech.model.PluginModel;
import com.teratech.model.PluginStateModel;
import com.teratech.services.*;
import com.teratech.jaxb.entities.Plugin;
import com.teratech.services.impl.JAXBServiceImpl;
import com.teratech.tools.persistence.RestrictionsContainer;
import com.teratech.utils.ApplicationConstans;
import com.teratech.utils.ApplicationConstans.Plugins;
import io.github.classgraph.ClassGraph;
import io.github.classgraph.ClassInfo;
import io.github.classgraph.ScanResult;
import jakarta.transaction.Transactional;
import jakarta.validation.constraints.NotNull;
import jakarta.xml.bind.JAXBException;
import org.apache.commons.io.FileUtils;
import org.apache.commons.lang.StringUtils;
import org.pf4j.PluginManager;
import org.pf4j.PluginState;
import org.pf4j.PluginWrapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.io.File;
import java.io.FileNotFoundException;
import java.lang.reflect.InvocationTargetException;
import java.nio.file.Path;
import java.util.*;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

import static com.teratech.exceptions.ApplicationException.NO_CONTENT;

@Service
public class PluginServiceImpl implements PluginService {

    public static final String PATTERN_STR = "^[a-zA-Z0-9]+(?:-[a-zA-Z0-9]+)*-package\\.zip$";
    private static final Pattern PATTERN = Pattern.compile(PATTERN_STR);
    public static final String TODEPLOY = Plugins.TODEPLOY_DIR_NAME;
    public static final String TMP = Plugins.TMP_DIR_NAME;
    public static final String PLUGINS = Plugins.PLUGINS_DIR_NAME;
    private final PluginManager pluginManager;
    private final PluginDao pluginDao;
    private final PluginJAXBPopulator pluginJAXBPopulator;
    private final FlexibleSearch flexibleSearch;
    private final MenuNodeService menuNodeService;
    private final PluginPopulator pluginPopulator;
    private JAXBService jaxbService = new JAXBServiceImpl();
    private final I18NService i18NService;
    private final PersistenceManager  persistenceManager;
    private final SqlScriptService  sqlScriptService;
    private final MetaTypeService metaTypeService;
    private final PageTemplateService pageTemplateService;



    /**
     *
     * @param pluginManager
     */
    @Autowired
    public PluginServiceImpl(PluginManager pluginManager, PluginDao pluginDao, PluginJAXBPopulator pluginJAXBPopulator, FlexibleSearch flexibleSearch, MenuNodeService menuNodeService, PluginPopulator pluginPopulator, I18NService i18NService, PersistenceManager persistenceManager, SqlScriptService sqlScriptService, MetaTypeService metaTypeService, PageTemplateService pageTemplateService) {
        this.pluginManager = pluginManager;
        this.pluginDao = pluginDao;
        this.pluginJAXBPopulator = pluginJAXBPopulator;
        this.flexibleSearch = flexibleSearch;
        this.menuNodeService = menuNodeService;
        this.pluginPopulator = pluginPopulator;
        this.i18NService = i18NService;
        this.persistenceManager = persistenceManager;
        this.sqlScriptService = sqlScriptService;
        this.metaTypeService = metaTypeService;
        this.pageTemplateService = pageTemplateService;
    }

    /**
     * Execute plugin service
     *
     * @param plugin
     * @param beanName
     * @param methodName
     * @param args
     * @return
     */
    @Override
    public Object execute(String plugin, String beanName, String methodName, Object... args) throws InvocationTargetException, IllegalAccessException, NoSuchMethodException, JAXBException, ClassNotFoundException {
        PluginWrapper pluginWrapper = pluginManager.getPlugin(plugin);

        if (Objects.isNull(pluginWrapper)) {
            throw new IllegalArgumentException(String.format("Not Plugin found with ID %s", plugin));
        }

        List<ServiceExtensionPoint> extensions = this.pluginManager.getExtensions(ServiceExtensionPoint.class, plugin);

        if (extensions.isEmpty()) {
            throw new IllegalArgumentException(String.format("Not ServiceExtensionPoint found for plugin %s", plugin));
        }
        return extensions.get(0).execute(pluginWrapper, beanName, methodName, args);
    }

    /**
     * Refesh the list of available plugins
     *
     * @return
     */
    @Transactional
    @Override
    public String refresh() throws Exception {

        try {
            TenantContext.setCurrentTenant(ApplicationConstans.Actions.SYSTEM_TENANT_ID);
            //Unload all plugin
            pluginManager.unloadPlugins();
            //Reload all the plugins
            pluginManager.loadPlugins();
            //Get all the detected plugins
            List<PluginWrapper> wrappers = pluginManager.getPlugins();

            for (PluginWrapper wrapper : wrappers) {
                PluginModel pluginModel = (PluginModel) flexibleSearch.find(new PluginModel(wrapper.getPluginId(), wrapper.getDescriptor().getVersion()));

                if (Objects.isNull(pluginModel)) {//Plugin not yet register
                    Plugin plugin = jaxbService.getPluginFromResources(wrapper);

                    pluginModel = new PluginModel(wrapper.getPluginId(), wrapper.getDescriptor().getVersion());

                    if (Objects.isNull(plugin)) {
                        throw new IllegalArgumentException(String.format("No description file found for plugin %s", wrapper.getPluginId()));
                    }
                    pluginJAXBPopulator.populate(plugin, pluginModel);
                    pluginDao.saveORUpdate(pluginModel);
                }
            }
            return "Success";
        } finally {
            TenantContext.clear();
        }
    }

    @Override
    public void refresh(PluginModel plugin) throws Exception {
        menuNodeService.buildMenus(plugin);
        //Nettoyage et création des pages et actions associées
        pageTemplateService.cleanPluginTemplates(plugin);
        //Creation des metatypes et metafields
        metaTypeService.updateMetaTypeEntities(plugin.getId());
        //Creation des pages et actions associées
        pageTemplateService.createPluginTemplates(plugin);
    }

    /**
     * @return
     */
    @Override
    //@Transactional
    public String initialize() throws  ApplicationException{

        try {
            TenantContext.setCurrentTenant(ApplicationConstans.Actions.SYSTEM_TENANT_ID);

            List<PluginModel> records = pluginDao.getAutoInstallPluginsNotYetInstall(0, -1);

            for (PluginModel record : records) {
               if (!isInstall(record.getId(), record.getVersion())) {
                   //Install the plugin feature
                   install(record.getId());
               }
            }

            return "SUCCES";
        } catch (Exception e) {
            e.printStackTrace();
            throw new ApplicationException("500", e);
        } finally {
            TenantContext.clear();
        }
    }

    /**
     * @param pluginId
     * @return
     * @throws ApplicationException
     */
    @Override
    public boolean uninstall(String pluginId) throws ApplicationException, IllegalAccessException {

        try {
            TenantContext.setCurrentTenant(ApplicationConstans.Actions.SYSTEM_TENANT_ID);
            List<PluginModel> depends = getDependesOf(pluginId);

            if (!CollectionUtils.isEmpty(depends)) {
                List<String> installdepends = depends.stream().filter(plug -> plug.isInstall()).map(plug -> plug.getId()).collect(Collectors.toUnmodifiableList());
                if (!CollectionUtils.isEmpty(installdepends))
                    throw new ApplicationException("500", String.format("These plugins %s depends on %s, Please uninstall it and try again", installdepends, pluginId));
            }
            //Get the PluginExtension
            List<PluginExtensionPoint> pluginExtensionPoints = pluginManager.getExtensions(PluginExtensionPoint.class, pluginId);
            //System.out.println(pluginManager.getExtensions(plugin));
            if (pluginExtensionPoints == null || pluginExtensionPoints.isEmpty()) {
                throw new IllegalArgumentException(String.format("500", "No extension point of type PluginExtensionPoint found for plugin with id : %s", pluginId));
            }
            PluginExtensionPoint extensionPoint = pluginExtensionPoints.get(0);

            return extensionPoint.uninstall(pluginManager.getPlugin(pluginId));
        } finally {
            TenantContext.clear();
        }
    }

    @Override
    public boolean uninstall(@NotNull PluginModel plugin) throws Exception {

        if (Objects.isNull(plugin.getState())
            || !plugin.getState().getCode().equals(PluginStateModel.INSTALL.getCode())) {
            throw new IllegalArgumentException(String.format(i18NService.getMessage("plugin.wrong.state.error"), plugin.getId(), String.format("%s; %s; %s"),PluginStateModel.AVAILABLE,PluginStateModel.UNINSTALL ));
        }

        try {
            TenantContext.setCurrentTenant(ApplicationConstans.Actions.SYSTEM_TENANT_ID);
            //Suppression des menus liés au plugin
            menuNodeService.cleanPluginMenus(plugin);
            //Stop and unload the plugin in the classPath
            stopAndUnloadPlugin(plugin);
            //Rename plugin package to .zip
            String pluginDeployedPackage = TODEPLOY.concat(File.separator).concat(plugin.getId() + "-package.deployed");
            File pluginDeployedPackageFile = new File(pluginDeployedPackage);
            if (!pluginDeployedPackageFile.exists()) {
                throw new FileNotFoundException(i18NService.getMessage("error.plugin.deploy.archive.notfound"));
            }
            ZipPackageUtils.changeZipPackageExtension(pluginDeployedPackageFile, ZipPackageUtils.ZipPackageExtension.ZIP);
            //Decompression de l'archive dans le repertoire tmp
            String pluginTMPDirName = TMP.concat(File.separator).concat(plugin.getId());
            File pluginTMPDir = new File(pluginTMPDirName);
            String pluginZipPackage = TODEPLOY.concat(File.separator).concat(plugin.getId() + "-package.zip");
            File pluginZipPackageFile = new File(pluginZipPackage);
            ZipPackageUtils.unzip(pluginZipPackageFile, pluginTMPDir);
            //Excution des scripts de desinstallation
            String sqlScriptsDirName = TMP.concat(File.separator).concat(plugin.getId()).concat(File.separator)
                    .concat("sql").concat(File.separator).concat("uninstall");
            File sqlScriptsDir = new File(sqlScriptsDirName);
            //Execute schema update scripts
            ZipPackageUtils.executeSqlFilesDir(new File(sqlScriptsDir, "schema"), sqlScriptService);
            //Exeute Data update scripts
            ZipPackageUtils.executeSqlFilesDir(new File(sqlScriptsDir, "data"), sqlScriptService);
            //Suppression des fichiers templates
            ZipPackageUtils.deletePluginTemplatesFile(plugin);
            //Nettoyage des metaTypes associés au plugin
            metaTypeService.cleanMetaTypeEntites(plugin.getId());
            //Delete Template
            pageTemplateService.cleanPluginTemplates(plugin);
            return true;
        } finally {
            plugin.setState(flexibleSearch.find(PluginStateModel.UNINSTALL));
            plugin.setInstall(false);
            pluginDao.saveORUpdate(plugin);
            TenantContext.clear();
        }

    }

    @Override
    public boolean install(@NotNull PluginModel plugin) throws Exception {

        if (Objects.isNull(plugin.getState())) {
            throw new IllegalArgumentException(String.format(i18NService.getMessage("plugin.wrong.state.error"), plugin.getId(), String.format("%s; %s; %s"),PluginStateModel.AVAILABLE,PluginStateModel.UNINSTALL ));
        }
        try {
            TenantContext.setCurrentTenant(ApplicationConstans.Actions.SYSTEM_TENANT_ID);
            return installNewPluginFromArchive(plugin);
        } finally {
            TenantContext.clear();
        }
    }

    @Transactional
    @Override
    public void delete(@NotNull PluginModel plugin) throws Exception {

        if (plugin.getState().getCode().equals(PluginStateModel.INSTALL.getCode())) {
            throw new IllegalArgumentException(String.format(i18NService.getMessage("plugin.delete.in.use.error"), plugin.getId(), String.format("%s; %s; %s"),PluginStateModel.AVAILABLE,PluginStateModel.UNINSTALL ));
        }

        try {
            TenantContext.setCurrentTenant(ApplicationConstans.Actions.SYSTEM_TENANT_ID);
            //Stop plugin if neccessary
            stopAndUnloadPlugin(plugin);
            //Delete plugin
            persistenceManager.delete(plugin);
            //Delete plugin-name.jar file in the plugis Directory
            ZipPackageUtils.deletePluginJarFile(plugin);
            //Delete templates/plugin-name directory
            ZipPackageUtils.deletePluginTemplatesFile(plugin);
        } finally {
            TenantContext.clear();
        }
    }

    /**
     *
     * @param plugin
     * @return
     * @throws Exception
     */
    private boolean installNewPluginFromArchive(PluginModel plugin) throws Exception {
        File tmpDir = new File(TMP);
        if (!tmpDir.exists()) {
            tmpDir.mkdirs();
        }
        //zipPackage
        String pluginTMPDirName = TMP.concat(File.separator).concat(plugin.getId());
        File pluginTMPDir = new File(pluginTMPDirName);
        String pluginPackage = TODEPLOY.concat(File.separator).concat(plugin.getId() + "-package.zip");
        File pluginPackageFile = new File(pluginPackage);
        String sqlFilesDir = TMP.concat(File.separator).concat(plugin.getId())
                .concat(File.separator).concat("sql")
                .concat(File.separator).concat("install");

        if (!pluginPackageFile.exists()) {
            throw new FileNotFoundException(String.format("%s not found", pluginPackage));
        }

        if (!pluginTMPDir.exists()) {
            pluginTMPDir.mkdirs();
        }

        try {
            //Check if all declare depencies are install
            ZipPackageUtils.checkPluginDependencies(plugin, flexibleSearch, persistenceManager, i18NService);
            //Stop if ON
            stopAndUnloadPlugin(plugin);
            ZipPackageUtils.unzip(pluginPackageFile, pluginTMPDir);
            //Change the extension to .deploying so no one else can start install
            ZipPackageUtils.changeZipPackageExtension(pluginPackageFile, ZipPackageUtils.ZipPackageExtension.DEPLOYING);
            //Copy plugin jar file and templates files
            ZipPackageUtils.copyTemplatesFiles(plugin, tmpDir);
            //Mark the zipPackage as deployed
            pluginPackageFile = new File(TODEPLOY.concat(File.separator).concat(plugin.getId() + "-package.deploying"));
            if (pluginPackageFile.exists()) {
                ZipPackageUtils.changeZipPackageExtension(pluginPackageFile, ZipPackageUtils.ZipPackageExtension.DEPLOYED);
            }
            ZipPackageUtils.copyPluginJarFile(plugin, tmpDir);
            //Change the state of the plugin to INSTALL
            plugin.setState(flexibleSearch.find(PluginStateModel.INSTALL));
            plugin.setInstall(true);
            persistenceManager.save(plugin);
            //Execution des scripts de création et de mise à jour des schemas
            ZipPackageUtils.executeSqlFilesDir(new File(sqlFilesDir, "schema"), sqlScriptService);
            //Exécution du script de mise à jour des données
            ZipPackageUtils.executeSqlFilesDir(new File(sqlFilesDir, "data"), sqlScriptService);
            //Chargement et démarrage du plugin
            loadAndStartPlugin(plugin);
            //Create Plugin plugin
            menuNodeService.buildMenus(plugin);
            //Update Pugin metaTypes
            metaTypeService.updateMetaTypeEntities(plugin.getId());
            //Create Template Page for metaType
            pageTemplateService.createPluginTemplates(plugin);

            return true;
        } catch (Exception e) {
            pluginPackageFile = new File(TODEPLOY.concat(File.separator).concat(plugin.getId() + "-package.deploying"));

            if (pluginPackageFile.exists()) {
                ZipPackageUtils.changeZipPackageExtension(pluginPackageFile, ZipPackageUtils.ZipPackageExtension.ZIP);
            }
           //Remove .jar file and unload the plugin
            stopAndUnloadPlugin(plugin);
            //Delete plugn Jar file
           ZipPackageUtils.deletePluginJarFile(plugin);
            //Delete plugin template rpository
            throw e;
        } finally {
            //Clean tmp plugin dir
            FileUtils.deleteDirectory(pluginTMPDir);
        }
    }

    private void loadAndStartPlugin(PluginModel plugin) {
        //Start de plugin
        pluginManager.loadPlugin(Path.of(PLUGINS, plugin.getId() + ".jar"));
        pluginManager.startPlugin(plugin.getId());
    }

    private void stopAndUnloadPlugin(PluginModel plugin) {
        if (pluginManager.getPluginClassLoader(plugin.getId()) != null) {
            pluginManager.stopPlugin(plugin.getId());
            pluginManager.unloadPlugin(plugin.getId());
        }
    }

    /**
     * Install the plugnid
     *
     * @param plugin
     * @return
     */
    //@Transactional
    @Override
    public boolean install(String plugin) throws ApplicationException {
        //Start the Plugin
        PluginState pluginState = pluginManager.startPlugin(plugin);
        PluginWrapper wrapper = pluginManager.getPlugin(plugin);


        if (pluginState.isFailed()) {
            throw new IllegalStateException(String.format("Failed to start plugin with id %s", pluginState));
        }

        //*******************************
        ClassLoader loader =
                wrapper.getPluginClassLoader();

        try (ScanResult scan =
                     new ClassGraph()
                             .overrideClassLoaders(loader)
                             .enableClassInfo()
                             .scan()) {

            for (ClassInfo ci :
                    scan.getAllClasses()) {

                System.out.println(ci.getName());
            }
        }
        try {
            TenantContext.setCurrentTenant(ApplicationConstans.Actions.SYSTEM_TENANT_ID);
            //Get the PluginExtension
            List<PluginExtensionPoint> pluginExtensionPoints = pluginManager.getExtensions(PluginExtensionPoint.class, plugin);
            //System.out.println(pluginManager.getExtensions(plugin));
            if (pluginExtensionPoints == null || pluginExtensionPoints.isEmpty()) {
                throw new IllegalArgumentException(String.format("No extension point of type PluginExtensionPoint found for plugin with id : %s", plugin));
            }
            PluginExtensionPoint extensionPoint = pluginExtensionPoints.get(0);

            return extensionPoint.install(pluginManager.getPlugin(plugin));
        } finally {
            TenantContext.clear();
        }
    }

    /**
     * @param plugin
     * @param version
     * @return
     */
    @Override
    public boolean isInstall(String plugin, String version) throws NoSuchFieldException, IllegalAccessException, InstantiationException, InvocationTargetException, NoSuchMethodException {

        PluginModel pluginModel = (PluginModel) flexibleSearch.find(new PluginModel(plugin, version));
        return pluginModel!= null && pluginModel.isInstall() ? true : false;
    }

    /**
     * @param plugin
     * @return
     */
    @Override
    public boolean isInstall(String plugin) throws NoSuchFieldException, IllegalAccessException, InstantiationException, InvocationTargetException, NoSuchMethodException {
        PluginWrapper wrapper = pluginManager.getPlugin(plugin);

        if (Objects.isNull(wrapper))
            return false;
        return isInstall(wrapper.getPluginId(), wrapper.getDescriptor().getVersion());
    }

    /**
     * @param start
     * @param max
     * @return
     */
    @Override
    public List getPlugins(int start, int max) throws IllegalAccessException {
        return pluginDao.getPlugins(start, max);
    }

    /**
     * @param pluginid
     * @return
     * @throws IllegalAccessException
     */
    @Override
    public List<PluginModel> getDependesOf(String pluginid) throws IllegalAccessException {
        return flexibleSearch.doSearch(GET_DEPENDS, Collections.singletonMap("pluginId", pluginid), -1, 0);
    }

    /**
     * @param id
     * @param version
     * @return
     */
    @Override
    public PluginModel getPlugin(String id, String version) throws NoSuchFieldException, InvocationTargetException, IllegalAccessException, InstantiationException, NoSuchMethodException {
        return flexibleSearch.find(new PluginModel(id, version));
    }

    /**
     * Load Plugin informations
     *
     * @param pluginId
     * @return
     */
    @Override
    public PluginData loadPlugin(String pluginId) throws ModelServiceException {

        try {
            PluginWrapper pluginWrapper = pluginManager.getPlugin(pluginId);
            PluginModel pluginModel = flexibleSearch.find(new PluginModel(pluginId, pluginWrapper.getDescriptor().getVersion()));

            if (Objects.isNull(pluginModel)) {
                throw new ApplicationException(NO_CONTENT, String.format("Plugin with id %s not found", pluginId));
            }

            final PluginData pluginData = new PluginData();
            pluginPopulator.populate(pluginModel, pluginData);
            pluginPopulator.buildMenus(pluginData);
            return pluginData;
        } catch (Exception e) {
              throw new ModelServiceException(e);
        }
        
    }

    @Override
    public String actualize() throws Exception {
          final File todeployDir = new File(System.getProperty("user.dir")+File.separator+ Plugins.TODEPLOY_DIR_NAME);
          if (!todeployDir.exists()) {
              todeployDir.mkdirs();
          }
          List<File> avaliableArchives =  FileUtils.listFiles(todeployDir, new String[] {"zip"}, false).stream()
                  .filter(file -> PATTERN.matcher(file.getName()).matches()).toList();

          if ( CollectionUtils.isEmpty(avaliableArchives)) {
              return i18NService.getMessage("no.plugins.found.msge");
          }
          int discoverPlugins = 0 ;
          for (File avaliableArchive : avaliableArchives) {
              String pluginId = avaliableArchive.getName().substring(0, avaliableArchive.getName().length() - "-package.zip".length());
              //Save new plugin by reading ZipPackage metadata
              PluginModel plugin = new PluginModel();
              ZipPackageUtils.fillPlugin(plugin, avaliableArchive, flexibleSearch);
              plugin.setId(pluginId);

              if (StringUtils.isEmpty(plugin.getVersion())) {
                  throw new ApplicationException(ApplicationException.INTERNAL_SERVER_ERROR, String.format(i18NService.getMessage("plugin.version.empty"), avaliableArchive.getName()));
              }
              RestrictionsContainer container = new RestrictionsContainer();
              container.addEq("id", pluginId);
              boolean allreadyDiscovey = flexibleSearch.count(PluginModel.class, container) > 0;
              if (allreadyDiscovey) {
                  continue;
              }
              plugin.setState(flexibleSearch.find(PluginStateModel.AVAILABLE));
              pluginDao.saveORUpdate(plugin);
              discoverPlugins += 1;
          }

          return String.format(i18NService.getMessage("plugins.discovered.successfully"), discoverPlugins);
    }

    /**
     * Return all the plugin categories
     *
     * @return
     * @throws ApplicationException
     */
    @Override
    public List<PluginCategoryData> pluginCategories() throws ApplicationException {
        RestrictionsContainer container = RestrictionsContainer.newInstance();
        try {
            return (List<PluginCategoryData>) flexibleSearch.doSearch(PluginCategoryModel.class, container, new HashMap<>(), new HashSet<>(), 0, -1)
                    .stream()
                    .map(category -> new PluginCategoryData((PluginCategoryModel) category))
                    .collect(Collectors.toUnmodifiableList());
        } catch (Exception e) {
            throw new ApplicationException("500", e);
        }
    }

    /**
     * Get all the install plugins for the current user
     *
     * @param currentuser
     * @return
     * @throws ApplicationException
     */
    @Override
    public List<PluginData> sessionPlugin(String currentuser) throws ApplicationException {

        try {
            RestrictionsContainer container = RestrictionsContainer.newInstance();
            container.addEq("state.code", PluginStateModel.INSTALL.getCode());
            container.addNotEq("type.code", PluginTypeModel.LIBRARY.getCode());
            List<PluginModel> dbplugins = flexibleSearch.doSearch(PluginModel.class, container, new HashMap<>(), new HashSet<>(), 0, -1);
            return dbplugins.stream().map(plug -> {
                PluginData pluginData = new PluginData();
                try {
                    pluginPopulator.populate(plug, pluginData);
                    return pluginData;
                } catch (Exception e) {
                    throw new RuntimeException(e);
                }
            }).collect(Collectors.toUnmodifiableList());
        } catch (Exception e) {
            throw new ApplicationException("500", e);
        }
    }

    @Override
    public String drapAndDrop(PluginModel plugin, String state) throws Exception {
        return i18NService.getMessage("plugin.draganddrop.notallow");
    }
}



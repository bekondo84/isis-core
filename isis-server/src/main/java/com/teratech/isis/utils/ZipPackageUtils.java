package com.teratech.isis.utils;

import com.teratech.exceptions.ApplicationException;
import com.teratech.model.*;
import com.teratech.dao.FlexibleSearch;
import com.teratech.dao.PersistenceManager;
import com.teratech.services.I18NService;
import org.apache.commons.io.FileUtils;
import org.apache.commons.lang.StringUtils;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import java.io.*;
import java.nio.file.*;
import java.util.*;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;
import java.util.zip.ZipInputStream;

import static com.teratech.utils.ApplicationConstans.*;

public class ZipPackageUtils {

    public static final String TEMPLATES = Plugins.TEMPLATES_DIR_NAME;
    public static final String PLUGINS = Plugins.PLUGINS_DIR_NAME;
    public static final String PLUGIN_XML = Plugins.PLUGIN_DESCRIPTION_FILE_NAME;

    /**
     *
     * @param plugin
     * @throws IOException
     */
    public static void deletePluginJarFile (PluginModel plugin) throws Exception {
        File pluginJarFile = new File(PLUGINS.concat(File.separator).concat(plugin.getId()).concat("jar"));
        if (pluginJarFile.exists()) {
            FileUtils.delete(pluginJarFile);
        }
    }

    public static void deletePluginTemplatesFile (PluginModel plugin) throws Exception {
        File templateDir = new File(TEMPLATES.concat(File.separator).concat(plugin.getId()));
        FileUtils.deleteDirectory(templateDir);
    }
    /**
     *
     * @param sqlDir
     * @param persistenceManager
     * @throws Exception
     */
    public static void executeSqlFilesDir (File sqlDir, PersistenceManager persistenceManager) throws Exception {
        List<File> sqlFiles = FileUtils.listFiles(sqlDir, new String[]{"sql"}, true)
                .stream()
                .sorted(new Comparator<File>() {
                    @Override
                    public int compare(File o1, File o2) {
                        return o1.getName().compareTo(o2.getName());
                    }
                }).toList();
        for (File sqlFile : sqlFiles) {
            executeSqlFile(sqlFile, persistenceManager);
        }
    }
    /**
     *
     * @param sqlFile
     * @return
     * @throws Exception
     */
    public static void executeSqlFile(File sqlFile, PersistenceManager persistenceManager) throws Exception {
       String sqlContent = FileUtils.readFileToString(sqlFile, "UTF-8");
       sqlContent.replaceAll("(?m)^--.*$", "");
       String[] statements = sqlContent.split(";");

       for (String statement : statements) {
           if (StringUtils.isNotBlank(statement.trim())) {
               persistenceManager.executeUpdate(statement, new HashMap<>());
           }
       }
    }
    /**
     *
     * @param zipPackageFile
     * @param extension
     * @throws Exception
     */
    public static void changeZipPackageExtension (File zipPackageFile, ZipPackageExtension extension) throws Exception {
         String packageNameWithoutExtension = zipPackageFile.getName().substring(0, zipPackageFile.getName().lastIndexOf("."));
         Path sourcePath = zipPackageFile.toPath();
         Path targetPath = sourcePath.resolveSibling(packageNameWithoutExtension+extension.toString());
         Files.move(sourcePath, targetPath, StandardCopyOption.REPLACE_EXISTING);

    }

    /**
     *
     * @param pluginModel
     * @param tmpDirFile
     * @throws IOException
     */
    public static void copyPluginJarFile(PluginModel pluginModel,File tmpDirFile) throws IOException {
        if (Objects.isNull(pluginModel)) {
            throw new IllegalArgumentException("pluginModel is null");
        }
        if (Objects.isNull(tmpDirFile)) {
            throw new IllegalArgumentException("targetDirFile is null");
        }
        if (!tmpDirFile.exists()) {
            throw new IllegalArgumentException(String.format("targetDirFile %s does not exist", tmpDirFile.getAbsolutePath()));
        }
        File tmpPluginJarFile = new File(new File(tmpDirFile, pluginModel.getId()), pluginModel.getId() + ".jar");
        File targetPluginjarFile = new File(new File(PLUGINS),  pluginModel.getId() + ".jar");
        FileUtils.copyFile(tmpPluginJarFile, targetPluginjarFile);
    }

    /**
     *
     * @param pluginModel
     * @param tmpDirFile
     * @throws IOException
     */
    public static void copyTemplatesFiles(PluginModel pluginModel, File tmpDirFile) throws IOException {
        if (Objects.isNull(pluginModel)) {
            throw new IllegalArgumentException("pluginModel is null");
        }
        if (Objects.isNull(tmpDirFile)) {
            throw new IllegalArgumentException("targetDirFile is null");
        }
        if (!tmpDirFile.exists()) {
            throw new IllegalArgumentException(String.format("targetDirFile %s does not exist", tmpDirFile.getAbsolutePath()));
        }
        File templateDir = new File(new File(tmpDirFile, pluginModel.getId()), TEMPLATES);
        String targetDirName = TEMPLATES.concat(File.separator).concat(pluginModel.getId());
        File targetDir = new File(targetDirName);
        if (!targetDir.exists()) {
            targetDir.mkdirs();
        }
        FileUtils.copyDirectory(templateDir, targetDir);
    }
    /**
     *
     * @param zipFile
     * @param targetDir
     * @throws Exception
     */
    public static void  unzip(File zipFile, File targetDir) throws Exception
    {
        if (Objects.isNull(zipFile)) {
            throw new Exception("zipFile is null");
        }
        if (Objects.isNull(targetDir)) {
            throw new Exception("targetDir is null");
        }
        Path normalizedPath = Paths.get(targetDir.toURI()).normalize();
        Files.createDirectories(normalizedPath);

        try (ZipInputStream zis = new ZipInputStream(Files.newInputStream(zipFile.toPath()))) {
            ZipEntry entry;
            while (Objects.nonNull(entry = zis.getNextEntry())) {
                Path targetpath = normalizedPath.resolve(entry.getName()).normalize();
                Files.createDirectories(targetpath.getParent());

                if (!targetpath.startsWith(normalizedPath)) {
                    throw new Exception("Entrée ZIP non autorisée (Zip Slip) : " + entry.getName());
                }

                if (entry.isDirectory()) {
                    Files.createDirectories(targetpath);
                } else {
                    if (targetpath.getParent() !=null) {
                        Files.createDirectories(targetpath.getParent());
                    }
                    Files.copy(zis, targetpath, StandardCopyOption.REPLACE_EXISTING);
                }
                zis.closeEntry();
            }
        }
    }

    /**
     *
     * @param plugin
     * @param i18NService
     * @param flexibleSearch
     * @param persistenceManager
     * @throws Exception
     */
    public static void checkPluginDependencies(PluginModel plugin, FlexibleSearch flexibleSearch, PersistenceManager persistenceManager, I18NService i18NService) throws Exception
    {
        if (Objects.isNull(plugin)) {
            throw new IllegalArgumentException("Plugin is null");
        }
        Map<String, String> notInstallPlugins = new HashMap<>();

        for (PluginDependsModel depends :  plugin.getDependencies()) {
            PluginModel dependency = flexibleSearch.find(new PluginModel(depends.getDependId(), depends.getDependVersion()));

            if (Objects.isNull(dependency)
              || !depends.isOptional() && !dependency.getState().getCode().equals(PluginStateModel.INSTALL.getCode())) {
                notInstallPlugins.put(depends.getDependId(), depends.getDependVersion());
            }
        }

        if (!notInstallPlugins.isEmpty()) {
            String depends = notInstallPlugins.keySet().stream().map(key -> key + " : " + notInstallPlugins.get(key)).reduce("", (a, b) -> a + "; " + b);
            throw new ApplicationException(ApplicationException.INTERNAL_SERVER_ERROR, "Echec de validation", String.format(i18NService.getMessage("plugin.install.missing.dependences.error"), depends));
        }
    }
    public static void fillPlugin (PluginModel plugin, File zipPackage, FlexibleSearch flexibleSearch) throws  Exception
    {
        if (Objects.isNull(plugin)) {
            throw new IllegalArgumentException("Plugin is null");
        }
        if (Objects.isNull(zipPackage)) {
            throw new IllegalArgumentException("Zip file is null");
        }
        ZipEntry entry = null;
        try(ZipFile zipFile = new ZipFile(zipPackage)) {
            entry = getZipEntry(zipFile, PLUGIN_XML);


            if (Objects.isNull(entry)) {
                throw new FileNotFoundException("plugin.xml file does not exist in " + zipPackage.getAbsolutePath());
            }
            try (InputStream inputStream = zipFile.getInputStream(entry)) {
                DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
                DocumentBuilder builder = factory.newDocumentBuilder();
                Document document = builder.parse(inputStream);
                document.getDocumentElement().normalize();
                plugin.setName(getTagValue(document, "name"));
                plugin.setVersion(getTagValue(document, "version"));
                plugin.setIcon(getTagValue(document, "icon"));
                plugin.setColor(getTagValue(document, "color"));
                plugin.setAuthor(getTagValue(document, "author"));
                String sequence = getTagValue(document, "sequence");
                if (StringUtils.isNumeric(sequence)) {
                    plugin.setSequence(Integer.parseInt(sequence));
                }
                String autoInstall = getTagValue(document, "auto_install");
                plugin.setAutoInstall(Boolean.parseBoolean(autoInstall));
                plugin.setSummary(getTagValue(document, "summary"));
                plugin.setDescription(getTagValue(document, "description"));
                String category = getTagValue(document, "category");
                PluginCategoryModel pluginCategory = flexibleSearch.find(new PluginCategoryModel(category));

                if (Objects.isNull(pluginCategory)) {
                    throw new ApplicationException(ApplicationException.INTERNAL_SERVER_ERROR,
                            String.format("Echec de validation: No category found with code %s, please create the category and try again", category)
                            , plugin.getName());
                }
                plugin.setCategory(pluginCategory);
                Element contact = (Element) document.getElementsByTagName("contact").item(0);
                if (Objects.nonNull(contact)) {
                    plugin.setWebsite(getTagValue(contact, "website"));
                    plugin.setEmail(getTagValue(contact, "email"));
                    plugin.setPhone(getTagValue(contact, "phone"));
                }
                Element typeElement = (Element) document.getElementsByTagName("type").item(0);
                String type = typeElement.getAttribute("name");
                if (type.equals("webapp")) {
                    plugin.setType(PluginTypeModel.WEBAPP);
                    plugin.setEntryPoint(getTagValue(typeElement, "entryPoint"));
                } else if (type.equals("library")) {
                    plugin.setType(PluginTypeModel.LIBRARY);
                } else {
                    plugin.setType(PluginTypeModel.ADDON);
                }
                //Extraction des dependances
                NodeList depends =  document.getElementsByTagName("depends");

                if (Objects.nonNull(depends) && depends.getLength() > 0) {
                    Element dependsElement = (Element) depends.item(0);
                    NodeList dependencies = dependsElement.getElementsByTagName("depend");

                    for (int i = 0; i <dependencies.getLength(); i++) {
                        Node node = dependencies.item(i);
                        if (Objects.nonNull(node) && node.getNodeType() == Node.ELEMENT_NODE) {
                            Element depend = (Element) node;
                            String dependId = depend.getAttribute("id");
                            String dependVersion = depend.getAttribute("version");
                            String comment = depend.getAttribute("comment");
                            boolean optional = Boolean.parseBoolean(depend.getAttribute("optional"));
                            plugin.addDependency(new PluginDependsModel(dependId, dependVersion, optional, comment));
                        }
                    }
                }
            }
        }

    }

    /**
     *
     * @param zipFile
     * @param name
     * @return
     */
    private static ZipEntry getZipEntry(ZipFile zipFile, String name) {
        Iterator iterator = zipFile.entries().asIterator();
        ZipEntry entry = null;
        while (iterator.hasNext()) {
            ZipEntry zipEntry = (ZipEntry) iterator.next();
            //System.out.println(zipEntry.getName());
            if (zipEntry.getName().endsWith(name)) {
                entry = zipEntry;
                break;
            }
        }
        return entry;
    }

    private static String getTagValue(Document doc, String tagName) {
        NodeList list = doc.getElementsByTagName(tagName);
        if (list.getLength() > 0 && list.item(0).getFirstChild() != null) {
            return list.item(0).getTextContent().trim();
        }
        return "";
    }

    private static String getTagValue(Element parent, String tagName) {
        NodeList list = parent.getElementsByTagName(tagName);
        if (list.getLength() > 0 && list.item(0).getFirstChild() != null) {
            return list.item(0).getTextContent().trim();
        }
        return "";
    }

    public  enum ZipPackageExtension {
        ZIP(".zip"),
        DEPLOYED(".deployed"),
        DEPLOYING(".deploying");

        private String extension;
        ZipPackageExtension(String extension) {
            this.extension = extension;
        }
        public String toString() {
            return extension;
        }
    }


}

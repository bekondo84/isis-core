package com.teratech.services;

import com.teratech.beans.PluginCategoryData;
import com.teratech.beans.PluginData;
import com.teratech.exceptions.ApplicationException;
import com.teratech.exceptions.ModelServiceException;
import com.teratech.model.PluginModel;
import jakarta.xml.bind.JAXBException;

import java.io.IOException;
import java.lang.reflect.InvocationTargetException;
import java.util.List;

public interface PluginService {

    static final String GET_DEPENDS = "SELECT p FROM PluginModel p WHERE :pluginId MEMBER OF p.dependencies";

    /**
     * Get all the install plugins for the current user
     * @param currentuser
     * @return
     * @throws ApplicationException
     */
    List<PluginData> sessionPlugin (String currentuser) throws ApplicationException ;

    /**
     * Return all the plugin categories
     * @return
     * @throws ApplicationException
     */
    List<PluginCategoryData> pluginCategories () throws ApplicationException;
    /**
     * Execute plugin service
     * @param plugin
     * @param beanName
     * @param methodName
     * @param args
     * @return
     */
    Object execute(final String plugin, final String beanName, final String methodName, Object...args) throws InvocationTargetException, IllegalAccessException, NoSuchMethodException, JAXBException, ClassNotFoundException;

    /**
     * Refesh the list of available plugins
     * @return
     */
    String refresh() throws JAXBException, ModelServiceException, NoSuchFieldException, IllegalAccessException, InstantiationException, InvocationTargetException, NoSuchMethodException, Exception;

    /**
     * Refresh plugin Menus, pages and action
     * @param plugin
     * @throws Exception
     */
    void refresh (PluginModel plugin) throws Exception;
    /**
     *
     * @return
     * @throws JAXBException
     */
    String initialize() throws ApplicationException;

    /**
     * Install the plugnid
     * @param pluginid
     * @return
     */
    boolean install (final String pluginid) throws ApplicationException;

    /**
     * Install Plugin from plugin archive
     * @param plugin
     * @return
     * @throws Exception
     */
    boolean install (final PluginModel plugin) throws Exception;

    /**
     *
     * @param plugin
     * @return
     * @throws ApplicationException
     */
    boolean uninstall(final PluginModel plugin) throws Exception;
    /**
     *
     * @param pluginId
     * @return
     * @throws ApplicationException
     */
    boolean uninstall (final String pluginId) throws ApplicationException, IllegalAccessException;
    /**
     *
     * @param plugin
     * @param version
     * @return
     */
    boolean isInstall(final String plugin, String version) throws NoSuchFieldException, IllegalAccessException, InstantiationException, InvocationTargetException, NoSuchMethodException;

    /**
     * Delete Plugin and all associates components
     * @param plugin
     * @throws Exception
     */
    void delete(PluginModel plugin) throws Exception;
    /**
     *
     * @param plugin
     * @return
     */
    boolean isInstall(final String plugin) throws NoSuchFieldException, IllegalAccessException, InstantiationException, InvocationTargetException, NoSuchMethodException;

    /**
     *
     * @param start
     * @param max
     * @return
     */
    List  getPlugins(int start, int max) throws IllegalAccessException;

    /**
     *
     * @param pluginid
     * @return
     * @throws IllegalAccessException
     */
    List<PluginModel> getDependesOf (String pluginid) throws IllegalAccessException;

    /**
     *
     * @param id
     * @param version
     * @return
     */
    PluginModel getPlugin (String id, String version) throws NoSuchFieldException, InvocationTargetException, IllegalAccessException, InstantiationException, NoSuchMethodException;

    /**
     * Load Plugin informations
     * @param pluginId
     * @return
     */
    PluginData loadPlugin (final String pluginId) throws ModelServiceException;

    /**
     * Fetch if there is new plugin artifacts (.zip) files in the todeploy repository of the server
     * @throws Exception
     */
    String actualize () throws Exception;

    /**
     *
     * @param plugin
     * @param state
     * @return
     * @throws Exception
     */
    String drapAndDrop (PluginModel plugin, String state) throws Exception;
}

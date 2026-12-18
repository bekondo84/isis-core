package com.teratech.services;

import com.teratech.model.PluginModel;
import com.teratech.model.cms.MetaTypeModel;

public interface PageTemplateService {

    /**
     * Create Me
     * @param metaType
     */
    void createTemplate(MetaTypeModel metaType) throws Exception;
    void deleteTemplate(MetaTypeModel metaType) throws Exception;
    void createPluginTemplates(PluginModel plugin) throws Exception;
    void cleanPluginTemplates(PluginModel plugin) throws Exception;
}

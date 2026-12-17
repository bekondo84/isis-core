package com.teratech.services;

import com.teratech.model.cms.MetaTypeModel;

public interface PageTemplateService {

    /**
     * Create Me
     * @param metaType
     */
    void createTemplate(MetaTypeModel metaType) throws Exception;
}

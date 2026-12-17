package com.teratech.isis.services.impl;

import com.teratech.dao.FlexibleSearch;
import com.teratech.exceptions.ApplicationException;
import com.teratech.metadata.MetaData;
import com.teratech.model.cms.MetaTypeModel;
import com.teratech.model.cms.PageTemplateModel;
import com.teratech.services.MetaDataService;
import com.teratech.services.PageTemplateService;
import org.apache.commons.lang.StringUtils;
import org.springframework.stereotype.Service;

import java.util.Objects;

@Service
public class PageTemplateServiceImpl implements PageTemplateService {

    private final FlexibleSearch flexibleSearch;
    private final MetaDataService metaDataService;

    /**
     *
     * @param flexibleSearch
     */
    public PageTemplateServiceImpl(FlexibleSearch flexibleSearch, MetaDataService metaDataService) {
        this.flexibleSearch = flexibleSearch;
        this.metaDataService = metaDataService;
    }


    @Override
    public void createTemplate(MetaTypeModel metaType) throws Exception{
        //If no template stop
        MetaData metaData = metaDataService.buildMetaDataFrom(metaType);

        PageTemplateModel pageTemplate = new PageTemplateModel();
       // pageTemplate.setT



    }
}

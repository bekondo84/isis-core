package com.teratech.isis.popultor;

import com.teratech.dao.FlexibleSearch;
import com.teratech.model.PluginCategoryModel;
import com.teratech.model.PluginModel;
import com.teratech.jaxb.entities.Plugin;
import com.teratech.model.PluginStateModel;
import com.teratech.model.PluginTypeModel;
import com.teratech.populator.Populator;
import org.apache.commons.lang.StringUtils;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Component
public class PluginJAXBPopulator implements Populator<Plugin, PluginModel> {

    private final FlexibleSearch flexibleSearch;

    /**
     *
     * @param flexibleSearch
     */
    public PluginJAXBPopulator(FlexibleSearch flexibleSearch) {
        this.flexibleSearch = flexibleSearch;
    }


    /**
     * @param source
     * @return
     */
    @Override
    public void populate( Plugin source, PluginModel target) throws Exception{
         assert Objects.nonNull(target) : "Can't populate null target object";
         assert Objects.nonNull(source) : "Populate source can't be null";

         target.setName(source.getName());
         target.setIcon(source.getIcon());
         target.setColor(source.getColor());

         if (StringUtils.isNotBlank(source.getCategory())) {
             PluginCategoryModel category = flexibleSearch.find(new PluginCategoryModel(source.getCategory()));

             if (Objects.nonNull(category)) {
                 target.setCategory(category);
             } else {
                 throw  new Exception("No catégory found with code %s, please create this category and try again");
             }
         } else {
             throw new Exception("Plugin Category can't be empty");
         }

         target.setDescription(source.getDescription());
         target.setSummary(source.getSummary());
         target.setState(PluginStateModel.AVAILABLE);
         if (Objects.nonNull(source.getType())
           && Objects.nonNull(source.getType().getName())
           && StringUtils.isNotBlank(source.getType().getName().value())) {
             target.setType(PluginTypeModel.getTypeFromCode(source.getType().getName().value()));
         } else {
             throw new IllegalArgumentException(String.format("No type found for plugin %s, please check your plugin description file", source.getName()));
         }
         if (Objects.nonNull(source.getContact())) {
             target.setEmail(source.getContact().getEmail());
             target.setWebsite(source.getContact().getWebsite());
             target.setPhone(source.getContact().getPhone());
         }
         target.setAutoInstall(source.isAutoInstall());
         target.setSequence(source.getSequence());

        final List<String> depends = new ArrayList<>();
        if (Objects.nonNull(source.getDepends())) {
            source.getDepends().getDepend().forEach(dependType -> depends.add(dependType.getId()));
        }
        //target.setDependencies(depends);
    }


}

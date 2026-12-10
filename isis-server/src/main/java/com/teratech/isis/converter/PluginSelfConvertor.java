package com.teratech.isis.converter;

import com.teratech.convertor.Convertor;
import com.teratech.model.PluginModel;
import com.teratech.model.PluginStateModel;
import com.teratech.model.PluginTypeModel;
import org.springframework.stereotype.Component;

import java.util.Objects;


@Component
public class PluginSelfConvertor implements Convertor<PluginModel, PluginModel> {

    @Override
    public PluginModel convert(PluginModel source) {
        PluginModel target = new PluginModel();
        target.setId(source.getId());
        target.setVersion(source.getVersion());
        target.setName(source.getName());
        target.setIcon(source.getIcon());
        target.setColor(source.getColor());
        target.setSequence(source.getSequence());

        if (Objects.nonNull(source.getState())) {
           // target.setState(new PluginStateModel(source.getState().getCode(), source.getState().getDescription()));
        }
        if (Objects.nonNull(source.getType())) {
            //target.setType(new PluginTypeModel(source.getType().getCode(), source.getType().getDescription()));
        }

        target.setEntryPoint(source.getEntryPoint());
        target.setAutoInstall(source.isAutoInstall());
        target.setSummary(source.getSummary());
        target.setDescription(source.getDescription());
        target.setCategory(source.getCategory());
        target.setEmail(source.getEmail());
        target.setWebsite(source.getWebsite());
        target.setPhone(source.getPhone());
        target.setInstall(source.isInstall());
        target.setInstaldate(source.getInstaldate());
        target.toStringValue();
        return target;
    }
}

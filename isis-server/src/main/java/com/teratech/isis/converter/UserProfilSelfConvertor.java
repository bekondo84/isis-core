package com.teratech.isis.converter;

import com.teratech.convertor.Convertor;
import com.teratech.model.security.UserProfilModel;
import org.springframework.stereotype.Component;

import java.util.Objects;

@Component
public class UserProfilSelfConvertor implements Convertor<UserProfilModel, UserProfilModel>{

    private final PluginSelfConvertor pluginSelfConvertor ;

    /**
     *
     * @param pluginSelfConvertor
     */
    public UserProfilSelfConvertor(PluginSelfConvertor pluginSelfConvertor) {
        this.pluginSelfConvertor = pluginSelfConvertor;
    }

    @Override
    public UserProfilModel convert(UserProfilModel source) {
        UserProfilModel target = new UserProfilModel();
        target.setCode(source.getCode());
        target.setName(source.getName());
        target.setDescription(source.getDescription());
        if (Objects.nonNull(source.getPlugin())) {
            target.setPlugin(pluginSelfConvertor.convert(source.getPlugin()));
        }
        target.setCreatedAt(source.getCreatedAt());
        target.setLastModif(source.getLastModif());
        target.toStringValue();

        return target;
    }
}

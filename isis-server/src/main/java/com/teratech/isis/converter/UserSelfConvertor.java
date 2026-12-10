package com.teratech.isis.converter;

import com.teratech.convertor.Convertor;
import com.teratech.model.security.UserProfilModel;
import com.teratech.model.security.UserModel;
import org.springframework.stereotype.Component;

import java.util.Objects;

@Component
public class UserSelfConvertor implements Convertor<UserModel, UserModel> {

    private final UserProfilSelfConvertor userProfilSelfConvertor;
    private final BusinessSelfConvertor businessSelfConvertor;

    /**
     *
     * @param userProfilSelfConvertor
     */
    public UserSelfConvertor(UserProfilSelfConvertor userProfilSelfConvertor, BusinessSelfConvertor businessSelfConvertor) {
        this.userProfilSelfConvertor = userProfilSelfConvertor;
        this.businessSelfConvertor = businessSelfConvertor;
    }

    @Override
    public UserModel convert(UserModel source) {
        UserModel target = new UserModel();
        target.setCode(source.getCode());
        target.setName(source.getName());
        target.setSurname(source.getSurname());
        target.setEmail(source.getEmail());
        target.setPassword(source.getPassword());
        target.setImage(source.getImage());
        target.setActive(source.isActive());
        target.setLocked(source.isLocked());
        target.setLanguage(source.getLanguage());
        target.setToken(source.getToken());
        target.setEmail(source.getEmail());
        target.setCreatedAt(source.getCreatedAt());
        target.setLastModif(source.getLastModif());

        if (Objects.nonNull(source.getBusiness())) {
            target.setBusiness(businessSelfConvertor.convert(source.getBusiness()));
        }
        for (UserProfilModel userGroup : source.getUserGroups()) {
            target.addGroup(userProfilSelfConvertor.convert(userGroup));
        }
        target.toStringValue();

        return target;
    }
}

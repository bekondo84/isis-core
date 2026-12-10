package com.teratech.isis.converter;

import com.teratech.convertor.Convertor;
import com.teratech.model.security.BusinessModel;
import org.springframework.stereotype.Component;

import java.util.Objects;

@Component
public class BusinessSelfConvertor implements Convertor<BusinessModel, BusinessModel> {

    private final MediaSelfConvertor mediaSelfConvertor ;

    /**
     *
     * @param mediaSelfConvertor
     */
    public BusinessSelfConvertor(MediaSelfConvertor mediaSelfConvertor) {
        this.mediaSelfConvertor = mediaSelfConvertor;
    }

    @Override
    public BusinessModel convert(BusinessModel source) {
        BusinessModel target = new BusinessModel();
        target.setCode(source.getCode());
        target.setEmail(source.getEmail());
        target.setNui(source.getNui());
        target.setName(source.getName());
        target.setAdress(source.getAdress());
        target.setCity(source.getCity());
        target.setPostal(source.getPostal());
        target.setSlogan(source.getSlogan());
        target.setWebsite(source.getWebsite());
        target.setPhone(source.getPhone());
        target.setFax(source.getFax());
        if (Objects.nonNull(source.getLogo())) {
            target.setLogo(mediaSelfConvertor.convert(source.getLogo()));
        }
        target.toStringValue();
        return target;
    }
}

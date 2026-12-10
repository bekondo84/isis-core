package com.teratech.isis.converter;

import com.teratech.convertor.Convertor;
import com.teratech.model.media.MediaModel;
import org.springframework.stereotype.Component;

@Component
public class MediaSelfConvertor implements Convertor<MediaModel, MediaModel> {
    @Override
    public MediaModel convert(MediaModel source) {
        MediaModel target = new MediaModel();
        target.setId(source.getId());
        target.setUrl(source.getUrl());
        target.setFormat(source.getFormat());
        target.setConfidential(source.isConfidential());
        target.setWidth(source.getWidth());
        target.setHeight(source.getHeight());
        target.toStringValue();
        return target;
    }
}

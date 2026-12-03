package com.teratech.isis.utils;

import com.teratech.model.PluginModel;
import org.apache.commons.lang.StringUtils;
import org.junit.Test;

import java.io.File;

import static org.junit.Assert.*;

public class ZipPackageUtilsTest {


    @Test
    public void fillPlugin() throws Exception {
        PluginModel plugin = new PluginModel();
        File file = new File("src/test/resources/isis-agenda-package.zip");
        ZipPackageUtils.fillPlugin(plugin, file);
        assertEquals(plugin.getName(), "Administration");
        assertEquals(plugin.getColor(), "#10b981");
        assertEquals(plugin.getAuthor(), "Tera Tech Inc.");
        assertEquals(plugin.getSequence(), 10);
        assertEquals(plugin.isAutoInstall(), true);
        assertEquals(plugin.getSummary(), "Administration");
        assertEquals(plugin.getDescription(), StringUtils.EMPTY);
        assertEquals(plugin.getCategory(), "system");
        assertEquals(plugin.getWebsite(), "http://www.teratech.cm");
        assertEquals(plugin.getEmail(), "teratech@gmail.com");
        assertEquals(plugin.getPhone(), "+237695427879");
    }
}
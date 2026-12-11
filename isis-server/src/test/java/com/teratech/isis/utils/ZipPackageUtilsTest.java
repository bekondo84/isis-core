package com.teratech.isis.utils;

import com.teratech.dao.FlexibleSearch;
import com.teratech.isis.dao.impl.FlexibleSearchImpl;
import com.teratech.model.PluginCategoryModel;
import com.teratech.model.PluginModel;
import org.junit.Test;

import java.io.File;

import static org.junit.Assert.*;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public class ZipPackageUtilsTest {


    @Test
    public void fillPlugin() throws Exception {
        FlexibleSearch flexibleSearch = mock(FlexibleSearchImpl.class);
        when(flexibleSearch.find(new PluginCategoryModel("system"))).thenReturn(new PluginCategoryModel("system"));
        PluginModel plugin = new PluginModel();
        File file = new File("src/test/resources/isis-agenda-package.zip");
        ZipPackageUtils.fillPlugin(plugin, file, flexibleSearch);
        assertEquals(plugin.getName(), "Agenda");
        assertEquals(plugin.getColor(), "#10b981");
        assertEquals(plugin.getAuthor(), "Tera Tech Inc.");
        assertEquals(plugin.getSequence(), 10);
        assertEquals(plugin.isAutoInstall(), true);
        assertEquals(plugin.getSummary(), "Gestion de votre Agenda");
        assertEquals(plugin.getDescription(), "Ce module vise à mettre à votre disposition un gestionnaire de vos activités");
        assertEquals(plugin.getCategory().getCode(), "system");
        assertEquals(plugin.getWebsite(), "http://www.teratech.cm");
        assertEquals(plugin.getEmail(), "teratech@gmail.com");
        assertEquals(plugin.getPhone(), "+237695427879");
        assertEquals(plugin.getDependencies().size(), 2);
        assertEquals(plugin.getDependencies().stream().filter(pl->pl.getDependId().equals("isis-sales")).count(), 1);
    }
}
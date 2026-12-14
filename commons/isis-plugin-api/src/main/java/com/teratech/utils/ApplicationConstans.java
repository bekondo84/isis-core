package com.teratech.utils;

public class ApplicationConstans {


    public static class CMS {
        public static final String SCHEMA_CONTROLLERS_XML = "schema/controllers.xml";
        public static final String SCHEMA_SERVICES_XML = "schema/services.xml";
        public static final String SCHEMA_PLUGIN_XML = "schema/plugin.xml";
        public static final String SCHEMA_EXPLORER_XML= "schema/explorer.xml";
        public static final String SCHEMA_TEMPLATE_XML= "templates/";
    }

    public static class API {
        public static final String API_PREFIX = "api";

    }
    public static class Actions {
        public static final String DEFAULT_ACTION ="defaultAction";
        public static final String DATA = "data";
        public static final String FILTER = "filter";
        public static final String TYPE = "class";
        public static final String TYPECODE = "typeCode";
        public static final String PLUGIN = "plugin";
        public static final String SEARCH_PREDICAT = "predicates";
        public static final String START_INDEX = "startIndex";
        public static final String NBREOFITEMS ="nbreofitems";
        public static final String STATUS = "status";
        public static final String PAGESIZE = "pageSize";
        public static final String RETURN_MESSAGE = "return_message";
        public static final String RETURN_MESSAGE_TYPE = "return_message_type";
        public static final String TARGET_STATE = "targetState";
        public static final String SYSTEM_TENANT_ID = "isis_config";
        public static final String PLATFORM_DEFAULT_ACTION = "platformDefaultAction";
        public static final String TENANT_HEADER = "X-Tenant-ID";
    }

    public static class Security {
        public static final String USER_APPLI_ROLE ="USER";
        public static final String BATCH_USER="deamon";
    }

    public static class Plugins {
        public static final String TODEPLOY_DIR_NAME = "todeploy";
        public static final String PLUGINS_DIR_NAME = "plugins";
        public static final String TEMPLATES_DIR_NAME = "templates";
        public static final String TMP_DIR_NAME = "tmp";
        public static final String PLUGIN_DESCRIPTION_FILE_NAME = "plugin.xml";
    }

    public enum  ReturnMessageType {
        INFO ("info"),
        WARNING ("warning"),
        ERROR ("error");
        private String name ;

        private ReturnMessageType(String name) {
            this.name = name;
        }

        @Override
        public String toString() {
            return name;
        }
    }

}

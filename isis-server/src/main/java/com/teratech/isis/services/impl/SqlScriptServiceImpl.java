package com.teratech.isis.services.impl;

import com.teratech.dao.PersistenceManager;
import com.teratech.services.SqlScriptService;
import org.apache.commons.io.FileUtils;
import org.apache.commons.lang.StringUtils;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.FileSystemResource;
import org.springframework.jdbc.datasource.init.ResourceDatabasePopulator;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionTemplate;

import javax.sql.DataSource;
import java.io.File;
import java.util.HashMap;
import java.util.Objects;

@Service
public class SqlScriptServiceImpl implements SqlScriptService {

    private final PersistenceManager persistenceManager;
    private final TransactionTemplate transactionTemplate;

    /**
     *
     * @param persistenceManager
     * @param transactionTemplate
     */
    public SqlScriptServiceImpl (PersistenceManager persistenceManager, TransactionTemplate transactionTemplate) {
        this.persistenceManager = persistenceManager;
        this.transactionTemplate = transactionTemplate;
    }

    @Override
    public void executeScriptFromClasspath(String filePath) throws Exception {
       ClassPathResource classPathResource = new ClassPathResource(filePath);

       if (classPathResource.isFile()) {
           String sqlContent = FileUtils.readFileToString(classPathResource.getFile(), "UTF-8");
           sqlContent.replaceAll("(?m)^--.*$", "");
           executeSqlScript(sqlContent);
       }
    }

    @Override
    public void executeScriptFromFile(File file) throws Exception {
       if (Objects.nonNull(file) && file.isFile()) {
           String sqlContent = FileUtils.readFileToString(file, "UTF-8");
           sqlContent = sqlContent.replaceAll("(?m)^\\s*--.*(?:\\r?\\n|$)", "");
           executeSqlScript(sqlContent);
       }
    }

    @Override
    public void executeSqlScript(String script) throws Exception {
        String[] statements = script.split(";");

        try {
            transactionTemplate.execute(status -> {
                try {
                    for (String statement : statements) {
                        if (StringUtils.isNotBlank(statement.trim())) {
                            persistenceManager.executeNativeQuery(statement, new HashMap<>());
                        }
                    }
                    return status;
                } catch (Exception e) {
                    throw new RuntimeException(e);
                }
            });
        } catch (RuntimeException e) {
            throw new Exception(e.getMessage());
        }

    }
}

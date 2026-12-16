package com.teratech.services;


import org.springframework.core.io.ClassPathResource;

import java.io.File;
import java.io.FileNotFoundException;

public interface SqlScriptService {

    /**
     *
     * @param filePath
     */
    void executeScriptFromClasspath(String filePath) throws Exception ;

    /**
     *
     * @param filePath
     * @throws Exception
     */
    void executeScriptFromFile(File filePath) throws Exception ;

    /**
     *
     * @param script
     * @throws Exception
     */
    void executeSqlScript (String script) throws Exception;
}

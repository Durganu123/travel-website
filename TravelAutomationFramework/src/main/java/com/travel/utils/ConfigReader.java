package com.travel.utils;

import java.io.FileInputStream;
import java.io.IOException;
import java.util.Properties;

public class ConfigReader {

    private Properties properties;

    public ConfigReader() {
        try {
            properties = new Properties();
            FileInputStream fis = new FileInputStream("src/test/resources/config.properties");
            properties.load(fis);
            fis.close();
        } catch (IOException e) {
            e.printStackTrace();
            throw new RuntimeException("Failed to load config.properties file");
        }
    }

    public String getTestSite() {
        return properties.getProperty("test.site", "makemytrip");
    }

    public String getBaseUrl() {
        String site = getTestSite();
        if ("abhibus".equalsIgnoreCase(site)) {
            return properties.getProperty("abhibus.url", "https://www.abhibus.com");
        } else {
            return properties.getProperty("makemytrip.url", "https://www.makemytrip.com");
        }
    }

    public String getBrowser() {
        return properties.getProperty("browser", "chrome");
    }

    public String getSource() {
        return properties.getProperty("source", "Delhi");
    }

    public String getDestination() {
        return properties.getProperty("destination", "Mumbai");
    }

    public boolean runAdditionalScenarios() {
        return Boolean.parseBoolean(properties.getProperty("run.additional.scenarios", "false"));
    }
}

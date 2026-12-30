package com.sycamore.qa.utils;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

/**
 * Loads configuration and test data from classpath properties files,
 * allowing system property overrides (-Dkey=value) at runtime.
 */
public final class ConfigReader {

    private static final Properties CONFIG = loadProperties("config.properties");
    private static final Properties TEST_DATA = loadProperties("testdata.properties");

    private ConfigReader() {
    }

    private static Properties loadProperties(String fileName) {
        Properties props = new Properties();
        try (InputStream stream = ConfigReader.class.getClassLoader().getResourceAsStream(fileName)) {
            if (stream == null) {
                throw new IllegalStateException("Properties file not found on classpath: " + fileName);
            }
            props.load(stream);
            return props;
        } catch (IOException e) {
            throw new IllegalStateException("Failed to load properties file: " + fileName, e);
        }
    }

    public static String getConfig(String key) {
        return System.getProperty(key, CONFIG.getProperty(key));
    }

    public static int getIntConfig(String key) {
        return Integer.parseInt(getConfig(key));
    }

    public static String getTestData(String key) {
        return System.getProperty(key, TEST_DATA.getProperty(key));
    }
}

package com.college.erp.config;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.HashMap;
import java.util.Map;

/**
 * Loads database and application configuration from environment variables
 * or a local untracked .env file.
 */
public class DatabaseConfig {

    private final String url;
    private final String username;
    private final String password;
    private final String csvOutputDir;

    public DatabaseConfig() {
        Map<String, String> fileEnv = loadDotEnv(Paths.get(".env"));
        this.url = resolve("DB_URL", fileEnv, null);
        this.username = resolve("DB_USER", fileEnv, null);
        this.password = resolve("DB_PASSWORD", fileEnv, null);
        this.csvOutputDir = resolve("CSV_OUTPUT_DIR", fileEnv, "./exports");

        if (isBlank(url) || isBlank(username) || password == null) {
            throw new IllegalStateException(
                    "Missing database configuration. Set DB_URL, DB_USER, and DB_PASSWORD "
                            + "in environment variables or a local .env file.");
        }
    }

    public DatabaseConfig(String url, String username, String password, String csvOutputDir) {
        this.url = url;
        this.username = username;
        this.password = password;
        this.csvOutputDir = csvOutputDir != null ? csvOutputDir : "./exports";
    }

    public String getUrl() {
        return url;
    }

    public String getUsername() {
        return username;
    }

    public String getPassword() {
        return password;
    }

    public String getCsvOutputDir() {
        return csvOutputDir;
    }

    private static String resolve(String key, Map<String, String> fileEnv, String defaultValue) {
        String envVal = System.getenv(key);
        if (envVal != null && !envVal.isBlank()) {
            return envVal.trim();
        }
        String fileVal = fileEnv.get(key);
        if (fileVal != null && !fileVal.isBlank()) {
            return fileVal.trim();
        }
        return defaultValue;
    }

    private static Map<String, String> loadDotEnv(Path path) {
        Map<String, String> map = new HashMap<>();
        if (!Files.exists(path)) {
            return map;
        }
        try {
            for (String rawLine : Files.readAllLines(path)) {
                String line = rawLine.trim();
                if (line.isEmpty() || line.startsWith("#")) {
                    continue;
                }
                int idx = line.indexOf('=');
                if (idx > 0) {
                    String key = line.substring(0, idx).trim();
                    String val = line.substring(idx + 1).trim();
                    if ((val.startsWith("\"") && val.endsWith("\""))
                            || (val.startsWith("'") && val.endsWith("'"))) {
                        val = val.substring(1, val.length() - 1);
                    }
                    map.put(key, val);
                }
            }
        } catch (IOException e) {
            throw new IllegalStateException("Failed to read .env configuration file.", e);
        }
        return map;
    }

    private static boolean isBlank(String s) {
        return s == null || s.isBlank();
    }
}

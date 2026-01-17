package com.college.erp.util;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * Exports tabular data to UTF-8 CSV files with formula-injection protection
 * and non-overwriting unique filenames.
 */
public final class CSVExporter {

    private static final DateTimeFormatter TS_FMT = DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss");

    private CSVExporter() {}

    public static Path export(String outputDir, String baseFileName, List<String[]> rows) throws IOException {
        Path dir = Paths.get(outputDir);
        Files.createDirectories(dir);

        String timestamp = LocalDateTime.now().format(TS_FMT);
        Path target = dir.resolve(baseFileName + "_" + timestamp + ".csv");
        int counter = 1;
        while (Files.exists(target)) {
            target = dir.resolve(baseFileName + "_" + timestamp + "_" + counter + ".csv");
            counter++;
        }

        try (BufferedWriter writer = Files.newBufferedWriter(target, StandardCharsets.UTF_8)) {
            for (String[] row : rows) {
                StringBuilder sb = new StringBuilder();
                for (int i = 0; i < row.length; i++) {
                    if (i > 0) {
                        sb.append(',');
                    }
                    sb.append(escapeCsvCell(row[i]));
                }
                writer.write(sb.toString());
                writer.newLine();
            }
        }
        return target;
    }

    static String escapeCsvCell(String raw) {
        if (raw == null) {
            return "";
        }
        String sanitized = raw;
        if (!sanitized.isEmpty()) {
            char first = sanitized.charAt(0);
            if (first == '=' || first == '+' || first == '-' || first == '@') {
                sanitized = "'" + sanitized;
            }
        }
        boolean needsQuotes = sanitized.contains(",") || sanitized.contains("\"")
                || sanitized.contains("\n") || sanitized.contains("\r");
        if (needsQuotes) {
            return "\"" + sanitized.replace("\"", "\"\"") + "\"";
        }
        return sanitized;
    }
}

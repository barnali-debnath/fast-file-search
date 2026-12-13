package com.search;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.stream.Stream;

public class FileScanner {
    public record TokenHit(String word, String filePath, int lineNumber) {}

    public List<TokenHit> scanDirectory(Path rootDir) throws IOException {
        return scanDirectory(rootDir, Collections.emptySet());
    }

    public List<TokenHit> scanDirectory(Path rootDir, Set<String> allowedExtensions) throws IOException {
        if (!Files.isDirectory(rootDir)) {
            throw new IllegalArgumentException("Invalid directory: " + rootDir);
        }

        List<TokenHit> hits = new ArrayList<>();
        try (Stream<Path> paths = Files.walk(rootDir)) {
            for (Path path : paths.filter(Files::isRegularFile).toList()) {
                if (matchesExtension(path, allowedExtensions)) {
                    scanSingleFile(path, hits);
                }
            }
        }
        return hits;
    }

    private boolean matchesExtension(Path path, Set<String> allowedExtensions) {
        if (allowedExtensions == null || allowedExtensions.isEmpty()) {
            return true;
        }
        String fileName = path.getFileName().toString().toLowerCase(Locale.ROOT);
        for (String ext : allowedExtensions) {
            String normalized = ext.startsWith(".") ? ext.toLowerCase(Locale.ROOT) : "." + ext.toLowerCase(Locale.ROOT);
            if (fileName.endsWith(normalized)) {
                return true;
            }
        }
        return false;
    }

    private void scanSingleFile(Path file, List<TokenHit> hits) {
        try (BufferedReader reader = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
            String line;
            int lineNumber = 0;
            while ((line = reader.readLine()) != null) {
                lineNumber++;
                for (String token : line.split("[^a-zA-Z0-9_]+")) {
                    if (!token.isEmpty()) {
                        hits.add(new TokenHit(token.toLowerCase(Locale.ROOT), file.toString(), lineNumber));
                    }
                }
            }
        } catch (IOException e) {
            System.err.printf("Warning: skipping unreadable file '%s' (%s)%n", file, e.getMessage());
        }
    }
}
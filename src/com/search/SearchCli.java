package com.search;

import java.nio.file.Path;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

public class SearchCli {
    public static void main(String[] args) throws Exception {
        String dirArg = null;
        String queryArg = null;
        String modeArg = "exact";
        Set<String> extFilter = Collections.emptySet();

        for (int i = 0; i < args.length - 1; i++) {
            if ("--dir".equals(args[i])) {
                dirArg = args[i + 1];
            } else if ("--query".equals(args[i])) {
                queryArg = args[i + 1];
            } else if ("--mode".equals(args[i])) {
                modeArg = args[i + 1].toLowerCase(Locale.ROOT);
            } else if ("--ext".equals(args[i])) {
                extFilter = Arrays.stream(args[i + 1].split(","))
                        .map(String::trim)
                        .filter(s -> !s.isEmpty())
                        .collect(Collectors.toSet());
            }
        }

        if (dirArg == null || queryArg == null) {
            System.err.println("Usage: SearchCli --dir <path> --query <word> [--mode exact|prefix] [--ext log,txt]");
            System.exit(1);
        }

        long buildStart = System.nanoTime();
        FileScanner scanner = new FileScanner();
        InvertedIndex index = new InvertedIndex();

        for (FileScanner.TokenHit hit : scanner.scanDirectory(Path.of(dirArg), extFilter)) {
            index.add(hit);
        }
        double buildMs = (System.nanoTime() - buildStart) / 1_000_000.0;

        long queryStart = System.nanoTime();
        List<FileScanner.TokenHit> results = "prefix".equals(modeArg)
                ? index.searchPrefix(queryArg, 20)
                : index.searchExact(queryArg);
        double queryMs = (System.nanoTime() - queryStart) / 1_000_000.0;

        System.out.printf("Indexed %d tokens in %.2f ms%n", index.getTotalTokens(), buildMs);
        System.out.printf("Mode '%s' found %d hit(s) for '%s' in %.3f ms%n", modeArg, results.size(), queryArg, queryMs);

        Map<String, Integer> rankedFiles = index.rankByFileFrequency(results);
        if (!rankedFiles.isEmpty()) {
            System.out.println("\nTop matching files:");
            rankedFiles.forEach((file, count) -> System.out.printf("  %s (%d hit(s))%n", file, count));
        }

        System.out.println("\nLine locations:");
        int limit = Math.min(results.size(), 25);
        for (int i = 0; i < limit; i++) {
            FileScanner.TokenHit hit = results.get(i);
            System.out.printf("  %s:%d%n", hit.filePath(), hit.lineNumber());
        }
    }
}
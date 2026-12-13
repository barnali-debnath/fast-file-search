package com.search;

import java.nio.file.Path;
import java.util.List;

public class SearchCli {
    public static void main(String[] args) throws Exception {
        String dirArg = null;
        String queryArg = null;

        for (int i = 0; i < args.length - 1; i++) {
            if ("--dir".equals(args[i])) {
                dirArg = args[i + 1];
            } else if ("--query".equals(args[i])) {
                queryArg = args[i + 1];
            }
        }

        if (dirArg == null || queryArg == null) {
            System.err.println("Usage: SearchCli --dir <path> --query <word>");
            System.exit(1);//exits with status code 1
        }

        long buildStart = System.nanoTime();
        FileScanner scanner = new FileScanner();
        InvertedIndex index = new InvertedIndex();

        for (FileScanner.TokenHit hit : scanner.scanDirectory(Path.of(dirArg))) {
            index.add(hit);
        }
        double buildMs = (System.nanoTime() - buildStart) / 1_000_000.0;

        long queryStart = System.nanoTime();
        List<FileScanner.TokenHit> results = index.searchExact(queryArg);
        double queryMs = (System.nanoTime() - queryStart) / 1_000_000.0;

        System.out.printf("Indexed %d tokens in %.2f ms%n", index.getTotalTokens(), buildMs);
        System.out.printf("Found %d match(es) for '%s' in %.3f ms%n", results.size(), queryArg, queryMs);

        int limit = Math.min(results.size(), 25);
        for (int i = 0; i < limit; i++) {
            FileScanner.TokenHit hit = results.get(i);
            System.out.printf("  %s:%d%n", hit.filePath(), hit.lineNumber());
        }
    }
}
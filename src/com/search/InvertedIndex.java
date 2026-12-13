package com.search;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class InvertedIndex {
    private final Map<String, List<FileScanner.TokenHit>> index = new HashMap<>();
    private int totalTokens = 0;

    public void add(FileScanner.TokenHit hit) {
        index.computeIfAbsent(hit.word(), k -> new ArrayList<>()).add(hit);
        totalTokens++;
    }

    public List<FileScanner.TokenHit> searchExact(String query) {
        if (query == null || query.isBlank()) {//guards against null or blank query
            return Collections.emptyList();
        }
        return index.getOrDefault(query.trim().toLowerCase(Locale.ROOT), Collections.emptyList());//trim() matches how tokens were stored during indexing
    }

    public int getTotalTokens() {
        return totalTokens;
    }
}

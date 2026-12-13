package com.search;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class InvertedIndex {
    private final Map<String, List<FileScanner.TokenHit>> index = new HashMap<>();
    private final Trie trie = new Trie();
    private int totalTokens = 0;

    public void add(FileScanner.TokenHit hit) {
        index.computeIfAbsent(hit.word(), k -> new ArrayList<>()).add(hit);
        trie.insert(hit.word());
        totalTokens++;
    }

    public List<FileScanner.TokenHit> searchExact(String query) {
        if (query == null || query.isBlank()) {
            return Collections.emptyList();
        }
        return index.getOrDefault(query.trim().toLowerCase(Locale.ROOT), Collections.emptyList());
    }

    public List<FileScanner.TokenHit> searchPrefix(String prefix, int maxWords) {
        List<String> words = trie.wordsWithPrefix(prefix, maxWords);
        List<FileScanner.TokenHit> combined = new ArrayList<>();
        for (String w : words) {
            combined.addAll(index.getOrDefault(w, Collections.emptyList()));
        }
        return combined;
    }

    public Map<String, Integer> rankByFileFrequency(List<FileScanner.TokenHit> hits) {
        Map<String, Integer> counts = new HashMap<>();
        for (FileScanner.TokenHit hit : hits) {
            counts.merge(hit.filePath(), 1, Integer::sum);
        }

        var sorted = new ArrayList<>(counts.entrySet());
        sorted.sort((a, b) -> Integer.compare(b.getValue(), a.getValue()));
        
        Map<String, Integer> ranked = new LinkedHashMap<>();
        for (Map.Entry<String, Integer> entry : sorted) {
            ranked.put(entry.getKey(), entry.getValue());
        }
        return ranked;
    }

    public int getTotalTokens() {
        return totalTokens;
    }
}
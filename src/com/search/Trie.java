package com.search;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class Trie {
    private static class TrieNode {
        Map<Character, TrieNode> children = new HashMap<>();
        boolean isWord = false;
    }
    private final TrieNode root = new TrieNode();

    public void insert(String word){
        if (word == null || word.isBlank()) {
            return;
        }
        TrieNode curr = root;
        for (char ch : word.toLowerCase(Locale.ROOT).toCharArray()) {
            curr = curr.children.computeIfAbsent(ch, k -> new TrieNode());
        }
        curr.isWord = true;
    }

    public List<String> wordsWithPrefix(String prefix, int maxWords) {
        List<String> matches = new ArrayList<>();
        if (prefix == null || prefix.isBlank() || maxWords <= 0) {
            return matches;
        }

        String normalized = prefix.trim().toLowerCase(Locale.ROOT);
        TrieNode curr = root;
        for (char ch : normalized.toCharArray()) {
            curr = curr.children.get(ch);
            if (curr == null) {
                return matches;
            }
        }

        collectWords(curr, new StringBuilder(normalized), matches, maxWords);
        return matches;
    }

    private void collectWords(TrieNode node, StringBuilder sb, List<String> out, int maxWords) {
        if (out.size() >= maxWords) {
            return;
        }
        if (node.isWord) {
            out.add(sb.toString());
        }
        for (Map.Entry<Character, TrieNode> entry : node.children.entrySet()) {
            if (out.size() >= maxWords) {
                break;
            }
            sb.append(entry.getKey());
            collectWords(entry.getValue(), sb, out, maxWords);
            sb.deleteCharAt(sb.length() - 1);
        }
    }
}

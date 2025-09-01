package com.expensetracker.dsa;

import java.util.*;

/**
 * Trie data structure for fast expense search with auto-suggestions
 * Time Complexity: O(k) for search where k is the length of search term
 * Space Complexity: O(ALPHABET_SIZE * k * n) where n is number of words
 */
public class Trie {
    
    private static final int ALPHABET_SIZE = 128; // ASCII characters
    
    private TrieNode root;
    
    public Trie() {
        root = new TrieNode();
    }
    
    /**
     * Insert a word into the trie
     * Time Complexity: O(k) where k is the length of the word
     */
    public void insert(String word) {
        if (word == null || word.trim().isEmpty()) {
            return;
        }
        
        word = word.toLowerCase().trim();
        TrieNode current = root;
        
        for (char c : word.toCharArray()) {
            int index = c;
            if (current.children[index] == null) {
                current.children[index] = new TrieNode();
            }
            current = current.children[index];
        }
        
        current.isEndOfWord = true;
        current.word = word;
    }
    
    /**
     * Search for a word in the trie
     * Time Complexity: O(k) where k is the length of the word
     */
    public boolean search(String word) {
        if (word == null || word.trim().isEmpty()) {
            return false;
        }
        
        word = word.toLowerCase().trim();
        TrieNode current = root;
        
        for (char c : word.toCharArray()) {
            int index = c;
            if (current.children[index] == null) {
                return false;
            }
            current = current.children[index];
        }
        
        return current.isEndOfWord;
    }
    
    /**
     * Check if any word starts with the given prefix
     * Time Complexity: O(k) where k is the length of the prefix
     */
    public boolean startsWith(String prefix) {
        if (prefix == null || prefix.trim().isEmpty()) {
            return false;
        }
        
        prefix = prefix.toLowerCase().trim();
        TrieNode current = root;
        
        for (char c : prefix.toCharArray()) {
            int index = c;
            if (current.children[index] == null) {
                return false;
            }
            current = current.children[index];
        }
        
        return true;
    }
    
    /**
     * Get all words that start with the given prefix
     * Time Complexity: O(k + m) where k is prefix length and m is number of matching words
     */
    public List<String> getWordsWithPrefix(String prefix) {
        List<String> result = new ArrayList<>();
        
        if (prefix == null || prefix.trim().isEmpty()) {
            return result;
        }
        
        prefix = prefix.toLowerCase().trim();
        TrieNode current = root;
        
        // Navigate to the end of the prefix
        for (char c : prefix.toCharArray()) {
            int index = c;
            if (current.children[index] == null) {
                return result; // No words with this prefix
            }
            current = current.children[index];
        }
        
        // Collect all words from this node
        collectWords(current, result);
        
        return result;
    }
    
    /**
     * Get suggestions for auto-complete
     * Time Complexity: O(k + m) where k is prefix length and m is number of suggestions
     */
    public List<String> getSuggestions(String prefix, int maxSuggestions) {
        List<String> suggestions = getWordsWithPrefix(prefix);
        
        // Sort by relevance (you can implement custom sorting logic here)
        suggestions.sort(String::compareTo);
        
        // Limit the number of suggestions
        if (suggestions.size() > maxSuggestions) {
            suggestions = suggestions.subList(0, maxSuggestions);
        }
        
        return suggestions;
    }
    
    /**
     * Get all words in the trie
     * Time Complexity: O(n) where n is total number of words
     */
    public List<String> getAllWords() {
        List<String> words = new ArrayList<>();
        collectWords(root, words);
        return words;
    }
    
    /**
     * Remove a word from the trie
     * Time Complexity: O(k) where k is the length of the word
     */
    public boolean remove(String word) {
        if (word == null || word.trim().isEmpty()) {
            return false;
        }
        
        word = word.toLowerCase().trim();
        return removeHelper(root, word, 0);
    }
    
    /**
     * Clear all words from the trie
     */
    public void clear() {
        root = new TrieNode();
    }
    
    /**
     * Get the total number of words in the trie
     */
    public int size() {
        return countWords(root);
    }
    
    // Helper methods
    private void collectWords(TrieNode node, List<String> words) {
        if (node == null) {
            return;
        }
        
        if (node.isEndOfWord) {
            words.add(node.word);
        }
        
        for (int i = 0; i < ALPHABET_SIZE; i++) {
            if (node.children[i] != null) {
                collectWords(node.children[i], words);
            }
        }
    }
    
    private boolean removeHelper(TrieNode node, String word, int index) {
        if (node == null) {
            return false;
        }
        
        if (index == word.length()) {
            if (!node.isEndOfWord) {
                return false;
            }
            node.isEndOfWord = false;
            node.word = null;
            return isNodeEmpty(node);
        }
        
        char c = word.charAt(index);
        int charIndex = c;
        
        if (node.children[charIndex] == null) {
            return false;
        }
        
        boolean shouldDeleteChild = removeHelper(node.children[charIndex], word, index + 1);
        
        if (shouldDeleteChild) {
            node.children[charIndex] = null;
            return isNodeEmpty(node);
        }
        
        return false;
    }
    
    private boolean isNodeEmpty(TrieNode node) {
        for (int i = 0; i < ALPHABET_SIZE; i++) {
            if (node.children[i] != null) {
                return false;
            }
        }
        return true;
    }
    
    private int countWords(TrieNode node) {
        if (node == null) {
            return 0;
        }
        
        int count = node.isEndOfWord ? 1 : 0;
        
        for (int i = 0; i < ALPHABET_SIZE; i++) {
            if (node.children[i] != null) {
                count += countWords(node.children[i]);
            }
        }
        
        return count;
    }
    
    // Trie Node class
    private static class TrieNode {
        TrieNode[] children;
        boolean isEndOfWord;
        String word;
        
        TrieNode() {
            children = new TrieNode[ALPHABET_SIZE];
            isEndOfWord = false;
            word = null;
        }
    }
}

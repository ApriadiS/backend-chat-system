package com.apriadisalim.backend.chat.system.service;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class FilterService {

    private final List<String> badWords;

    public FilterService() {
        this.badWords = new ArrayList<>();
        loadBadWordsFromEnv();
    }

    private void loadBadWordsFromEnv() {
        try (BufferedReader reader = new BufferedReader(new FileReader(".env"))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.startsWith("BAD_WORDS=")) {
                    String val = line.split("=")[1];
                    
                    String[] wordsArray = val.split(",");
                    
                    for (String word : wordsArray) {
                        badWords.add(word.trim().toLowerCase());
                    }
                    System.out.println("[INFO] Filter bad words dimuat: " + badWords.size() + " kata.");
                }
            }
        } catch (IOException e) {
            System.err.println("[WARN] File .env gagal dibaca. Menggunakan filter bawaan.");
            String[] defaultWords = {"jelek", "bodoh", "kasar", "toxic"};
            for (String word : defaultWords) {
                badWords.add(word);
            }
        }
    }

    public boolean containsBadWords(String message) {
        String lowerCaseMessage = message.toLowerCase();
        for (String word : badWords) {
            if (!word.isEmpty() && lowerCaseMessage.contains(word)) {
                return true; 
            }
        }
        return false;
    }
}
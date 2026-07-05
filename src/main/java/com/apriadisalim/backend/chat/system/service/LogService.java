
package com.apriadisalim.backend.chat.system.service;

import java.io.FileWriter;
import java.io.IOException;

public class LogService {
    private final String logFileName = "chat_history.txt";

    public void writeLog(String logText) {
        writeLog("INFO", logText);
    }

    public void writeLog(String level, String logText) {
        String formattedLog = "[" + level + "] " + logText;
        try (FileWriter writer = new FileWriter(logFileName, true)) {
            writer.write(formattedLog + "\n");
        } catch (IOException e) {
            System.err.println("[ERROR] Gagal menulis log berkas: " + e.getMessage());
        }
    }
}

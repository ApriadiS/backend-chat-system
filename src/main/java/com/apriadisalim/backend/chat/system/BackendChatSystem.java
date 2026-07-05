package com.apriadisalim.backend.chat.system;

import com.apriadisalim.backend.chat.system.model.ChatPayload;
import com.apriadisalim.backend.chat.system.model.Message;
import com.apriadisalim.backend.chat.system.model.SystemMessage;
import com.apriadisalim.backend.chat.system.model.TextMessage;
import com.apriadisalim.backend.chat.system.service.FilterService;
import com.apriadisalim.backend.chat.system.service.LogService;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.javalin.Javalin;
import io.javalin.websocket.WsContext;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;

public class BackendChatSystem {

    private static final Map<String, WsContext> onlineUsers = new ConcurrentHashMap<>(); 
    private static final Map<WsContext, String> sessionUserMap = new ConcurrentHashMap<>(); 
    private static final Map<WsContext, String> sessionUsernameMap = new ConcurrentHashMap<>();

    private static List<String> allowedOrigins = new ArrayList<>();
    
    private static final FilterService filterService = new FilterService();
    private static final LogService logService = new LogService();
    private static final ObjectMapper objectMapper = new ObjectMapper()
            .setPropertyNamingStrategy(com.fasterxml.jackson.databind.PropertyNamingStrategies.SNAKE_CASE);

    private static void loadEnv() {
        try (BufferedReader reader = new BufferedReader(new FileReader(".env"))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.startsWith("ALLOWED_ORIGINS=")) {
                    String val = line.split("=")[1];
                    
                    String[] originsArray = val.split(","); 
                    
                    for (String origin : originsArray) {
                        allowedOrigins.add(origin.trim());
                    }
                    System.out.println("[INFO] Allowed origins dimuat: " + allowedOrigins);
                }
            }
        } catch (IOException e) {
            System.err.println("[WARN] File .env tidak ditemukan, menggunakan default.");
        }
    }

    public static void main(String[] args) {
        loadEnv();      

        Javalin app = Javalin.create(config -> {
            config.bundledPlugins.enableCors(cors -> {
                if (!allowedOrigins.isEmpty()) {
                    cors.addRule(it -> {
                        String firstOrigin = allowedOrigins.get(0);
                        String[] restOrigins = allowedOrigins.subList(1, allowedOrigins.size()).toArray(new String[0]);
                        it.allowHost(firstOrigin, restOrigins);
                    });
                }
            });
        }).start(7070);

        System.out.println("[INFO] Chat Backend berjalan di port 7070...");


        Thread consoleThread = new Thread(() -> {
            java.util.Scanner scanner = new java.util.Scanner(System.in);
            System.out.println("[SYSTEM] Ketik 'exit' untuk menghentikan server, atau 'users' untuk melihat daftar user online.");
            while (true) {
                try {
                    if (scanner.hasNextLine()) {
                        String input = scanner.nextLine().trim();
                        if ("exit".equalsIgnoreCase(input)) {
                            System.out.println("[SYSTEM] Mematikan WebSocket server...");
                            app.stop();
                            System.exit(0);
                        } else if ("users".equalsIgnoreCase(input)) {
                            System.out.println("[SYSTEM] Jumlah pengguna online: " + onlineUsers.size());
                            for (Map.Entry<String, WsContext> entry : onlineUsers.entrySet()) {
                                String uId = entry.getKey();
                                WsContext ctx = entry.getValue();
                                String uName = sessionUsernameMap.get(ctx);
                                System.out.println(" - UserID: " + uId + " | Username: " + uName);
                            }
                        } else {
                            System.out.println("[SYSTEM] Perintah '" + input + "' tidak dikenali. Ketik 'exit' atau 'users'.");
                        }
                    } else {
                        System.out.println("[SYSTEM] Terminal interaktif tidak terdeteksi. Console listener dimatikan.");
                        break; 
                    }
                } catch (Exception e) {
                    System.err.println("[ERROR] Terjadi kesalahan pada pembacaan konsol: " + e.getMessage());
                }
            }
        });
        consoleThread.setDaemon(true);
        consoleThread.start();

        app.ws("/chat", ws -> {
            
            ws.onConnect(ctx -> {
                String origin = ctx.header("Origin");
                boolean isAllowedOrigin = origin != null && allowedOrigins.contains(origin);
                if (!isAllowedOrigin) {
                    ctx.closeSession(403, "Forbidden");
                    return;
                }

                String userId = ctx.queryParam("userId");
                String username = ctx.queryParam("username");
                
                if (userId == null || username == null || userId.trim().isEmpty() || username.trim().isEmpty()) {
                    ctx.closeSession(4001, "Unauthorized: Data tidak lengkap");
                    return;
                }
                
                onlineUsers.put(userId, ctx);
                sessionUserMap.put(ctx, userId);
                sessionUsernameMap.put(ctx, username);
                
                Message joinMessage = new SystemMessage(username + " bergabung ke obrolan", getCurrentTime());
                broadcastToAll(null, joinMessage);
            });

            ws.onMessage(ctx -> {
                try {
                    String rawJson = ctx.message();
                    String senderId = sessionUserMap.get(ctx);
                    String senderName = sessionUsernameMap.get(ctx); 

                    ChatPayload payload = objectMapper.readValue(rawJson, ChatPayload.class);

                    if ("system_action".equals(payload.getChatType())) {
                        handleSystemAction(payload.getReceiverId(), payload.getMemberIds(), ctx);
                        return;
                    }

                    if (filterService.containsBadWords(payload.getContent())) {
                        ctx.send("system:error:[SYSTEM] Pesan diblokir karena mengandung kata sensitif.");
                        return;
                    }

                    Message textMessage = new TextMessage(senderName, payload.getContent(), getCurrentTime());

                    switch (payload.getChatType()) {
                        case "private" -> sendPrivate(senderId, payload.getReceiverId(), textMessage);
                        case "broadcast" -> broadcastToAll(ctx, textMessage);
                        case "group" -> sendToGroup(payload.getReceiverId(), payload.getMemberIds(), ctx, textMessage);
                    }
                } catch (JsonProcessingException e) {
                    ctx.send("system:error:[SYSTEM] Gagal memproses format payload JSON.");
                }
            });

            ws.onClose(ctx -> {
                String userId = sessionUserMap.get(ctx);
                String username = sessionUsernameMap.get(ctx);
                
                if (userId != null) {
                    onlineUsers.remove(userId);
                    sessionUserMap.remove(ctx);
                    sessionUsernameMap.remove(ctx);
                    
                    Message leaveMessage = new SystemMessage(username + " keluar dari obrolan", getCurrentTime());
                    broadcastToAll(null, leaveMessage);
                }
            });
        });
    }

    private static void sendPrivate(String senderId, String receiverId, Message message) {
        WsContext receiverCtx = onlineUsers.get(receiverId);
        String output = message.getFormattedMessage(); 
        String wsPayload = "private:" + senderId + ":" + output;
        
        if (receiverCtx != null && receiverCtx.session.isOpen()) {
            receiverCtx.send(wsPayload);
        }
        logService.writeLog(output);
    }

    private static void broadcastToAll(WsContext senderCtx, Message message) {
        String output = message.getFormattedMessage();
        String wsPayload = "broadcast:all:" + output;
        
        onlineUsers.values().stream()
                .filter(ctx -> ctx.session.isOpen() && (senderCtx == null || !ctx.equals(senderCtx)))
                .forEach(ctx -> ctx.send(wsPayload));

        logService.writeLog(output);
    }

    private static void sendToGroup(String groupId, List<String> memberIds, WsContext senderCtx, Message message) {
        if (memberIds == null || memberIds.isEmpty()) return;

        String output = message.getFormattedMessage();
        String wsPayload = "group:" + groupId + ":" + output;
        
        onlineUsers.entrySet().stream()
                .filter(entry -> entry.getValue().session.isOpen() && !entry.getValue().equals(senderCtx))
                .filter(entry -> memberIds.contains(entry.getKey())) 
                .forEach(entry -> entry.getValue().send(wsPayload));

        logService.writeLog(output);
    }

    private static void handleSystemAction(String action, List<String> targetIds, WsContext senderCtx) {
        if (targetIds == null || targetIds.isEmpty()) return;
        
        String actionPayload = "system_action:" + action;
        
        onlineUsers.entrySet().stream()
                .filter(entry -> entry.getValue().session.isOpen() && !entry.getValue().equals(senderCtx))
                .filter(entry -> targetIds.contains(entry.getKey()))
                .forEach(entry -> entry.getValue().send(actionPayload));
    }

    private static String getCurrentTime() {
        return LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss"));
    }
}
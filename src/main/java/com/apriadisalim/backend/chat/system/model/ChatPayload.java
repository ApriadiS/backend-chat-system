package com.apriadisalim.backend.chat.system.model;

import java.util.List;

public class ChatPayload {
    private String chatType;   
    private String receiverId; 
    private String content;     
    private List<String> memberIds; 

    public String getChatType() { 
        return chatType; 
    }
    
    public void setChatType(String chatType) { 
        this.chatType = chatType; 
    }
    
    public String getReceiverId() { 
        return receiverId; 
    }
    
    public void setReceiverId(String receiverId) { 
        this.receiverId = receiverId; 
    }
    
    public String getContent() { 
        return content; 
    }
    
    public void setContent(String content) { 
        this.content = content; 
    }
    
    public List<String> getMemberIds() { 
        return memberIds; 
    }
    
    public void setMemberIds(List<String> memberIds) { 
        this.memberIds = memberIds; 
    }
}

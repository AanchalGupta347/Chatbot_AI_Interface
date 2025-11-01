
package com.example.Chatbot.Model;

public class ChatMessage {
    private String message;
    private String companyUrl;

    public ChatMessage() {}

    public ChatMessage(String message, String companyUrl) {
        this.message = message;
        this.companyUrl = companyUrl;
    }

    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }

    public String getCompanyUrl() { return companyUrl; }
    public void setCompanyUrl(String companyUrl) { this.companyUrl = companyUrl; }
}
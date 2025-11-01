package com.example.Chatbot.Model;

public class ChatResponse {
    private String response;
    private boolean success;
    private String error;

    public ChatResponse(String response) {
        this.response = response;
        this.success = true;
    }

    public ChatResponse(String response, boolean success) {
        this.response = response;
        this.success = success;
    }

    public static ChatResponse error(String error) {
        ChatResponse chatResponse = new ChatResponse("", false);
        chatResponse.setError(error);
        return chatResponse;
    }


    public String getResponse() { return response; }
    public void setResponse(String response) { this.response = response; }

    public boolean isSuccess() { return success; }
    public void setSuccess(boolean success) { this.success = success; }

    public String getError() { return error; }
    public void setError(String error) { this.error = error; }
}
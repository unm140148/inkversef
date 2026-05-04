package com.example.inkverse.model;

public class UpdateStoryRequest {
    private int story_id;
    private String content;
    private String status;

    public UpdateStoryRequest(int story_id, String content, String status) {
        this.story_id = story_id;
        this.content = content;
        this.status = status;
    }

    public int getStoryId() {
        return story_id;
    }

    public void setStoryId(int story_id) {
        this.story_id = story_id;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}
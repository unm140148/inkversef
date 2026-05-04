package com.example.inkverse;

public class

DraftModel {

    private int id;
    private String title;
    private String content;
    private String createdAt;

    public DraftModel(int id, String title, String content, String createdAt) {
        this.id = id;
        this.title = title;
        this.content = content;
        this.createdAt = createdAt;
    }

    public int getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getContent() {
        return content;
    }

    public String getCreatedAt() {
        return createdAt;
    }
}

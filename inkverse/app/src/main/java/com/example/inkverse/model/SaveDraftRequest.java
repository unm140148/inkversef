package com.example.inkverse.model;

import java.util.List;

public class SaveDraftRequest {
    private int user_id;
    private String title;
    private String content;
    private List<Integer> genre_ids;
    private String image_path;

    public SaveDraftRequest(int user_id, String title, String content, List<Integer> genre_ids) {
        this.user_id = user_id;
        this.title = title;
        this.content = content;
        this.genre_ids = genre_ids;
    }

    public SaveDraftRequest(int user_id, String title, String content, List<Integer> genre_ids, String image_path) {
        this.user_id = user_id;
        this.title = title;
        this.content = content;
        this.genre_ids = genre_ids;
        this.image_path = image_path;
    }

    public int getUserId() {
        return user_id;
    }

    public void setUserId(int user_id) {
        this.user_id = user_id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public List<Integer> getGenreIds() {
        return genre_ids;
    }

    public void setGenreIds(List<Integer> genre_ids) {
        this.genre_ids = genre_ids;
    }

    public String getImagePath() {
        return image_path;
    }

    public void setImagePath(String image_path) {
        this.image_path = image_path;
    }
}

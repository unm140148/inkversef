package com.example.inkverse;

public class Bookmodel {
    private int id;
    private String title;
    private String author;
    private int image;
    private String description;
    private String genre;
    private int progress;

    public Bookmodel(int id, String title, String author, int image, String description, String genre, int progress) {
        this.id = id;
        this.title = title;
        this.author = author;
        this.image = image;
        this.description = description;
        this.genre = genre;
        this.progress = progress;
    }

    // Overloaded constructor for books without progress
    public Bookmodel(int id, String title, String author, int image, String description, String genre) {
        this(id, title, author, image, description, genre, 0);
    }

    // Legacy constructor for backward compatibility
    public Bookmodel(String title, String author, int image, String description, String genre, int progress) {
        this(0, title, author, image, description, genre, progress);
    }

    // Legacy constructor for backward compatibility
    public Bookmodel(String title, String author, int image, String description, String genre) {
        this(0, title, author, image, description, genre, 0);
    }

    public int getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getAuthor() {
        return author;
    }

    public int getImage() {
        return image;
    }

    public String getDescription() {
        return description;
    }

    public String getGenre() {
        return genre;
    }

    public int getProgress() {
        return progress;
    }
}

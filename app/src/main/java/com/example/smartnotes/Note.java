package com.example.smartnotes;

public class Note {
    public String id;
    public String title;
    public String content;
    public String date;

    // Constructeur vide OBLIGATOIRE pour Firebase
    public Note() {}

    public Note(String id, String title, String content, String date) {
        this.id = id;
        this.title = title;
        this.content = content;
        this.date = date; 
    }
}
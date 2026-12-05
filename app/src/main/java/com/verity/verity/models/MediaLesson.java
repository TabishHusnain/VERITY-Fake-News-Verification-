package com.verity.verity.models;

import java.io.Serializable;
import java.util.List;

public class MediaLesson implements Serializable {
    private String id;
    private String title;
    private String subtitle;
    private String duration;
    private String category;
    private String content;
    private List<String> keyTakeaways;

    public MediaLesson() {}

    public MediaLesson(String id, String title, String subtitle, String duration, String category, String content, List<String> keyTakeaways) {
        this.id = id;
        this.title = title;
        this.subtitle = subtitle;
        this.duration = duration;
        this.category = category;
        this.content = content;
        this.keyTakeaways = keyTakeaways;
    }

    public String getId() { return id; }
    public String getTitle() { return title; }
    public String getSubtitle() { return subtitle; }
    public String getDuration() { return duration; }
    public String getCategory() { return category; }
    public String getContent() { return content; }
    public List<String> getKeyTakeaways() { return keyTakeaways; }
}

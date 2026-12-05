package com.verity.verity.models;

import java.io.Serializable;

public class EvidenceSource implements Serializable {
    public enum Stance { SUPPORTS, CONTRADICTS, CONTEXT }

    private String id;
    private String title;
    private String publisher;
    private String url;
    private String publishedDate;
    private Stance stance;
    private String summary;
    private String reliabilityNotes;

    public EvidenceSource() {}

    public EvidenceSource(String id, String title, String publisher, String url, String publishedDate, Stance stance, String summary, String reliabilityNotes) {
        this.id = id;
        this.title = title;
        this.publisher = publisher;
        this.url = url;
        this.publishedDate = publishedDate;
        this.stance = stance;
        this.summary = summary;
        this.reliabilityNotes = reliabilityNotes;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getPublisher() { return publisher; }
    public void setPublisher(String publisher) { this.publisher = publisher; }

    public String getUrl() { return url; }
    public void setUrl(String url) { this.url = url; }

    public String getPublishedDate() { return publishedDate; }
    public void setPublishedDate(String publishedDate) { this.publishedDate = publishedDate; }

    public Stance getStance() { return stance; }
    public void setStance(Stance stance) { this.stance = stance; }

    public String getSummary() { return summary; }
    public void setSummary(String summary) { this.summary = summary; }

    public String getReliabilityNotes() { return reliabilityNotes; }
    public void setReliabilityNotes(String reliabilityNotes) { this.reliabilityNotes = reliabilityNotes; }
}

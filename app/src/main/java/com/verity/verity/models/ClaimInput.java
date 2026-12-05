package com.verity.verity.models;

import java.io.Serializable;

public class ClaimInput implements Serializable {
    public enum InputType { TEXT, URL, IMAGE_OCR }

    private String rawInput;
    private InputType type;
    private String imageUrl;
    private long timestamp;

    public ClaimInput() {}

    public ClaimInput(String rawInput, InputType type, String imageUrl, long timestamp) {
        this.rawInput = rawInput;
        this.type = type;
        this.imageUrl = imageUrl;
        this.timestamp = timestamp;
    }

    public String getRawInput() { return rawInput; }
    public void setRawInput(String rawInput) { this.rawInput = rawInput; }

    public InputType getType() { return type; }
    public void setType(InputType type) { this.type = type; }

    public String getImageUrl() { return imageUrl; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }

    public long getTimestamp() { return timestamp; }
    public void setTimestamp(long timestamp) { this.timestamp = timestamp; }
}

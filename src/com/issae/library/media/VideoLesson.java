package com.issae.library.media;

import com.issae.library.core.Media;
import com.issae.library.statistics.MediaVisitor;

/**
 * Represents a video lesson resource in the library.
 * 
 * Concrete Product in the Factory Method pattern.
 * Video lessons are multimedia resources with duration, resolution, and streaming support.
 * 
 * @author ISSAE-Cnam Development Team
 * @version 1.0
 */
public class VideoLesson extends Media {
    
    private static final long serialVersionUID = 1L;
    
    /** Duration of the video in seconds */
    private int durationSeconds;
    
    /** Video resolution (e.g., "1080p", "720p", "4K") */
    private String resolution;
    
    /** Video format (MP4, AVI, MKV, etc.) */
    private String format;
    
    /** Indicates if subtitles are available */
    private boolean hasSubtitles;
    
    /** Language of the video content */
    private String language;
    
    /** Indicates if the video supports streaming */
    private boolean streamingEnabled;
    
    /**
     * Creates a new VideoLesson with the specified attributes.
     * 
     * @param title Video title
     * @param author Video instructor/creator
     * @param description Brief description
     * @param durationSeconds Duration in seconds
     * @param resolution Video resolution
     */
    public VideoLesson(String title, String author, String description,
                       int durationSeconds, String resolution) {
        super(title, author, description);
        this.durationSeconds = durationSeconds;
        this.resolution = resolution;
        this.format = "MP4";
        this.hasSubtitles = false;
        this.language = "French";
        this.streamingEnabled = true;
    }
    
    /**
     * Creates a VideoLesson with explicit ID (for import/deserialization).
     */
    public VideoLesson(String id, String title, String author, String description,
                       int durationSeconds, String resolution) {
        super(id, title, author, description);
        this.durationSeconds = durationSeconds;
        this.resolution = resolution;
        this.format = "MP4";
        this.hasSubtitles = false;
        this.language = "French";
        this.streamingEnabled = true;
    }
    
    @Override
    public String getMediaType() {
        return "Video Lesson";
    }
    
    @Override
    public String getTypeSpecificInfo() {
        StringBuilder sb = new StringBuilder();
        sb.append("Duration: ").append(formatDuration()).append("\n");
        sb.append("Resolution: ").append(resolution).append("\n");
        sb.append("Format: ").append(format).append("\n");
        sb.append("Language: ").append(language).append("\n");
        sb.append("Subtitles: ").append(hasSubtitles ? "Available" : "Not available").append("\n");
        sb.append("Streaming: ").append(streamingEnabled ? "Enabled" : "Disabled").append("\n");
        return sb.toString();
    }
    
    @Override
    public void open() {
        System.out.println("Playing video lesson: " + getTitle());
        System.out.println("Duration: " + formatDuration() + ", Resolution: " + resolution);
        // In a real implementation, this would open a video player
    }
    
    @Override
    public void accept(MediaVisitor visitor) {
        visitor.visit(this);
    }
    
    /**
     * Formats duration as HH:MM:SS or MM:SS.
     */
    public String formatDuration() {
        int hours = durationSeconds / 3600;
        int minutes = (durationSeconds % 3600) / 60;
        int seconds = durationSeconds % 60;
        
        if (hours > 0) {
            return String.format("%d:%02d:%02d", hours, minutes, seconds);
        }
        return String.format("%d:%02d", minutes, seconds);
    }
    
    /**
     * Gets the duration in minutes (rounded).
     */
    public int getDurationMinutes() {
        return (durationSeconds + 30) / 60;
    }
    
    // ==================== Getters and Setters ====================
    
    public int getDurationSeconds() {
        return durationSeconds;
    }
    
    public void setDurationSeconds(int durationSeconds) {
        this.durationSeconds = durationSeconds;
    }
    
    public String getResolution() {
        return resolution;
    }
    
    public void setResolution(String resolution) {
        this.resolution = resolution;
    }
    
    public String getFormat() {
        return format;
    }
    
    public void setFormat(String format) {
        this.format = format;
    }
    
    public boolean hasSubtitles() {
        return hasSubtitles;
    }
    
    public void setHasSubtitles(boolean hasSubtitles) {
        this.hasSubtitles = hasSubtitles;
    }
    
    public String getLanguage() {
        return language;
    }
    
    public void setLanguage(String language) {
        this.language = language;
    }
    
    public boolean isStreamingEnabled() {
        return streamingEnabled;
    }
    
    public void setStreamingEnabled(boolean streamingEnabled) {
        this.streamingEnabled = streamingEnabled;
    }
}

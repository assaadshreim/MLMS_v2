package com.issae.library.media;

import com.issae.library.core.Media;

/**
 * Concrete Factory for creating VideoLesson objects.
 * 
 * Concrete Creator in the Factory Method pattern.
 * Encapsulates the creation logic specific to VideoLesson media.
 * 
 * @author ISSAE-Cnam Development Team
 * @version 1.0
 */
public class VideoLessonFactory extends MediaFactory {
    
    /** Default duration in seconds (30 minutes) */
    private static final int DEFAULT_DURATION = 1800;
    
    /** Default resolution */
    private static final String DEFAULT_RESOLUTION = "1080p";
    
    @Override
    public Media createMedia(String title, String author, String description) {
        return new VideoLesson(title, author, description, DEFAULT_DURATION, DEFAULT_RESOLUTION);
    }
    
    @Override
    public Media createMedia(String title, String author, String description, 
                             Object... additionalParams) {
        int duration = DEFAULT_DURATION;
        String resolution = DEFAULT_RESOLUTION;
        
        // Parse additional parameters if provided
        if (additionalParams.length >= 1 && additionalParams[0] instanceof Integer) {
            duration = (Integer) additionalParams[0];
        }
        if (additionalParams.length >= 2 && additionalParams[1] instanceof String) {
            resolution = (String) additionalParams[1];
        }
        
        VideoLesson video = new VideoLesson(title, author, description, duration, resolution);
        
        // Handle optional format parameter
        if (additionalParams.length >= 3 && additionalParams[2] instanceof String) {
            video.setFormat((String) additionalParams[2]);
        }
        
        // Handle optional subtitles flag
        if (additionalParams.length >= 4 && additionalParams[3] instanceof Boolean) {
            video.setHasSubtitles((Boolean) additionalParams[3]);
        }
        
        // Handle optional language
        if (additionalParams.length >= 5 && additionalParams[4] instanceof String) {
            video.setLanguage((String) additionalParams[4]);
        }
        
        return video;
    }
    
    /**
     * Convenience method to create a VideoLesson with specific parameters.
     * 
     * @param title Video title
     * @param author Video instructor
     * @param description Brief description
     * @param durationSeconds Duration in seconds
     * @param resolution Video resolution
     * @return A new VideoLesson instance
     */
    public VideoLesson createVideoLesson(String title, String author, String description,
                                          int durationSeconds, String resolution) {
        return new VideoLesson(title, author, description, durationSeconds, resolution);
    }
    
    /**
     * Creates a VideoLesson with duration in minutes (convenience method).
     * 
     * @param title Video title
     * @param author Video instructor
     * @param description Brief description
     * @param durationMinutes Duration in minutes
     * @param resolution Video resolution
     * @return A new VideoLesson instance
     */
    public VideoLesson createVideoLessonMinutes(String title, String author, String description,
                                                 int durationMinutes, String resolution) {
        return new VideoLesson(title, author, description, durationMinutes * 60, resolution);
    }
    
    /**
     * Creates a VideoLesson with full configuration.
     * 
     * @param title Video title
     * @param author Video instructor
     * @param description Brief description
     * @param durationSeconds Duration in seconds
     * @param resolution Video resolution
     * @param format Video format
     * @param hasSubtitles Whether subtitles are available
     * @param language Content language
     * @return A fully configured VideoLesson instance
     */
    public VideoLesson createFullVideoLesson(String title, String author, String description,
                                              int durationSeconds, String resolution,
                                              String format, boolean hasSubtitles, String language) {
        VideoLesson video = new VideoLesson(title, author, description, durationSeconds, resolution);
        video.setFormat(format);
        video.setHasSubtitles(hasSubtitles);
        video.setLanguage(language);
        return video;
    }
    
    @Override
    public String getMediaType() {
        return "VideoLesson";
    }
    
    @Override
    public String getMediaTypeDescription() {
        return "Video-based educational content including lectures and tutorials";
    }
    
    @Override
    protected void beforeCreation(String title, String author) {
        System.out.println("[VideoLessonFactory] Creating video lesson: " + title);
    }
    
    @Override
    protected void afterCreation(Media media) {
        System.out.println("[VideoLessonFactory] Video lesson created successfully: " + media.getId());
    }
}

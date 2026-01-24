package com.issae.library.media;

import com.issae.library.core.Media;

/**
 * Concrete Factory for creating Document objects.
 * 
 * Concrete Creator in the Factory Method pattern.
 * Encapsulates the creation logic specific to Document media.
 * 
 * @author ISSAE-Cnam Development Team
 * @version 1.0
 */
public class DocumentFactory extends MediaFactory {
    
    /** Default page count if not specified */
    private static final int DEFAULT_PAGE_COUNT = 1;
    
    /** Default format if not specified */
    private static final String DEFAULT_FORMAT = "PDF";
    
    @Override
    public Media createMedia(String title, String author, String description) {
        return new Document(title, author, description, DEFAULT_PAGE_COUNT, DEFAULT_FORMAT);
    }
    
    @Override
    public Media createMedia(String title, String author, String description, 
                             Object... additionalParams) {
        int pageCount = DEFAULT_PAGE_COUNT;
        String format = DEFAULT_FORMAT;
        
        // Parse additional parameters if provided
        if (additionalParams.length >= 1 && additionalParams[0] instanceof Integer) {
            pageCount = (Integer) additionalParams[0];
        }
        if (additionalParams.length >= 2 && additionalParams[1] instanceof String) {
            format = (String) additionalParams[1];
        }
        
        Document document = new Document(title, author, description, pageCount, format);
        
        // Handle optional file size parameter
        if (additionalParams.length >= 3 && additionalParams[2] instanceof Long) {
            document.setFileSize((Long) additionalParams[2]);
        }
        
        // Handle optional downloadable flag
        if (additionalParams.length >= 4 && additionalParams[3] instanceof Boolean) {
            document.setDownloadable((Boolean) additionalParams[3]);
        }
        
        return document;
    }
    
    /**
     * Convenience method to create a Document with all specific parameters.
     * 
     * @param title Document title
     * @param author Document author
     * @param description Brief description
     * @param pageCount Number of pages
     * @param format File format (PDF, DOCX, etc.)
     * @return A new Document instance
     */
    public Document createDocument(String title, String author, String description,
                                   int pageCount, String format) {
        return new Document(title, author, description, pageCount, format);
    }
    
    /**
     * Creates a Document with full configuration.
     * 
     * @param title Document title
     * @param author Document author
     * @param description Brief description
     * @param pageCount Number of pages
     * @param format File format
     * @param fileSize File size in bytes
     * @param downloadable Whether the document can be downloaded
     * @return A fully configured Document instance
     */
    public Document createFullDocument(String title, String author, String description,
                                        int pageCount, String format, long fileSize,
                                        boolean downloadable) {
        Document doc = new Document(title, author, description, pageCount, format);
        doc.setFileSize(fileSize);
        doc.setDownloadable(downloadable);
        return doc;
    }
    
    @Override
    public String getMediaType() {
        return "Document";
    }
    
    @Override
    public String getMediaTypeDescription() {
        return "Text-based documents (PDF, Word, etc.) containing educational content";
    }
    
    @Override
    protected void beforeCreation(String title, String author) {
        System.out.println("[DocumentFactory] Creating document: " + title);
    }
    
    @Override
    protected void afterCreation(Media media) {
        System.out.println("[DocumentFactory] Document created successfully: " + media.getId());
    }
}

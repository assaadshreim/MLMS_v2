package com.issae.library.media;

import com.issae.library.core.Media;
import com.issae.library.statistics.MediaVisitor;

/**
 * Represents a document resource in the library (PDF, Word, etc.).
 * 
 * Concrete Product in the Factory Method pattern.
 * Documents are static text-based resources with page counts and file formats.
 * 
 * @author ISSAE-Cnam Development Team
 * @version 1.0
 */
public class Document extends Media {
    
    private static final long serialVersionUID = 1L;
    
    /** Number of pages in the document */
    private int pageCount;
    
    /** File format (PDF, DOCX, TXT, etc.) */
    private String format;
    
    /** File size in bytes */
    private long fileSize;
    
    /** Indicates if the document is downloadable */
    private boolean downloadable;
    
    /**
     * Creates a new Document with the specified attributes.
     * 
     * @param title Document title
     * @param author Document author
     * @param description Brief description
     * @param pageCount Number of pages
     * @param format File format (PDF, DOCX, etc.)
     */
    public Document(String title, String author, String description, 
                    int pageCount, String format) {
        super(title, author, description);
        this.pageCount = pageCount;
        this.format = format;
        this.fileSize = 0;
        this.downloadable = true;
    }
    
    /**
     * Creates a Document with explicit ID (for import/deserialization).
     */
    public Document(String id, String title, String author, String description,
                    int pageCount, String format) {
        super(id, title, author, description);
        this.pageCount = pageCount;
        this.format = format;
        this.fileSize = 0;
        this.downloadable = true;
    }
    
    @Override
    public String getMediaType() {
        return "Document";
    }
    
    @Override
    public String getTypeSpecificInfo() {
        StringBuilder sb = new StringBuilder();
        sb.append("Format: ").append(format).append("\n");
        sb.append("Pages: ").append(pageCount).append("\n");
        sb.append("Size: ").append(formatFileSize()).append("\n");
        sb.append("Downloadable: ").append(downloadable ? "Yes" : "No").append("\n");
        return sb.toString();
    }
    
    @Override
    public void open() {
        System.out.println("Opening document: " + getTitle());
        System.out.println("Format: " + format + ", Pages: " + pageCount);
        // In a real implementation, this would open a document viewer
    }
    
    @Override
    public void accept(MediaVisitor visitor) {
        visitor.visit(this);
    }
    
    /**
     * Formats file size for human-readable display.
     */
    private String formatFileSize() {
        if (fileSize < 1024) return fileSize + " B";
        if (fileSize < 1024 * 1024) return String.format("%.1f KB", fileSize / 1024.0);
        return String.format("%.1f MB", fileSize / (1024.0 * 1024));
    }
    
    // ==================== Getters and Setters ====================
    
    public int getPageCount() {
        return pageCount;
    }
    
    public void setPageCount(int pageCount) {
        this.pageCount = pageCount;
    }
    
    public String getFormat() {
        return format;
    }
    
    public void setFormat(String format) {
        this.format = format;
    }
    
    public long getFileSize() {
        return fileSize;
    }
    
    public void setFileSize(long fileSize) {
        this.fileSize = fileSize;
    }
    
    public boolean isDownloadable() {
        return downloadable;
    }
    
    public void setDownloadable(boolean downloadable) {
        this.downloadable = downloadable;
    }
}

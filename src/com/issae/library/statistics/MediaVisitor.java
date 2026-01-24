package com.issae.library.statistics;

import com.issae.library.media.Document;
import com.issae.library.media.OnlineQuiz;
import com.issae.library.media.VideoLesson;

/**
 * Visitor interface for Media elements.
 * 
 * Design Pattern: Visitor
 * - Allows adding new operations on Media objects without modifying them
 * - Each visit method handles a specific concrete Media type
 * - Enables double dispatch for type-specific processing
 * 
 * Use Cases:
 * - Generating statistical reports
 * - Calculating access metrics
 * - Exporting media information in various formats
 * 
 * @author ISSAE-Cnam Development Team
 * @version 1.0
 */
public interface MediaVisitor {
    
    /**
     * Visits a Document media.
     * 
     * @param document The document to visit
     */
    void visit(Document document);
    
    /**
     * Visits a VideoLesson media.
     * 
     * @param videoLesson The video lesson to visit
     */
    void visit(VideoLesson videoLesson);
    
    /**
     * Visits an OnlineQuiz media.
     * 
     * @param quiz The online quiz to visit
     */
    void visit(OnlineQuiz quiz);
}

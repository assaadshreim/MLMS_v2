/**
 * Media package containing the Media hierarchy and Factory Method implementation.
 * 
 * Design Pattern: Factory Method
 * - MediaFactory: Abstract factory defining the creation interface
 * - Concrete factories: DocumentFactory, VideoFactory, QuizFactory
 * - Product hierarchy: Document, VideoLesson, OnlineQuiz
 * 
 * This design allows adding new media types without modifying existing code
 * (Open/Closed Principle).
 * 
 * @author ISSAE-Cnam Development Team
 * @version 1.0
 */
package com.issae.library.media;

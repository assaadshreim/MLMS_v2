package com.issae.library.storage;

import com.issae.library.core.Media;
import com.issae.library.core.Student;
import com.issae.library.core.Specialty;
import java.util.List;

/**
 * Interface for exporting library data to different formats.
 * 
 * ADAPTER/STRATEGY PATTERN:
 * - Defines a common interface for data export
 * - Each format implementation adapts data to its specific format
 * - New formats can be added without modifying existing code
 * 
 * @author ISSAE-Cnam Development Team
 * @version 1.0
 */
public interface DataExporter {
    
    /**
     * Exports media list to a string in this format.
     * 
     * @param mediaList The list of media to export
     * @return Formatted string representation
     */
    String exportMedia(List<Media> mediaList);
    
    /**
     * Exports student list to a string in this format.
     * 
     * @param students The list of students to export
     * @return Formatted string representation
     */
    String exportStudents(List<Student> students);
    
    /**
     * Exports specialty structure to a string in this format.
     * 
     * @param specialties The list of specialties to export
     * @return Formatted string representation
     */
    String exportSpecialties(List<Specialty> specialties);
    
    /**
     * Exports all data to a file.
     * 
     * @param filePath The output file path
     * @param mediaList The media to export
     * @param students The students to export
     * @param specialties The specialties to export
     * @throws Exception if export fails
     */
    void exportToFile(String filePath, List<Media> mediaList, 
                      List<Student> students, List<Specialty> specialties) throws Exception;
    
    /**
     * Returns the file extension for this format.
     * 
     * @return File extension (e.g., "xml", "csv")
     */
    String getFileExtension();
    
    /**
     * Returns the format name for display.
     * 
     * @return Format name (e.g., "XML", "CSV")
     */
    String getFormatName();
}

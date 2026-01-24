package com.issae.library.storage;

import com.issae.library.core.*;
import com.issae.library.media.*;

import java.io.*;
import java.util.List;

/**
 * CSV format exporter for library data.
 * 
 * @author ISSAE-Cnam Development Team
 * @version 1.0
 */
public class CSVExporter implements DataExporter {
    
    private static final String SEPARATOR = ",";
    private static final String LINE_END = "\n";
    
    @Override
    public String exportMedia(List<Media> mediaList) {
        StringBuilder csv = new StringBuilder();
        
        // Header
        csv.append("ID").append(SEPARATOR)
           .append("Type").append(SEPARATOR)
           .append("Title").append(SEPARATOR)
           .append("Author").append(SEPARATOR)
           .append("Description").append(SEPARATOR)
           .append("AccessCount").append(SEPARATOR)
           .append("SpecificAttribute1").append(SEPARATOR)
           .append("SpecificAttribute2").append(LINE_END);
        
        // Data rows
        for (Media media : mediaList) {
            csv.append(escapeCSV(media.getId())).append(SEPARATOR)
               .append(escapeCSV(media.getMediaType())).append(SEPARATOR)
               .append(escapeCSV(media.getTitle())).append(SEPARATOR)
               .append(escapeCSV(media.getAuthor())).append(SEPARATOR)
               .append(escapeCSV(media.getDescription())).append(SEPARATOR)
               .append(media.getAccessCount()).append(SEPARATOR);
            
            // Type-specific attributes
            if (media instanceof Document) {
                Document doc = (Document) media;
                csv.append(doc.getPageCount()).append(SEPARATOR)
                   .append(escapeCSV(doc.getFormat()));
            } else if (media instanceof VideoLesson) {
                VideoLesson video = (VideoLesson) media;
                csv.append(video.getDurationSeconds()).append(SEPARATOR)
                   .append(escapeCSV(video.getResolution()));
            } else if (media instanceof OnlineQuiz) {
                OnlineQuiz quiz = (OnlineQuiz) media;
                csv.append(quiz.getQuestionCount()).append(SEPARATOR)
                   .append(quiz.getDifficulty());
            } else {
                csv.append(SEPARATOR);
            }
            
            csv.append(LINE_END);
        }
        
        return csv.toString();
    }
    
    @Override
    public String exportStudents(List<Student> students) {
        StringBuilder csv = new StringBuilder();
        
        // Header
        csv.append("ID").append(SEPARATOR)
           .append("FirstName").append(SEPARATOR)
           .append("LastName").append(SEPARATOR)
           .append("Email").append(SEPARATOR)
           .append("Specialty").append(SEPARATOR)
           .append("EnrolledSubjects").append(LINE_END);
        
        // Data rows
        for (Student student : students) {
            csv.append(escapeCSV(student.getId())).append(SEPARATOR)
               .append(escapeCSV(student.getFirstName())).append(SEPARATOR)
               .append(escapeCSV(student.getLastName())).append(SEPARATOR)
               .append(escapeCSV(student.getEmail())).append(SEPARATOR);
            
            if (student.getSpecialty() != null) {
                csv.append(escapeCSV(student.getSpecialty().getCode()));
            }
            csv.append(SEPARATOR);
            
            // Subjects as semicolon-separated list
            StringBuilder subjects = new StringBuilder();
            for (Subject subject : student.getEnrolledSubjects()) {
                if (subjects.length() > 0) subjects.append(";");
                subjects.append(subject.getCode());
            }
            csv.append(escapeCSV(subjects.toString()));
            
            csv.append(LINE_END);
        }
        
        return csv.toString();
    }
    
    @Override
    public String exportSpecialties(List<Specialty> specialties) {
        StringBuilder csv = new StringBuilder();
        
        // Header
        csv.append("SpecialtyCode").append(SEPARATOR)
           .append("SpecialtyName").append(SEPARATOR)
           .append("SubjectCode").append(SEPARATOR)
           .append("SubjectName").append(SEPARATOR)
           .append("Credits").append(SEPARATOR)
           .append("MediaCount").append(LINE_END);
        
        // Data rows (one per subject)
        for (Specialty spec : specialties) {
            for (Subject subject : spec.getSubjects()) {
                csv.append(escapeCSV(spec.getCode())).append(SEPARATOR)
                   .append(escapeCSV(spec.getName())).append(SEPARATOR)
                   .append(escapeCSV(subject.getCode())).append(SEPARATOR)
                   .append(escapeCSV(subject.getName())).append(SEPARATOR)
                   .append(subject.getCredits()).append(SEPARATOR)
                   .append(subject.getMediaResources().size())
                   .append(LINE_END);
            }
        }
        
        return csv.toString();
    }
    
    @Override
    public void exportToFile(String filePath, List<Media> mediaList, 
                            List<Student> students, List<Specialty> specialties) throws Exception {
        // For CSV, we'll create separate files for each type
        String basePath = filePath.substring(0, filePath.lastIndexOf('.'));
        
        // Export media
        try (PrintWriter writer = new PrintWriter(new OutputStreamWriter(
                new FileOutputStream(basePath + "_media.csv"), "UTF-8"))) {
            writer.print(exportMedia(mediaList));
        }
        
        // Export students
        try (PrintWriter writer = new PrintWriter(new OutputStreamWriter(
                new FileOutputStream(basePath + "_students.csv"), "UTF-8"))) {
            writer.print(exportStudents(students));
        }
        
        // Export specialties
        try (PrintWriter writer = new PrintWriter(new OutputStreamWriter(
                new FileOutputStream(basePath + "_specialties.csv"), "UTF-8"))) {
            writer.print(exportSpecialties(specialties));
        }
    }
    
    @Override
    public String getFileExtension() {
        return "csv";
    }
    
    @Override
    public String getFormatName() {
        return "CSV";
    }
    
    /**
     * Escapes special CSV characters.
     * Wraps text in quotes if it contains comma, newline, or quotes.
     */
    private String escapeCSV(String text) {
        if (text == null) return "";
        
        boolean needsQuotes = text.contains(",") || text.contains("\n") || 
                              text.contains("\"") || text.contains("\r");
        
        if (needsQuotes) {
            return "\"" + text.replace("\"", "\"\"") + "\"";
        }
        return text;
    }
}

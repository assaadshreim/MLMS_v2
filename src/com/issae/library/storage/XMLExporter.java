package com.issae.library.storage;

import com.issae.library.core.*;
import com.issae.library.media.*;

import java.io.*;
import java.util.List;

/**
 * XML format exporter for library data.
 * 
 * @author ISSAE-Cnam Development Team
 * @version 1.0
 */
public class XMLExporter implements DataExporter {
    
    @Override
    public String exportMedia(List<Media> mediaList) {
        StringBuilder xml = new StringBuilder();
        xml.append("<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n");
        xml.append("<medias>\n");
        
        for (Media media : mediaList) {
            xml.append("    <media type=\"").append(escapeXML(media.getMediaType())).append("\">\n");
            xml.append("        <id>").append(escapeXML(media.getId())).append("</id>\n");
            xml.append("        <title>").append(escapeXML(media.getTitle())).append("</title>\n");
            xml.append("        <author>").append(escapeXML(media.getAuthor())).append("</author>\n");
            xml.append("        <description>").append(escapeXML(media.getDescription())).append("</description>\n");
            xml.append("        <accessCount>").append(media.getAccessCount()).append("</accessCount>\n");
            
            // Type-specific attributes
            if (media instanceof Document) {
                Document doc = (Document) media;
                xml.append("        <pageCount>").append(doc.getPageCount()).append("</pageCount>\n");
                xml.append("        <format>").append(escapeXML(doc.getFormat())).append("</format>\n");
            } else if (media instanceof VideoLesson) {
                VideoLesson video = (VideoLesson) media;
                xml.append("        <duration>").append(video.getDurationSeconds()).append("</duration>\n");
                xml.append("        <resolution>").append(escapeXML(video.getResolution())).append("</resolution>\n");
            } else if (media instanceof OnlineQuiz) {
                OnlineQuiz quiz = (OnlineQuiz) media;
                xml.append("        <questionCount>").append(quiz.getQuestionCount()).append("</questionCount>\n");
                xml.append("        <timeLimit>").append(quiz.getTimeLimitMinutes()).append("</timeLimit>\n");
                xml.append("        <difficulty>").append(quiz.getDifficulty()).append("</difficulty>\n");
            }
            
            xml.append("    </media>\n");
        }
        
        xml.append("</medias>");
        return xml.toString();
    }
    
    @Override
    public String exportStudents(List<Student> students) {
        StringBuilder xml = new StringBuilder();
        xml.append("<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n");
        xml.append("<students>\n");
        
        for (Student student : students) {
            xml.append("    <student>\n");
            xml.append("        <id>").append(escapeXML(student.getId())).append("</id>\n");
            xml.append("        <firstName>").append(escapeXML(student.getFirstName())).append("</firstName>\n");
            xml.append("        <lastName>").append(escapeXML(student.getLastName())).append("</lastName>\n");
            xml.append("        <email>").append(escapeXML(student.getEmail())).append("</email>\n");
            
            if (student.getSpecialty() != null) {
                xml.append("        <specialty>").append(escapeXML(student.getSpecialty().getCode())).append("</specialty>\n");
            }
            
            xml.append("        <subjects>\n");
            for (Subject subject : student.getEnrolledSubjects()) {
                xml.append("            <subject>").append(escapeXML(subject.getCode())).append("</subject>\n");
            }
            xml.append("        </subjects>\n");
            
            xml.append("    </student>\n");
        }
        
        xml.append("</students>");
        return xml.toString();
    }
    
    @Override
    public String exportSpecialties(List<Specialty> specialties) {
        StringBuilder xml = new StringBuilder();
        xml.append("<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n");
        xml.append("<specialties>\n");
        
        for (Specialty spec : specialties) {
            xml.append("    <specialty code=\"").append(escapeXML(spec.getCode()))
               .append("\" name=\"").append(escapeXML(spec.getName())).append("\">\n");
            xml.append("        <description>").append(escapeXML(spec.getDescription())).append("</description>\n");
            
            xml.append("        <subjects>\n");
            for (Subject subject : spec.getSubjects()) {
                xml.append("            <subject code=\"").append(escapeXML(subject.getCode()))
                   .append("\" name=\"").append(escapeXML(subject.getName()))
                   .append("\" credits=\"").append(subject.getCredits()).append("\">\n");
                xml.append("                <mediaCount>").append(subject.getMediaResources().size()).append("</mediaCount>\n");
                xml.append("            </subject>\n");
            }
            xml.append("        </subjects>\n");
            
            xml.append("    </specialty>\n");
        }
        
        xml.append("</specialties>");
        return xml.toString();
    }
    
    @Override
    public void exportToFile(String filePath, List<Media> mediaList, 
                            List<Student> students, List<Specialty> specialties) throws Exception {
        StringBuilder xml = new StringBuilder();
        xml.append("<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n");
        xml.append("<library>\n");
        xml.append("    <exportDate>").append(java.time.LocalDateTime.now()).append("</exportDate>\n\n");
        
        // Export specialties (includes structure)
        xml.append("    <specialties>\n");
        for (Specialty spec : specialties) {
            xml.append("        <specialty code=\"").append(escapeXML(spec.getCode()))
               .append("\" name=\"").append(escapeXML(spec.getName())).append("\">\n");
            for (Subject subject : spec.getSubjects()) {
                xml.append("            <subject code=\"").append(escapeXML(subject.getCode()))
                   .append("\" name=\"").append(escapeXML(subject.getName())).append("\"/>\n");
            }
            xml.append("        </specialty>\n");
        }
        xml.append("    </specialties>\n\n");
        
        // Export media
        xml.append("    <medias>\n");
        for (Media media : mediaList) {
            xml.append("        <media type=\"").append(media.getMediaType()).append("\">\n");
            xml.append("            <id>").append(escapeXML(media.getId())).append("</id>\n");
            xml.append("            <title>").append(escapeXML(media.getTitle())).append("</title>\n");
            xml.append("            <author>").append(escapeXML(media.getAuthor())).append("</author>\n");
            xml.append("            <description>").append(escapeXML(media.getDescription())).append("</description>\n");
            xml.append("            <accessCount>").append(media.getAccessCount()).append("</accessCount>\n");
            xml.append("        </media>\n");
        }
        xml.append("    </medias>\n\n");
        
        // Export students
        xml.append("    <students>\n");
        for (Student student : students) {
            xml.append("        <student>\n");
            xml.append("            <id>").append(escapeXML(student.getId())).append("</id>\n");
            xml.append("            <name>").append(escapeXML(student.getFullName())).append("</name>\n");
            xml.append("            <email>").append(escapeXML(student.getEmail())).append("</email>\n");
            xml.append("        </student>\n");
        }
        xml.append("    </students>\n");
        
        xml.append("</library>");
        
        try (PrintWriter writer = new PrintWriter(new OutputStreamWriter(
                new FileOutputStream(filePath), "UTF-8"))) {
            writer.print(xml.toString());
        }
    }
    
    @Override
    public String getFileExtension() {
        return "xml";
    }
    
    @Override
    public String getFormatName() {
        return "XML";
    }
    
    /**
     * Escapes special XML characters.
     */
    private String escapeXML(String text) {
        if (text == null) return "";
        return text.replace("&", "&amp;")
                   .replace("<", "&lt;")
                   .replace(">", "&gt;")
                   .replace("\"", "&quot;")
                   .replace("'", "&apos;");
    }
}

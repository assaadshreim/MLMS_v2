package com.issae.library.storage;

import java.io.*;
import java.util.*;

/**
 * Manual XML parser for loading university data from universite.xml.
 * 
 * Parses the XML format specified in the requirements:
 * <issae>
 *   <specialite nom="...">
 *     <etudiant username="..." password="...">
 *       <valeur>CODE</valeur>
 *     </etudiant>
 *   </specialite>
 * </issae>
 * 
 * Design Decision: Manual parsing without external libraries as per requirements.
 * 
 * @author ISSAE-Cnam Development Team
 * @version 1.0
 */
public class XMLParser {
    
    /**
     * Parses the universite.xml file and creates Student objects.
     * 
     * @param filePath Path to the universite.xml file
     * @return Map of specialty name to list of students
     * @throws IOException if file cannot be read
     * @throws XMLParseException if XML format is invalid
     */
    public Map<String, List<StudentData>> parseUniversite(String filePath) 
            throws IOException, XMLParseException {
        
        Map<String, List<StudentData>> result = new LinkedHashMap<>();
        
        File file = new File(filePath);
        if (!file.exists()) {
            throw new FileNotFoundException("File not found: " + filePath);
        }
        
        if (file.length() == 0) {
            throw new XMLParseException("File is empty: " + filePath);
        }
        
        String content = readFileContent(file);
        
        // Parse specialites
        int specIndex = 0;
        while ((specIndex = content.indexOf("<specialite", specIndex)) != -1) {
            int specEndTag = content.indexOf("</specialite>", specIndex);
            if (specEndTag == -1) {
                throw new XMLParseException("Missing closing </specialite> tag");
            }
            
            String specBlock = content.substring(specIndex, specEndTag);
            
            // Get specialty name
            String specName = extractAttribute(specBlock, "nom");
            if (specName == null) {
                throw new XMLParseException("Missing 'nom' attribute in specialite");
            }
            
            List<StudentData> students = new ArrayList<>();
            
            // Parse students within this specialty
            int studIndex = 0;
            while ((studIndex = specBlock.indexOf("<etudiant", studIndex)) != -1) {
                int studEndTag = specBlock.indexOf("</etudiant>", studIndex);
                if (studEndTag == -1) {
                    throw new XMLParseException("Missing closing </etudiant> tag");
                }
                
                String studBlock = specBlock.substring(studIndex, studEndTag);
                
                // Get student attributes
                String username = extractAttribute(studBlock, "username");
                String password = extractAttribute(studBlock, "password");
                
                if (username == null || password == null) {
                    throw new XMLParseException("Missing username or password in etudiant");
                }
                
                // Parse valeurs (subjects)
                List<String> valeurs = new ArrayList<>();
                int valIndex = 0;
                while ((valIndex = studBlock.indexOf("<valeur>", valIndex)) != -1) {
                    int valEnd = studBlock.indexOf("</valeur>", valIndex);
                    if (valEnd == -1) {
                        throw new XMLParseException("Missing closing </valeur> tag");
                    }
                    
                    String valeur = studBlock.substring(valIndex + 8, valEnd).trim();
                    if (!valeur.isEmpty()) {
                        valeurs.add(valeur);
                    }
                    valIndex = valEnd + 9;
                }
                
                StudentData studentData = new StudentData(username, password, specName, valeurs);
                students.add(studentData);
                
                studIndex = studEndTag + 11;
            }
            
            result.put(specName, students);
            specIndex = specEndTag + 13;
        }
        
        if (result.isEmpty()) {
            throw new XMLParseException("No specialites found in file");
        }
        
        return result;
    }
    
    /**
     * Reads the entire file content as a string.
     */
    private String readFileContent(File file) throws IOException {
        StringBuilder content = new StringBuilder();
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(new FileInputStream(file), "UTF-8"))) {
            String line;
            while ((line = reader.readLine()) != null) {
                content.append(line).append("\n");
            }
        }
        return content.toString();
    }
    
    /**
     * Extracts an attribute value from an XML tag.
     */
    private String extractAttribute(String tagContent, String attributeName) {
        String search = attributeName + "=\"";
        int start = tagContent.indexOf(search);
        if (start == -1) {
            // Try with single quotes
            search = attributeName + "='";
            start = tagContent.indexOf(search);
        }
        
        if (start == -1) {
            return null;
        }
        
        start += search.length();
        char quote = search.charAt(search.length() - 1);
        int end = tagContent.indexOf(quote, start);
        
        if (end == -1) {
            return null;
        }
        
        return tagContent.substring(start, end).trim();
    }
    
    /**
     * Data class holding parsed student information.
     */
    public static class StudentData {
        private final String username;
        private final String password;
        private final String specialty;
        private final List<String> subjects;
        
        public StudentData(String username, String password, String specialty, List<String> subjects) {
            this.username = username;
            this.password = password;
            this.specialty = specialty;
            this.subjects = new ArrayList<>(subjects);
        }
        
        public String getUsername() { return username; }
        public String getPassword() { return password; }
        public String getSpecialty() { return specialty; }
        public List<String> getSubjects() { return Collections.unmodifiableList(subjects); }
        
        @Override
        public String toString() {
            return "StudentData{username='" + username + "', specialty='" + specialty + 
                   "', subjects=" + subjects + "}";
        }
    }
    
    /**
     * Custom exception for XML parsing errors.
     */
    public static class XMLParseException extends Exception {
        private static final long serialVersionUID = 1L;
        
        public XMLParseException(String message) {
            super(message);
        }
        
        public XMLParseException(String message, Throwable cause) {
            super(message, cause);
        }
    }
}

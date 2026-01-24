package com.issae.library.ui;

import com.issae.library.core.*;
import com.issae.library.media.*;
import com.issae.library.media.OnlineQuiz.DifficultyLevel;
import com.issae.library.storage.*;
import com.issae.library.notification.*;

import java.io.File;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Holds all application data including specialties, subjects, students, and media.
 * Acts as a simple in-memory database for the application.
 * 
 * Supports:
 * - Loading students from universite.xml
 * - Binary serialization for persistence
 * - XML and CSV export
 * 
 * @author ISSAE-Cnam Development Team
 * @version 1.0
 */
public class LibraryData {
    
    private List<Specialty> specialties;
    private List<Student> students;
    private List<Media> allMedia;
    
    // Username -> Student mapping for authentication
    private Map<String, Student> studentsByUsername;
    // Username -> Password mapping
    private Map<String, String> passwords;
    
    // Persistence helpers
    private BinaryPersistence<LibraryDataContainer> binaryPersistence;
    private EmailNotifier emailNotifier;
    
    private static final String DATA_FILE = "data/library_data.dat";
    private static final String UNIVERSITE_XML = "data/universite.xml";
    
    public LibraryData() {
        specialties = new ArrayList<>();
        students = new ArrayList<>();
        allMedia = new ArrayList<>();
        studentsByUsername = new HashMap<>();
        passwords = new HashMap<>();
        binaryPersistence = new BinaryPersistence<>();
        emailNotifier = new EmailNotifier("data/email_log.txt");
        emailNotifier.setConsoleOutput(false); // Don't spam console
    }
    
    /**
     * Authenticates a student by username and password.
     * 
     * @param username The student's username (email)
     * @param password The password
     * @return The authenticated Student or null if authentication fails
     */
    public Student authenticate(String username, String password) {
        if (username == null || password == null) {
            return null;
        }
        
        String storedPassword = passwords.get(username);
        if (storedPassword != null && storedPassword.equals(password)) {
            return studentsByUsername.get(username);
        }
        return null;
    }
    
    /**
     * Loads students from the universite.xml file.
     */
    public void loadFromUniversiteXML() {
        try {
            XMLParser parser = new XMLParser();
            File xmlFile = new File(UNIVERSITE_XML);
            
            if (!xmlFile.exists()) {
                System.out.println("universite.xml not found, using sample data");
                return;
            }
            
            Map<String, List<XMLParser.StudentData>> data = parser.parseUniversite(UNIVERSITE_XML);
            
            for (Map.Entry<String, List<XMLParser.StudentData>> entry : data.entrySet()) {
                String specName = entry.getKey();
                
                // Find or create specialty
                Specialty specialty = findSpecialtyByName(specName);
                if (specialty == null) {
                    specialty = new Specialty(specName, specName.substring(0, Math.min(4, specName.length())).toUpperCase(), 
                                              "Specialite " + specName);
                    specialties.add(specialty);
                }
                
                // Create students
                int studentCounter = students.size() + 1;
                for (XMLParser.StudentData studentData : entry.getValue()) {
                    // Extract name from username (e.g., samikaram@isae.edu.lb -> Sami Karam)
                    String username = studentData.getUsername();
                    String namePart = username.split("@")[0].toLowerCase();
                    
                    // Parse name using known patterns
                    String firstName = parseFirstName(namePart);
                    String lastName = parseLastName(namePart);
                    
                    // Generate proper sequential ID
                    String studentId = String.format("STU%03d", studentCounter++);
                    
                    Student student = new Student(studentId, firstName, lastName, username);
                    student.setSpecialty(specialty);
                    specialty.enrollStudent(student);
                    
                    // Create subjects from valeurs
                    for (String subjectCode : studentData.getSubjects()) {
                        Subject subject = findOrCreateSubject(specialty, subjectCode);
                        student.enrollInSubject(subject);
                    }
                    
                    students.add(student);
                    studentsByUsername.put(username, student);
                    passwords.put(username, studentData.getPassword());
                }
            }
            
            System.out.println("Loaded " + students.size() + " students from universite.xml");
            
        } catch (Exception e) {
            System.err.println("Error loading universite.xml: " + e.getMessage());
        }
    }
    
    private Specialty findSpecialtyByName(String name) {
        for (Specialty spec : specialties) {
            if (spec.getName().equalsIgnoreCase(name)) {
                return spec;
            }
        }
        return null;
    }
    
    private Subject findOrCreateSubject(Specialty specialty, String code) {
        for (Subject subject : specialty.getSubjects()) {
            if (subject.getCode().equalsIgnoreCase(code)) {
                return subject;
            }
        }
        Subject newSubject = new Subject(code, code, "Subject " + code);
        specialty.addSubject(newSubject);
        return newSubject;
    }
    
    /**
     * Saves all data to binary file.
     */
    public void saveData() {
        try {
            LibraryDataContainer container = new LibraryDataContainer(specialties, students, allMedia);
            binaryPersistence.save(container, DATA_FILE);
            System.out.println("Data saved successfully to " + DATA_FILE);
        } catch (PersistenceTemplate.PersistenceException e) {
            System.err.println("Error saving data: " + e.getMessage());
        }
    }
    
    /**
     * Loads data from binary file.
     * 
     * @return true if data was loaded successfully
     */
    public boolean loadData() {
        try {
            File dataFile = new File(DATA_FILE);
            if (!dataFile.exists()) {
                return false;
            }
            
            LibraryDataContainer container = binaryPersistence.load(DATA_FILE);
            this.specialties = new ArrayList<>(container.getSpecialties());
            this.students = new ArrayList<>(container.getStudents());
            this.allMedia = new ArrayList<>(container.getAllMedia());
            
            // Rebuild username maps
            for (Student student : students) {
                studentsByUsername.put(student.getEmail(), student);
            }
            
            System.out.println("Data loaded successfully from " + DATA_FILE);
            return true;
        } catch (PersistenceTemplate.PersistenceException e) {
            System.err.println("Error loading data: " + e.getMessage());
            return false;
        }
    }
    
    /**
     * Exports data to XML format.
     */
    public void exportToXML(String filePath) throws Exception {
        XMLExporter exporter = new XMLExporter();
        exporter.exportToFile(filePath, allMedia, students, specialties);
        System.out.println("Data exported to XML: " + filePath);
    }
    
    /**
     * Exports data to CSV format.
     */
    public void exportToCSV(String filePath) throws Exception {
        CSVExporter exporter = new CSVExporter();
        exporter.exportToFile(filePath, allMedia, students, specialties);
        System.out.println("Data exported to CSV: " + filePath);
    }
    
    /**
     * Notifies students when new media is added.
     */
    public void notifyStudentsOfNewMedia(Media media, Subject subject) {
        List<Student> concernedStudents = new ArrayList<>();
        
        for (Student student : students) {
            if (student.getEnrolledSubjects().contains(subject)) {
                concernedStudents.add(student);
                // Also notify via Observer pattern
                student.onMediaAdded(media, subject);
            }
        }
        
        // Send email notifications
        emailNotifier.notifyStudents(concernedStudents, media);
    }
    
    public EmailNotifier getEmailNotifier() {
        return emailNotifier;
    }
    
    /**
     * Loads sample media data for existing subjects.
     * Media is added to subjects that were created from universite.xml.
     */
    public void loadSampleData() {
        // Create factories
        DocumentFactory docFactory = new DocumentFactory();
        VideoLessonFactory videoFactory = new VideoLessonFactory();
        OnlineQuizFactory quizFactory = new OnlineQuizFactory();
        
        // Add media to existing subjects from XML
        // Informatique subjects: NFP121, NFA035, NFP107, NFA032, NFA007, NFA042
        
        Subject nfp121 = findSubjectByCode("NFP121");
        if (nfp121 != null) {
            nfp121.setName("Programmation Avancée");
            nfp121.setDescription("Programmation orientée objet avancée en Java");
            Document doc1 = docFactory.createDocument("Introduction à Java", "Dr. Martin", 
                "Guide complet pour débuter en Java", 150, "PDF");
            Document doc2 = docFactory.createDocument("Design Patterns en Java", "Prof. Gamma", 
                "Les patterns GoF expliqués", 320, "PDF");
            VideoLesson vid1 = videoFactory.createVideoLesson("Les Classes et Objets", 
                "Dr. Martin", "Cours sur les concepts fondamentaux", 2700, "1080p");
            OnlineQuiz quiz1 = quizFactory.createQuiz("Quiz Java Avancé", "Dr. Martin", 
                "Testez vos connaissances", 15, 20);
            quiz1.setDifficulty(DifficultyLevel.MEDIUM);
            nfp121.addMedia(doc1);
            nfp121.addMedia(doc2);
            nfp121.addMedia(vid1);
            nfp121.addMedia(quiz1);
        }
        
        Subject nfa035 = findSubjectByCode("NFA035");
        if (nfa035 != null) {
            nfa035.setName("Bases de Données");
            nfa035.setDescription("Conception et manipulation de bases de données");
            Document doc3 = docFactory.createDocument("SQL Fondamental", "Prof. Date", 
                "Maîtriser les requêtes SQL", 200, "PDF");
            VideoLesson vid2 = videoFactory.createVideoLesson("Modélisation de Données", 
                "Dr. Chen", "Diagrammes ER et normalisation", 2400, "720p");
            OnlineQuiz quiz2 = quizFactory.createQuiz("Quiz SQL", "Prof. Date", 
                "Exercices SQL pratiques", 20, 30);
            nfa035.addMedia(doc3);
            nfa035.addMedia(vid2);
            nfa035.addMedia(quiz2);
        }
        
        Subject nfp107 = findSubjectByCode("NFP107");
        if (nfp107 != null) {
            nfp107.setName("Systèmes d'Information");
            nfp107.setDescription("Architecture des systèmes d'information");
            Document doc4 = docFactory.createDocument("Architecture SI", "Prof. Laudon", 
                "Conception de systèmes d'information", 280, "PDF");
            VideoLesson vid3 = videoFactory.createVideoLesson("UML et Modélisation", 
                "Dr. Booch", "Diagrammes UML essentiels", 3000, "1080p");
            nfp107.addMedia(doc4);
            nfp107.addMedia(vid3);
        }
        
        Subject nfa032 = findSubjectByCode("NFA032");
        if (nfa032 != null) {
            nfa032.setName("Développement Web");
            nfa032.setDescription("HTML, CSS, JavaScript et frameworks web");
            Document doc5 = docFactory.createDocument("HTML5 et CSS3", "Mme. Web", 
                "Créer des pages modernes", 180, "PDF");
            VideoLesson vid4 = videoFactory.createVideoLesson("JavaScript pour Débutants", 
                "M. Script", "Programmation côté client", 3600, "1080p");
            nfa032.addMedia(doc5);
            nfa032.addMedia(vid4);
        }
        
        Subject nfa007 = findSubjectByCode("NFA007");
        if (nfa007 != null) {
            nfa007.setName("Algorithmique");
            nfa007.setDescription("Structures de données et algorithmes");
            Document doc6 = docFactory.createDocument("Algorithmes et Structures", 
                "Prof. Knuth", "Analyse de complexité", 400, "PDF");
            VideoLesson vid5 = videoFactory.createVideoLesson("Tri et Recherche", 
                "Dr. Sort", "Algorithmes de tri expliqués", 2800, "1080p");
            nfa007.addMedia(doc6);
            nfa007.addMedia(vid5);
        }
        
        Subject nfa042 = findSubjectByCode("NFA042");
        if (nfa042 != null) {
            nfa042.setName("Génie Logiciel");
            nfa042.setDescription("Méthodes et outils du génie logiciel");
            Document doc7 = docFactory.createDocument("Méthodologies Agiles", "M. Beck", 
                "Scrum, XP et Kanban", 220, "PDF");
            OnlineQuiz quiz3 = quizFactory.createQuiz("Quiz Génie Logiciel", "M. Beck", 
                "Évaluation des pratiques", 15, 25);
            nfa042.addMedia(doc7);
            nfa042.addMedia(quiz3);
        }
        
        // Electronique subjects: ELE101, ELE102, ELE103, ELE201
        Subject ele101 = findSubjectByCode("ELE101");
        if (ele101 != null) {
            ele101.setName("Circuits Électroniques");
            ele101.setDescription("Fondamentaux des circuits électroniques");
            Document doc8 = docFactory.createDocument("Électronique de Base", "Dr. Ohm", 
                "Composants et circuits", 300, "PDF");
            VideoLesson vid6 = videoFactory.createVideoLesson("Analyse de Circuits", 
                "Dr. Ohm", "Lois de Kirchhoff", 2500, "1080p");
            ele101.addMedia(doc8);
            ele101.addMedia(vid6);
        }
        
        Subject ele102 = findSubjectByCode("ELE102");
        if (ele102 != null) {
            ele102.setName("Électronique Numérique");
            ele102.setDescription("Logique et circuits numériques");
            Document doc9 = docFactory.createDocument("Logique Numérique", "Prof. Boole", 
                "Portes et circuits logiques", 250, "PDF");
            ele102.addMedia(doc9);
        }
        
        Subject ele103 = findSubjectByCode("ELE103");
        if (ele103 != null) {
            ele103.setName("Systèmes Embarqués");
            ele103.setDescription("Programmation de systèmes embarqués");
            Document doc10 = docFactory.createDocument("Microcontrôleurs", "Dr. Embed", 
                "Arduino et Raspberry Pi", 200, "PDF");
            ele103.addMedia(doc10);
        }
        
        Subject ele201 = findSubjectByCode("ELE201");
        if (ele201 != null) {
            ele201.setName("Traitement du Signal");
            ele201.setDescription("Analyse et traitement des signaux");
            Document doc11 = docFactory.createDocument("Signaux et Systèmes", "Prof. Fourier", 
                "Transformées et filtres", 350, "PDF");
            VideoLesson vid7 = videoFactory.createVideoLesson("FFT et Applications", 
                "Prof. Fourier", "Transformée de Fourier rapide", 2800, "1080p");
            ele201.addMedia(doc11);
            ele201.addMedia(vid7);
        }
        
        // Mecanique subjects: MEC101, MEC102, MEC201
        Subject mec101 = findSubjectByCode("MEC101");
        if (mec101 != null) {
            mec101.setName("Mécanique des Solides");
            mec101.setDescription("Statique et dynamique des solides");
            Document doc12 = docFactory.createDocument("Mécanique Rationnelle", "Prof. Newton", 
                "Lois du mouvement", 400, "PDF");
            VideoLesson vid8 = videoFactory.createVideoLesson("Forces et Équilibre", 
                "Prof. Newton", "Statique des corps rigides", 3000, "1080p");
            mec101.addMedia(doc12);
            mec101.addMedia(vid8);
        }
        
        Subject mec102 = findSubjectByCode("MEC102");
        if (mec102 != null) {
            mec102.setName("Résistance des Matériaux");
            mec102.setDescription("Comportement mécanique des matériaux");
            Document doc13 = docFactory.createDocument("RDM Fondamentale", "Dr. Hooke", 
                "Contraintes et déformations", 320, "PDF");
            mec102.addMedia(doc13);
        }
        
        Subject mec201 = findSubjectByCode("MEC201");
        if (mec201 != null) {
            mec201.setName("Thermodynamique");
            mec201.setDescription("Principes de la thermodynamique");
            Document doc14 = docFactory.createDocument("Thermodynamique Appliquée", "Prof. Carnot", 
                "Cycles et machines thermiques", 280, "PDF");
            OnlineQuiz quiz4 = quizFactory.createExamQuiz("Examen Thermodynamique", 
                "Prof. Carnot", "Évaluation finale", 25, 45);
            mec201.addMedia(doc14);
            mec201.addMedia(quiz4);
        }
        
        // Collect all media from specialties
        for (Specialty spec : specialties) {
            allMedia.addAll(spec.getAllMedia());
        }
        
        System.out.println("Loaded " + allMedia.size() + " media resources");
    }
    
    /**
     * Finds a subject by its code across all specialties.
     */
    private Subject findSubjectByCode(String code) {
        for (Specialty spec : specialties) {
            for (Subject subj : spec.getSubjects()) {
                if (subj.getCode().equalsIgnoreCase(code)) {
                    return subj;
                }
            }
        }
        return null;
    }
    
    /**
     * Parses the first name from a concatenated username.
     * Uses known name patterns for accurate parsing.
     */
    private String parseFirstName(String namePart) {
        // Known first names mapping for common patterns
        String[][] knownNames = {
            {"sami", "Sami"},
            {"fadi", "Fadi"},
            {"jean", "Jean"},
            {"marie", "Marie"},
            {"ahmad", "Ahmad"},
            {"paul", "Paul"},
            {"pierre", "Pierre"},
            {"ali", "Ali"},
            {"omar", "Omar"},
            {"sara", "Sara"},
            {"lara", "Lara"},
            {"rami", "Rami"},
            {"nour", "Nour"},
            {"maya", "Maya"},
            {"tony", "Tony"},
            {"charbel", "Charbel"},
            {"elie", "Elie"},
            {"georges", "Georges"},
            {"claire", "Claire"},
            {"toufic", "Toufic"}
        };
        
        for (String[] known : knownNames) {
            if (namePart.startsWith(known[0])) {
                return known[1];
            }
        }
        
        // Fallback: capitalize first letter, take first half
        int splitIndex = Math.min(4, namePart.length() / 2 + 1);
        if (namePart.length() > 0) {
            return Character.toUpperCase(namePart.charAt(0)) + namePart.substring(1, splitIndex);
        }
        return "User";
    }
    
    /**
     * Parses the last name from a concatenated username.
     */
    private String parseLastName(String namePart) {
        // Known first names to strip
        String[] knownFirstNames = {"sami", "fadi", "jean", "marie", "ahmad", "paul", 
            "pierre", "ali", "omar", "sara", "lara", "rami", "nour", "maya", 
            "tony", "charbel", "elie", "georges", "claire", "toufic"};
        
        for (String firstName : knownFirstNames) {
            if (namePart.startsWith(firstName) && namePart.length() > firstName.length()) {
                String remaining = namePart.substring(firstName.length());
                return Character.toUpperCase(remaining.charAt(0)) + remaining.substring(1);
            }
        }
        
        // Fallback: take second half
        int splitIndex = Math.min(4, namePart.length() / 2 + 1);
        if (splitIndex < namePart.length()) {
            return Character.toUpperCase(namePart.charAt(splitIndex)) + namePart.substring(splitIndex + 1);
        }
        return "";
    }
    
    // Getters
    public List<Specialty> getSpecialties() {
        return specialties;
    }
    
    public List<Student> getStudents() {
        return students;
    }
    
    public List<Media> getAllMedia() {
        return allMedia;
    }
    
    /**
     * Gets all subjects across all specialties.
     */
    public List<Subject> getAllSubjects() {
        List<Subject> subjects = new ArrayList<>();
        for (Specialty spec : specialties) {
            subjects.addAll(spec.getSubjects());
        }
        return subjects;
    }
    
    /**
     * Finds a specialty by code.
     */
    public Specialty findSpecialtyByCode(String code) {
        for (Specialty spec : specialties) {
            if (spec.getCode().equalsIgnoreCase(code)) {
                return spec;
            }
        }
        return null;
    }
    
    /**
     * Adds a new media to the collection.
     */
    public void addMedia(Media media) {
        if (!allMedia.contains(media)) {
            allMedia.add(media);
        }
    }
    
    /**
     * Removes a media from the collection.
     */
    public void removeMedia(Media media) {
        allMedia.remove(media);
    }
}

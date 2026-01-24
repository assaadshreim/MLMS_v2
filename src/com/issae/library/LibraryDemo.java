package com.issae.library;

import com.issae.library.core.Media;
import com.issae.library.core.Specialty;
import com.issae.library.core.Student;
import com.issae.library.core.Subject;
import com.issae.library.media.*;
import com.issae.library.composite.Department;

/**
 * Demo application showcasing the Multimedia Library Management System.
 * 
 * This class demonstrates:
 * - Factory Method pattern for creating media objects
 * - Composite pattern for academic hierarchy
 * - Observer pattern for notifications
 * 
 * @author ISSAE-Cnam Development Team
 * @version 1.0
 */
public class LibraryDemo {
    
    public static void main(String[] args) {
        System.out.println("╔════════════════════════════════════════════════════════════════╗");
        System.out.println("║     ISSAE-Cnam Multimedia Library Management System Demo      ║");
        System.out.println("╚════════════════════════════════════════════════════════════════╝");
        System.out.println();
        
        // ==================== 1. Factory Method Pattern Demo ====================
        demoFactoryMethod();
        
        // ==================== 2. Composite Pattern Demo ====================
        demoCompositePattern();
        
        // ==================== 3. Observer Pattern Demo ====================
        demoObserverPattern();
        
        // ==================== 4. Factory Registry Demo ====================
        demoFactoryRegistry();
    }
    
    /**
     * Demonstrates the Factory Method pattern for creating Media objects.
     */
    private static void demoFactoryMethod() {
        System.out.println("\n" + "=".repeat(60));
        System.out.println("1. FACTORY METHOD PATTERN - Creating Media Objects");
        System.out.println("=".repeat(60));
        
        // Create factories
        DocumentFactory docFactory = new DocumentFactory();
        VideoLessonFactory videoFactory = new VideoLessonFactory();
        OnlineQuizFactory quizFactory = new OnlineQuizFactory();
        
        // Using basic factory method
        System.out.println("\n--- Creating media with basic factory method ---");
        Media doc1 = docFactory.createMedia(
            "Introduction to Java", 
            "Dr. Smith", 
            "A comprehensive guide to Java programming"
        );
        System.out.println("Created: " + doc1);
        
        // Using factory method with additional parameters
        System.out.println("\n--- Creating media with additional parameters ---");
        Media doc2 = docFactory.createMedia(
            "Design Patterns in Java",
            "Prof. Johnson",
            "GoF patterns explained with Java examples",
            350,      // page count
            "PDF",    // format
            2500000L, // file size
            true      // downloadable
        );
        System.out.println("Created: " + doc2);
        System.out.println(doc2.getDisplayInfo());
        
        // Using convenience methods
        System.out.println("\n--- Creating video lesson ---");
        VideoLesson video = videoFactory.createFullVideoLesson(
            "Object-Oriented Design Principles",
            "Dr. Martin",
            "SOLID principles explained with real examples",
            3600,    // 60 minutes
            "1080p",
            "MP4",
            true,    // has subtitles
            "English"
        );
        System.out.println("Created: " + video);
        System.out.println(video.getDisplayInfo());
        
        // Using quiz factory with specialized methods
        System.out.println("\n--- Creating online quizzes ---");
        OnlineQuiz easyQuiz = quizFactory.createEasyQuiz(
            "Java Basics Practice",
            "Dr. Smith",
            "Practice quiz for Java fundamentals",
            10
        );
        System.out.println("Easy Quiz: " + easyQuiz);
        
        OnlineQuiz examQuiz = quizFactory.createExamQuiz(
            "Final Exam: Design Patterns",
            "Prof. Johnson",
            "Comprehensive exam covering all GoF patterns",
            50,
            120  // 2 hours
        );
        System.out.println("Exam Quiz: " + examQuiz);
        System.out.println(examQuiz.getDisplayInfo());
    }
    
    /**
     * Demonstrates the Composite pattern for academic hierarchy.
     */
    private static void demoCompositePattern() {
        System.out.println("\n" + "=".repeat(60));
        System.out.println("2. COMPOSITE PATTERN - Academic Hierarchy");
        System.out.println("=".repeat(60));
        
        // Create department
        Department csDept = new Department(
            "Computer Science & Engineering",
            "CSE",
            "Department of Computer Science and Engineering"
        );
        
        // Create specialties
        Specialty infoSpec = new Specialty(
            "Computer Science",
            "INFO",
            "Bachelor's degree in Computer Science"
        );
        
        Specialty siSpec = new Specialty(
            "Information Systems",
            "SI",
            "Bachelor's degree in Information Systems"
        );
        
        // Create subjects
        Subject oopSubject = new Subject(
            "Object-Oriented Programming",
            "POO",
            "OOP concepts using Java"
        );
        oopSubject.setCredits(4);
        
        Subject dbSubject = new Subject(
            "Database Systems",
            "BD",
            "Relational database design and SQL"
        );
        dbSubject.setCredits(4);
        
        Subject webSubject = new Subject(
            "Web Development",
            "WEB",
            "Full-stack web development"
        );
        webSubject.setCredits(3);
        
        Subject erpSubject = new Subject(
            "Enterprise Systems",
            "ERP",
            "ERP systems and implementation"
        );
        erpSubject.setCredits(4);
        
        // Build hierarchy using Composite pattern
        infoSpec.add(oopSubject);
        infoSpec.add(dbSubject);
        infoSpec.add(webSubject);
        
        siSpec.add(erpSubject);
        siSpec.add(dbSubject); // Shared subject
        
        csDept.add(infoSpec);
        csDept.add(siSpec);
        
        // Display hierarchy (uniform treatment)
        System.out.println("\n--- Academic Hierarchy ---");
        csDept.display(0);
        
        // Demonstrate uniform access to statistics
        System.out.println("\n--- Aggregate Statistics ---");
        System.out.println("Department total media: " + csDept.getMediaCount());
        System.out.println("INFO specialty media: " + infoSpec.getMediaCount());
        System.out.println("OOP subject media: " + oopSubject.getMediaCount());
    }
    
    /**
     * Demonstrates the Observer pattern for notifications.
     */
    private static void demoObserverPattern() {
        System.out.println("\n" + "=".repeat(60));
        System.out.println("3. OBSERVER PATTERN - Notifications");
        System.out.println("=".repeat(60));
        
        // Create subject
        Subject oopSubject = new Subject(
            "Object-Oriented Programming",
            "POO",
            "OOP concepts using Java"
        );
        
        // Create students
        Student student1 = new Student("Jean", "Dupont", "jean.dupont@cnam.lb");
        Student student2 = new Student("Marie", "Laurent", "marie.laurent@cnam.lb");
        Student student3 = new Student("Toufic", "Nehme", "toufic.nehme@cnam.lb");
        
        // Students enroll in subject (subscribes them as observers)
        System.out.println("\n--- Students enrolling in OOP subject ---");
        student1.enrollInSubject(oopSubject);
        student2.enrollInSubject(oopSubject);
        student3.enrollInSubject(oopSubject);
        
        System.out.println("Enrolled students: " + oopSubject.getObserverCount());
        
        // Create media using factories
        DocumentFactory docFactory = new DocumentFactory();
        VideoLessonFactory videoFactory = new VideoLessonFactory();
        
        // Add media to subject (triggers notifications to all enrolled students)
        System.out.println("\n--- Adding media (all students will be notified) ---");
        
        Document javaGuide = docFactory.createDocument(
            "Java Programming Guide",
            "Dr. Smith",
            "Complete guide to Java",
            200,
            "PDF"
        );
        oopSubject.addMedia(javaGuide); // Notifications sent!
        
        System.out.println();
        
        VideoLesson oopVideo = videoFactory.createVideoLesson(
            "SOLID Principles Tutorial",
            "Prof. Martin",
            "Understanding SOLID",
            1800,
            "720p"
        );
        oopSubject.addMedia(oopVideo); // Notifications sent!
        
        // Check notifications
        System.out.println("\n--- Student notification counts ---");
        System.out.println(student1.getFullName() + ": " + student1.getUnreadNotificationCount() + " unread");
        System.out.println(student2.getFullName() + ": " + student2.getUnreadNotificationCount() + " unread");
        System.out.println(student3.getFullName() + ": " + student3.getUnreadNotificationCount() + " unread");
        
        // One student unsubscribes
        System.out.println("\n--- Marie unenrolls from the subject ---");
        student2.unenrollFromSubject(oopSubject);
        
        // Add another media (only Jean and Toufic receive notification)
        OnlineQuizFactory quizFactory = new OnlineQuizFactory();
        OnlineQuiz quiz = quizFactory.createQuiz(
            "OOP Concepts Quiz",
            "Dr. Smith",
            "Test your OOP knowledge",
            15,
            20
        );
        
        System.out.println("\n--- Adding quiz (Marie won't be notified) ---");
        oopSubject.addMedia(quiz);
        
        System.out.println("\n--- Updated notification counts ---");
        System.out.println(student1.getFullName() + ": " + student1.getUnreadNotificationCount() + " unread");
        System.out.println(student2.getFullName() + ": " + student2.getUnreadNotificationCount() + " unread");
        System.out.println(student3.getFullName() + ": " + student3.getUnreadNotificationCount() + " unread");
    }
    
    /**
     * Demonstrates the Factory Registry for extensibility.
     */
    private static void demoFactoryRegistry() {
        System.out.println("\n" + "=".repeat(60));
        System.out.println("4. FACTORY REGISTRY - Extensibility");
        System.out.println("=".repeat(60));
        
        // Get the singleton registry
        MediaFactoryRegistry registry = MediaFactoryRegistry.getInstance();
        
        // Show registered types
        System.out.println("\n--- Registered Media Types ---");
        for (String type : registry.getRegisteredTypes()) {
            MediaFactory factory = registry.getFactory(type);
            System.out.println("  - " + type + ": " + factory.getMediaTypeDescription());
        }
        
        // Create media using registry (no direct factory reference needed)
        System.out.println("\n--- Creating media through registry ---");
        
        Media doc = registry.createMedia(
            "Document",
            "Introduction to Algorithms",
            "Prof. Cormen",
            "Algorithm design and analysis"
        );
        System.out.println("Created: " + doc);
        
        Media video = registry.createMedia(
            "VideoLesson",
            "Machine Learning Basics",
            "Dr. Ng",
            "Introduction to ML concepts"
        );
        System.out.println("Created: " + video);
        
        Media quiz = registry.createMedia(
            "OnlineQuiz",
            "Data Structures Test",
            "Prof. Sedgewick",
            "Comprehensive DS test"
        );
        System.out.println("Created: " + quiz);
        
        // Demonstrate extensibility (adding a new type without modifying existing code)
        System.out.println("\n--- Demonstrating Extensibility ---");
        System.out.println("To add a new media type (e.g., EducationalGame):");
        System.out.println("  1. Create EducationalGame extends Media");
        System.out.println("  2. Create EducationalGameFactory extends MediaFactory");
        System.out.println("  3. Register: registry.registerFactory(\"EducationalGame\", new EducationalGameFactory())");
        System.out.println("  No existing code needs to be modified! (Open/Closed Principle)");
        
        System.out.println("\n" + "=".repeat(60));
        System.out.println("Demo Complete!");
        System.out.println("=".repeat(60));
    }
}

package com.issae.library.core;

import com.issae.library.composite.AcademicComponent;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

/**
 * Represents an academic specialty (major/program) in the library system.
 * 
 * Specialty is a COMPOSITE in the Composite pattern - it contains
 * Subject children and aggregates their properties.
 * 
 * Design Pattern: Composite
 * - Composite element that contains Subject leaves
 * - Aggregates media counts and student counts from children
 * - Enables uniform treatment of the academic hierarchy
 * 
 * @author ISSAE-Cnam Development Team
 * @version 1.0
 */
public class Specialty implements AcademicComponent {
    
    private static final long serialVersionUID = 1L;
    
    /** Unique identifier for this specialty */
    private final String id;
    
    /** Specialty name (e.g., "Computer Science", "Information Systems") */
    private String name;
    
    /** Specialty code (e.g., "CS", "IS") */
    private String code;
    
    /** Description of the specialty */
    private String description;
    
    /** Subjects (children) in this specialty */
    private List<Subject> subjects;
    
    /** Students enrolled in this specialty */
    private List<Student> students;
    
    /** Parent department (if applicable) */
    private AcademicComponent parent;
    
    /**
     * Creates a new Specialty with the specified details.
     * 
     * @param name Specialty name
     * @param code Specialty code
     * @param description Specialty description
     */
    public Specialty(String name, String code, String description) {
        this.id = UUID.randomUUID().toString();
        this.name = name;
        this.code = code;
        this.description = description;
        this.subjects = new ArrayList<>();
        this.students = new ArrayList<>();
    }
    
    /**
     * Creates a Specialty with explicit ID (for import/deserialization).
     * 
     * @param id Existing unique identifier
     * @param name Specialty name
     * @param code Specialty code
     * @param description Specialty description
     */
    public Specialty(String id, String name, String code, String description) {
        this.id = id;
        this.name = name;
        this.code = code;
        this.description = description;
        this.subjects = new ArrayList<>();
        this.students = new ArrayList<>();
    }
    
    // ==================== Subject Management ====================
    
    /**
     * Adds a subject to this specialty.
     * 
     * @param subject The subject to add
     */
    public void addSubject(Subject subject) {
        if (!subjects.contains(subject)) {
            subjects.add(subject);
            subject.setSpecialty(this);
        }
    }
    
    /**
     * Removes a subject from this specialty.
     * 
     * @param subject The subject to remove
     * @return true if the subject was removed
     */
    public boolean removeSubject(Subject subject) {
        if (subjects.remove(subject)) {
            subject.setSpecialty(null);
            return true;
        }
        return false;
    }
    
    /**
     * Gets all subjects in this specialty.
     * 
     * @return Unmodifiable list of subjects
     */
    public List<Subject> getSubjects() {
        return Collections.unmodifiableList(subjects);
    }
    
    /**
     * Finds a subject by its code.
     * 
     * @param subjectCode The code to search for
     * @return The subject, or null if not found
     */
    public Subject getSubjectByCode(String subjectCode) {
        for (Subject subject : subjects) {
            if (subject.getCode().equalsIgnoreCase(subjectCode)) {
                return subject;
            }
        }
        return null;
    }
    
    /**
     * Finds a subject by its name.
     * 
     * @param subjectName The name to search for
     * @return The subject, or null if not found
     */
    public Subject getSubjectByName(String subjectName) {
        for (Subject subject : subjects) {
            if (subject.getName().equalsIgnoreCase(subjectName)) {
                return subject;
            }
        }
        return null;
    }
    
    // ==================== Student Management ====================
    
    /**
     * Enrolls a student in this specialty.
     * 
     * @param student The student to enroll
     */
    public void enrollStudent(Student student) {
        if (!students.contains(student)) {
            students.add(student);
            student.setSpecialty(this);
        }
    }
    
    /**
     * Unenrolls a student from this specialty.
     * 
     * @param student The student to unenroll
     * @return true if the student was unenrolled
     */
    public boolean unenrollStudent(Student student) {
        if (students.remove(student)) {
            student.setSpecialty(null);
            return true;
        }
        return false;
    }
    
    /**
     * Gets all students in this specialty.
     * 
     * @return Unmodifiable list of students
     */
    public List<Student> getStudents() {
        return Collections.unmodifiableList(students);
    }
    
    /**
     * Gets all media resources across all subjects in this specialty.
     * 
     * @return List of all media
     */
    public List<Media> getAllMedia() {
        List<Media> allMedia = new ArrayList<>();
        for (Subject subject : subjects) {
            allMedia.addAll(subject.getMediaResources());
        }
        return allMedia;
    }
    
    // ==================== Composite Pattern Implementation ====================
    
    @Override
    public String getId() {
        return id;
    }
    
    @Override
    public String getName() {
        return name;
    }
    
    @Override
    public String getDescription() {
        return description;
    }
    
    @Override
    public int getMediaCount() {
        int total = 0;
        for (Subject subject : subjects) {
            total += subject.getMediaCount();
        }
        return total;
    }
    
    @Override
    public int getStudentCount() {
        return students.size();
    }
    
    @Override
    public void display(int indent) {
        String indentation = "  ".repeat(indent);
        System.out.println(indentation + "├─ Specialty: " + code + " - " + name + 
            " [" + subjects.size() + " subjects, " + students.size() + " students, " + 
            getMediaCount() + " media]");
        
        for (Subject subject : subjects) {
            subject.display(indent + 1);
        }
    }
    
    @Override
    public boolean isComposite() {
        return true; // Specialty is a composite
    }
    
    @Override
    public List<AcademicComponent> getChildren() {
        return new ArrayList<>(subjects);
    }
    
    @Override
    public void add(AcademicComponent component) {
        if (component instanceof Subject) {
            addSubject((Subject) component);
        } else {
            throw new IllegalArgumentException("Specialty can only contain Subject components");
        }
    }
    
    @Override
    public void remove(AcademicComponent component) {
        if (component instanceof Subject) {
            removeSubject((Subject) component);
        }
    }
    
    @Override
    public AcademicComponent getChild(int index) {
        if (index < 0 || index >= subjects.size()) {
            throw new IndexOutOfBoundsException("Index: " + index + ", Size: " + subjects.size());
        }
        return subjects.get(index);
    }
    
    // ==================== Getters and Setters ====================
    
    public void setName(String name) {
        this.name = name;
    }
    
    public String getCode() {
        return code;
    }
    
    public void setCode(String code) {
        this.code = code;
    }
    
    public void setDescription(String description) {
        this.description = description;
    }
    
    public AcademicComponent getParent() {
        return parent;
    }
    
    public void setParent(AcademicComponent parent) {
        this.parent = parent;
    }
    
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        Specialty specialty = (Specialty) obj;
        return id.equals(specialty.id);
    }
    
    @Override
    public int hashCode() {
        return id.hashCode();
    }
    
    @Override
    public String toString() {
        return String.format("Specialty[%s] %s - %s (%d subjects)", code, name, description, subjects.size());
    }
}

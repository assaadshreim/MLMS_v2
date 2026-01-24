package com.issae.library.composite;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Represents an academic department containing multiple specialties.
 * 
 * Department is the top-level COMPOSITE in the Composite pattern.
 * It can contain Specialties, which in turn contain Subjects.
 * 
 * Design Pattern: Composite
 * - Top-level composite element
 * - Contains Specialty children
 * - Aggregates statistics from the entire hierarchy
 * 
 * @author ISSAE-Cnam Development Team
 * @version 1.0
 */
public class Department implements AcademicComponent {
    
    private static final long serialVersionUID = 1L;
    
    /** Unique identifier for this department */
    private final String id;
    
    /** Department name */
    private String name;
    
    /** Department code */
    private String code;
    
    /** Description of the department */
    private String description;
    
    /** Child components (specialties) */
    private List<AcademicComponent> children;
    
    /**
     * Creates a new Department with the specified details.
     * 
     * @param name Department name
     * @param code Department code
     * @param description Department description
     */
    public Department(String name, String code, String description) {
        this.id = UUID.randomUUID().toString();
        this.name = name;
        this.code = code;
        this.description = description;
        this.children = new ArrayList<>();
    }
    
    /**
     * Creates a Department with explicit ID (for import/deserialization).
     * 
     * @param id Existing unique identifier
     * @param name Department name
     * @param code Department code
     * @param description Department description
     */
    public Department(String id, String name, String code, String description) {
        this.id = id;
        this.name = name;
        this.code = code;
        this.description = description;
        this.children = new ArrayList<>();
    }
    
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
        for (AcademicComponent child : children) {
            total += child.getMediaCount();
        }
        return total;
    }
    
    @Override
    public int getStudentCount() {
        int total = 0;
        for (AcademicComponent child : children) {
            total += child.getStudentCount();
        }
        return total;
    }
    
    @Override
    public void display(int indent) {
        String indentation = "  ".repeat(indent);
        System.out.println(indentation + "Department: " + code + " - " + name + 
            " [" + children.size() + " specialties, " + getStudentCount() + " students, " + 
            getMediaCount() + " media]");
        
        for (AcademicComponent child : children) {
            child.display(indent + 1);
        }
    }
    
    @Override
    public boolean isComposite() {
        return true;
    }
    
    @Override
    public List<AcademicComponent> getChildren() {
        return new ArrayList<>(children);
    }
    
    @Override
    public void add(AcademicComponent component) {
        children.add(component);
    }
    
    @Override
    public void remove(AcademicComponent component) {
        children.remove(component);
    }
    
    @Override
    public AcademicComponent getChild(int index) {
        if (index < 0 || index >= children.size()) {
            throw new IndexOutOfBoundsException("Index: " + index + ", Size: " + children.size());
        }
        return children.get(index);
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
    
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        Department that = (Department) obj;
        return id.equals(that.id);
    }
    
    @Override
    public int hashCode() {
        return id.hashCode();
    }
    
    @Override
    public String toString() {
        return String.format("Department[%s] %s - %s", code, name, description);
    }
}

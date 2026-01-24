package com.issae.library.composite;

import java.io.Serializable;
import java.util.List;

/**
 * Component interface for the Composite pattern.
 * 
 * Design Pattern: Composite
 * - Defines the common interface for both leaf and composite elements
 * - Allows treating individual objects and compositions uniformly
 * - Used for the academic hierarchy: Department -> Specialty -> Subject
 * 
 * @author ISSAE-Cnam Development Team
 * @version 1.0
 */
public interface AcademicComponent extends Serializable {
    
    /**
     * Gets the unique identifier.
     * 
     * @return The component's ID
     */
    String getId();
    
    /**
     * Gets the name of this academic component.
     * 
     * @return The component's name
     */
    String getName();
    
    /**
     * Gets a description of this component.
     * 
     * @return The component's description
     */
    String getDescription();
    
    /**
     * Gets the total count of media resources in this component.
     * For composites, this includes all children's media.
     * 
     * @return Total number of media resources
     */
    int getMediaCount();
    
    /**
     * Gets the total count of students associated with this component.
     * For composites, this includes all children's students.
     * 
     * @return Total number of students
     */
    int getStudentCount();
    
    /**
     * Displays the hierarchical structure of this component.
     * 
     * @param indent Indentation level for nested display
     */
    void display(int indent);
    
    /**
     * Checks if this component is a composite (has children).
     * 
     * @return true if this is a composite, false if it's a leaf
     */
    boolean isComposite();
    
    /**
     * Gets the children of this component (for composites).
     * Returns an empty list for leaf components.
     * 
     * @return List of child components
     */
    List<AcademicComponent> getChildren();
    
    /**
     * Adds a child component (for composites).
     * Leaf components throw UnsupportedOperationException.
     * 
     * @param component The child to add
     */
    void add(AcademicComponent component);
    
    /**
     * Removes a child component (for composites).
     * Leaf components throw UnsupportedOperationException.
     * 
     * @param component The child to remove
     */
    void remove(AcademicComponent component);
    
    /**
     * Gets a child component by index (for composites).
     * 
     * @param index The index of the child
     * @return The child component
     * @throws IndexOutOfBoundsException if index is out of range
     */
    AcademicComponent getChild(int index);
}

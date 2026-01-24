package com.issae.library.command;

/**
 * Command interface for the Command pattern.
 * 
 * Decouples UI actions (buttons, menu items) from the business logic.
 * Each user action is encapsulated as a Command object.
 * 
 * Benefits:
 * - Undo/Redo support possible
 * - Actions can be queued, logged, or scheduled
 * - UI components don't need to know business logic
 * 
 * @author ISSAE-Cnam Development Team
 * @version 1.0
 */
public interface Command {
    
    /**
     * Executes the command action.
     */
    void execute();
    
    /**
     * Gets a description of what this command does.
     * Used for tooltips and logging.
     * 
     * @return Description of the command
     */
    String getDescription();
    
    /**
     * Checks if this command can be executed in the current state.
     * 
     * @return true if the command can be executed
     */
    default boolean canExecute() {
        return true;
    }
    
    /**
     * Undoes the command action (optional).
     * Default implementation does nothing.
     */
    default void undo() {
        // Optional: implement for undo support
    }
}

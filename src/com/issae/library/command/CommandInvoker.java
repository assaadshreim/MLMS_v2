package com.issae.library.command;

import java.util.Stack;

/**
 * Invoker that manages and executes commands.
 * Maintains history for undo/redo functionality.
 * 
 * @author ISSAE-Cnam Development Team
 * @version 1.0
 */
public class CommandInvoker {
    
    private final Stack<Command> history;
    private final Stack<Command> redoStack;
    
    public CommandInvoker() {
        this.history = new Stack<>();
        this.redoStack = new Stack<>();
    }
    
    /**
     * Executes a command and adds it to history.
     * 
     * @param command The command to execute
     */
    public void execute(Command command) {
        if (command.canExecute()) {
            command.execute();
            history.push(command);
            redoStack.clear(); // Clear redo stack on new action
        }
    }
    
    /**
     * Undoes the last command.
     */
    public void undo() {
        if (!history.isEmpty()) {
            Command command = history.pop();
            command.undo();
            redoStack.push(command);
        }
    }
    
    /**
     * Redoes the last undone command.
     */
    public void redo() {
        if (!redoStack.isEmpty()) {
            Command command = redoStack.pop();
            command.execute();
            history.push(command);
        }
    }
    
    /**
     * Checks if undo is available.
     */
    public boolean canUndo() {
        return !history.isEmpty();
    }
    
    /**
     * Checks if redo is available.
     */
    public boolean canRedo() {
        return !redoStack.isEmpty();
    }
    
    /**
     * Clears all history.
     */
    public void clearHistory() {
        history.clear();
        redoStack.clear();
    }
}

package com.issae.library.storage;

import java.io.*;
import java.util.logging.Logger;

/**
 * Abstract base class implementing Template Method pattern for persistence operations.
 * 
 * TEMPLATE METHOD PATTERN (GoF):
 * - Defines the skeleton of a persistence algorithm
 * - Defers specific steps to subclasses
 * - Common operations: validate, preProcess, save/load, postProcess
 * 
 * @author ISSAE-Cnam Development Team
 * @version 1.0
 */
public abstract class PersistenceTemplate<T> {
    
    protected static final Logger LOGGER = Logger.getLogger(PersistenceTemplate.class.getName());
    
    /**
     * Template method for saving data.
     * Defines the algorithm structure, calls hook methods.
     * 
     * @param data The data to save
     * @param filePath The destination file path
     * @throws PersistenceException if save fails
     */
    public final void save(T data, String filePath) throws PersistenceException {
        LOGGER.info("Starting save operation to: " + filePath);
        
        try {
            // Step 1: Validate
            if (!validateData(data)) {
                throw new PersistenceException("Data validation failed");
            }
            
            // Step 2: Pre-process (optional hook)
            T processedData = preProcess(data);
            
            // Step 3: Perform the actual save (implemented by subclass)
            doSave(processedData, filePath);
            
            // Step 4: Post-process (optional hook)
            postSave(filePath);
            
            LOGGER.info("Save completed successfully");
            
        } catch (Exception e) {
            LOGGER.severe("Save failed: " + e.getMessage());
            throw new PersistenceException("Save operation failed: " + e.getMessage(), e);
        }
    }
    
    /**
     * Template method for loading data.
     * 
     * @param filePath The source file path
     * @return The loaded data
     * @throws PersistenceException if load fails
     */
    public final T load(String filePath) throws PersistenceException {
        LOGGER.info("Starting load operation from: " + filePath);
        
        try {
            // Step 1: Validate file exists
            File file = new File(filePath);
            if (!file.exists()) {
                throw new FileNotFoundException("File not found: " + filePath);
            }
            if (file.length() == 0) {
                throw new PersistenceException("File is empty: " + filePath);
            }
            
            // Step 2: Pre-load hook
            preLoad(filePath);
            
            // Step 3: Perform the actual load (implemented by subclass)
            T data = doLoad(filePath);
            
            // Step 4: Post-process loaded data
            T processedData = postLoad(data);
            
            // Step 5: Validate loaded data
            if (!validateData(processedData)) {
                throw new PersistenceException("Loaded data validation failed");
            }
            
            LOGGER.info("Load completed successfully");
            return processedData;
            
        } catch (FileNotFoundException e) {
            throw new PersistenceException("File not found: " + filePath, e);
        } catch (Exception e) {
            LOGGER.severe("Load failed: " + e.getMessage());
            throw new PersistenceException("Load operation failed: " + e.getMessage(), e);
        }
    }
    
    // ============ Abstract methods to be implemented by subclasses ============
    
    /**
     * Performs the actual save operation.
     * 
     * @param data The data to save
     * @param filePath The destination file path
     * @throws Exception if save fails
     */
    protected abstract void doSave(T data, String filePath) throws Exception;
    
    /**
     * Performs the actual load operation.
     * 
     * @param filePath The source file path
     * @return The loaded data
     * @throws Exception if load fails
     */
    protected abstract T doLoad(String filePath) throws Exception;
    
    // ============ Hook methods (optional, can be overridden) ============
    
    /**
     * Validates the data before save or after load.
     * Default implementation accepts all non-null data.
     */
    protected boolean validateData(T data) {
        return data != null;
    }
    
    /**
     * Pre-processes data before saving.
     * Default implementation returns data unchanged.
     */
    protected T preProcess(T data) {
        return data;
    }
    
    /**
     * Called after successful save.
     * Default implementation does nothing.
     */
    protected void postSave(String filePath) {
        // Hook for subclasses
    }
    
    /**
     * Called before loading.
     * Default implementation does nothing.
     */
    protected void preLoad(String filePath) {
        // Hook for subclasses
    }
    
    /**
     * Post-processes data after loading.
     * Default implementation returns data unchanged.
     */
    protected T postLoad(T data) {
        return data;
    }
    
    /**
     * Custom exception for persistence errors.
     */
    public static class PersistenceException extends Exception {
        private static final long serialVersionUID = 1L;
        
        public PersistenceException(String message) {
            super(message);
        }
        
        public PersistenceException(String message, Throwable cause) {
            super(message, cause);
        }
    }
}

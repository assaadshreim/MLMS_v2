package com.issae.library.storage;

import java.io.*;

/**
 * Binary serialization implementation using Java Serialization.
 * 
 * Uses Template Method pattern from PersistenceTemplate.
 * 
 * @author ISSAE-Cnam Development Team
 * @version 1.0
 */
public class BinaryPersistence<T extends Serializable> extends PersistenceTemplate<T> {
    
    @Override
    protected void doSave(T data, String filePath) throws Exception {
        // Ensure parent directory exists
        File file = new File(filePath);
        File parent = file.getParentFile();
        if (parent != null && !parent.exists()) {
            parent.mkdirs();
        }
        
        try (ObjectOutputStream oos = new ObjectOutputStream(
                new BufferedOutputStream(new FileOutputStream(filePath)))) {
            oos.writeObject(data);
            oos.flush();
        }
    }
    
    @Override
    @SuppressWarnings("unchecked")
    protected T doLoad(String filePath) throws Exception {
        try (ObjectInputStream ois = new ObjectInputStream(
                new BufferedInputStream(new FileInputStream(filePath)))) {
            return (T) ois.readObject();
        }
    }
    
    @Override
    protected void postSave(String filePath) {
        LOGGER.info("Binary data saved to: " + filePath);
    }
    
    @Override
    protected void preLoad(String filePath) {
        LOGGER.info("Loading binary data from: " + filePath);
    }
}

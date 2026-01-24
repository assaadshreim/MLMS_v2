package com.issae.library.storage;

import com.issae.library.core.*;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 * Container class for all library data for serialization.
 * 
 * @author ISSAE-Cnam Development Team
 * @version 1.0
 */
public class LibraryDataContainer implements Serializable {
    
    private static final long serialVersionUID = 1L;
    
    private List<Specialty> specialties;
    private List<Student> students;
    private List<Media> allMedia;
    private String version;
    private long savedTimestamp;
    
    public LibraryDataContainer() {
        this.specialties = new ArrayList<>();
        this.students = new ArrayList<>();
        this.allMedia = new ArrayList<>();
        this.version = "1.0";
    }
    
    public LibraryDataContainer(List<Specialty> specialties, List<Student> students, List<Media> allMedia) {
        this.specialties = new ArrayList<>(specialties);
        this.students = new ArrayList<>(students);
        this.allMedia = new ArrayList<>(allMedia);
        this.version = "1.0";
        this.savedTimestamp = System.currentTimeMillis();
    }
    
    // Getters and setters
    public List<Specialty> getSpecialties() { return specialties; }
    public void setSpecialties(List<Specialty> specialties) { this.specialties = specialties; }
    
    public List<Student> getStudents() { return students; }
    public void setStudents(List<Student> students) { this.students = students; }
    
    public List<Media> getAllMedia() { return allMedia; }
    public void setAllMedia(List<Media> allMedia) { this.allMedia = allMedia; }
    
    public String getVersion() { return version; }
    public void setVersion(String version) { this.version = version; }
    
    public long getSavedTimestamp() { return savedTimestamp; }
    public void setSavedTimestamp(long savedTimestamp) { this.savedTimestamp = savedTimestamp; }
}

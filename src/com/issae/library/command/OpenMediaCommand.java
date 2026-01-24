package com.issae.library.command;

import com.issae.library.core.Media;
import com.issae.library.core.Student;

/**
 * Command to open/view a media resource.
 * Used by the Proxy pattern for access control and hit counting.
 * 
 * @author ISSAE-Cnam Development Team
 * @version 1.0
 */
public class OpenMediaCommand implements Command {
    
    private final Media media;
    private final Student student;
    
    public OpenMediaCommand(Media media, Student student) {
        this.media = media;
        this.student = student;
    }
    
    @Override
    public void execute() {
        if (canExecute()) {
            media.incrementAccessCount();
            media.open();
        } else {
            System.out.println("Access denied: " + student.getFullName() + 
                " cannot access " + media.getTitle());
        }
    }
    
    @Override
    public String getDescription() {
        return "Open media: " + media.getTitle();
    }
    
    @Override
    public boolean canExecute() {
        return student == null || student.hasAccessTo(media);
    }
}

package com.issae.library.command;

import com.issae.library.core.Media;
import com.issae.library.core.Subject;

/**
 * Command to add a media resource to a subject.
 * Supports undo operation.
 * 
 * @author ISSAE-Cnam Development Team
 * @version 1.0
 */
public class AddMediaCommand implements Command {
    
    private final Media media;
    private final Subject subject;
    
    public AddMediaCommand(Media media, Subject subject) {
        this.media = media;
        this.subject = subject;
    }
    
    @Override
    public void execute() {
        subject.addMedia(media);
    }
    
    @Override
    public String getDescription() {
        return "Add media '" + media.getTitle() + "' to " + subject.getName();
    }
    
    @Override
    public void undo() {
        subject.removeMedia(media);
    }
}

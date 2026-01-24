package com.issae.library.command;

import com.issae.library.core.Media;
import com.issae.library.core.Subject;

/**
 * Command to remove a media resource from a subject.
 * Supports undo operation.
 * 
 * @author ISSAE-Cnam Development Team
 * @version 1.0
 */
public class RemoveMediaCommand implements Command {
    
    private final Media media;
    private final Subject subject;
    
    public RemoveMediaCommand(Media media, Subject subject) {
        this.media = media;
        this.subject = subject;
    }
    
    @Override
    public void execute() {
        subject.removeMedia(media);
    }
    
    @Override
    public String getDescription() {
        return "Remove media '" + media.getTitle() + "' from " + subject.getName();
    }
    
    @Override
    public void undo() {
        subject.addMedia(media);
    }
}

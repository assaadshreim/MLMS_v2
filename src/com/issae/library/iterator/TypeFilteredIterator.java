package com.issae.library.iterator;

import com.issae.library.core.Media;
import java.util.List;
import java.util.NoSuchElementException;

/**
 * Iterator that filters media by type during traversal.
 * 
 * @author ISSAE-Cnam Development Team
 * @version 1.0
 */
public class TypeFilteredIterator implements MediaIterator {
    
    private final List<Media> mediaList;
    private final String targetType;
    private int currentIndex;
    private int nextValidIndex;
    private int visitedCount;
    private final int totalMatching;
    
    public TypeFilteredIterator(List<Media> mediaList, String targetType) {
        this.mediaList = mediaList;
        this.targetType = targetType;
        this.currentIndex = 0;
        this.visitedCount = 0;
        
        // Count total matching items
        int count = 0;
        for (Media media : mediaList) {
            if (media.getMediaType().equalsIgnoreCase(targetType)) {
                count++;
            }
        }
        this.totalMatching = count;
        
        findNextValid();
    }
    
    private void findNextValid() {
        nextValidIndex = -1;
        for (int i = currentIndex; i < mediaList.size(); i++) {
            if (mediaList.get(i).getMediaType().equalsIgnoreCase(targetType)) {
                nextValidIndex = i;
                break;
            }
        }
    }
    
    @Override
    public boolean hasNext() {
        return nextValidIndex >= 0 && nextValidIndex < mediaList.size();
    }
    
    @Override
    public Media next() {
        if (!hasNext()) {
            throw new NoSuchElementException("No more elements of type: " + targetType);
        }
        
        Media media = mediaList.get(nextValidIndex);
        currentIndex = nextValidIndex + 1;
        visitedCount++;
        findNextValid();
        
        return media;
    }
    
    @Override
    public void reset() {
        currentIndex = 0;
        visitedCount = 0;
        findNextValid();
    }
    
    @Override
    public int getCurrentPosition() {
        return visitedCount;
    }
    
    @Override
    public int getTotal() {
        return totalMatching;
    }
}

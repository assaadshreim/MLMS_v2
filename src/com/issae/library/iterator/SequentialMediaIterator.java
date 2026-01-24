package com.issae.library.iterator;

import com.issae.library.core.Media;
import java.util.List;
import java.util.NoSuchElementException;

/**
 * Basic sequential iterator for media collections.
 * 
 * @author ISSAE-Cnam Development Team
 * @version 1.0
 */
public class SequentialMediaIterator implements MediaIterator {
    
    private final List<Media> mediaList;
    private int currentIndex;
    
    public SequentialMediaIterator(List<Media> mediaList) {
        this.mediaList = mediaList;
        this.currentIndex = 0;
    }
    
    @Override
    public boolean hasNext() {
        return currentIndex < mediaList.size();
    }
    
    @Override
    public Media next() {
        if (!hasNext()) {
            throw new NoSuchElementException("No more elements");
        }
        return mediaList.get(currentIndex++);
    }
    
    @Override
    public void reset() {
        currentIndex = 0;
    }
    
    @Override
    public int getCurrentPosition() {
        return currentIndex;
    }
    
    @Override
    public int getTotal() {
        return mediaList.size();
    }
}

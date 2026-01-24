package com.issae.library.filter;

import com.issae.library.core.Media;
import java.util.ArrayList;
import java.util.List;

/**
 * Composite filter that applies multiple filters in sequence.
 * 
 * COMPOSITE PATTERN applied to Strategy:
 * - Allows combining multiple filters
 * - Each filter in the chain is applied sequentially (AND logic)
 * 
 * @author ISSAE-Cnam Development Team
 * @version 1.0
 */
public class CompositeFilter implements MediaFilter {
    
    private final List<MediaFilter> filters;
    
    public CompositeFilter() {
        this.filters = new ArrayList<>();
    }
    
    /**
     * Adds a filter to the composition.
     * 
     * @param filter The filter to add
     * @return This composite for fluent chaining
     */
    public CompositeFilter addFilter(MediaFilter filter) {
        if (filter != null) {
            filters.add(filter);
        }
        return this;
    }
    
    /**
     * Removes a filter from the composition.
     * 
     * @param filter The filter to remove
     * @return This composite for fluent chaining
     */
    public CompositeFilter removeFilter(MediaFilter filter) {
        filters.remove(filter);
        return this;
    }
    
    /**
     * Clears all filters.
     * 
     * @return This composite for fluent chaining
     */
    public CompositeFilter clearFilters() {
        filters.clear();
        return this;
    }
    
    @Override
    public List<Media> filter(List<Media> mediaList) {
        List<Media> result = new ArrayList<>(mediaList);
        
        for (MediaFilter filter : filters) {
            result = filter.filter(result);
        }
        
        return result;
    }
    
    @Override
    public String getDescription() {
        if (filters.isEmpty()) {
            return "No filters";
        }
        
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < filters.size(); i++) {
            if (i > 0) {
                sb.append(" AND ");
            }
            sb.append(filters.get(i).getDescription());
        }
        return sb.toString();
    }
    
    /**
     * Returns the number of active filters.
     */
    public int getFilterCount() {
        return filters.size();
    }
}

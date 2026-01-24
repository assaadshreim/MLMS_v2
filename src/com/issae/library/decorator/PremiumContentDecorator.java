package com.issae.library.decorator;

import com.issae.library.core.Media;

/**
 * Decorator that adds premium content features to media.
 * 
 * @author ISSAE-Cnam Development Team
 * @version 1.0
 */
public class PremiumContentDecorator extends MediaDecorator {
    
    private static final long serialVersionUID = 1L;
    
    private final String premiumFeature;
    private final boolean downloadable;
    private final boolean offlineAccess;
    
    public PremiumContentDecorator(Media media, String premiumFeature) {
        super(media);
        this.premiumFeature = premiumFeature;
        this.downloadable = true;
        this.offlineAccess = true;
    }
    
    @Override
    public String getDescription() {
        return decoratedMedia.getDescription() + "\n[PREMIUM] " + premiumFeature;
    }
    
    @Override
    public String getTypeSpecificInfo() {
        return decoratedMedia.getTypeSpecificInfo() + " | Premium: " + premiumFeature;
    }
    
    public String getPremiumFeature() {
        return premiumFeature;
    }
    
    public boolean isDownloadable() {
        return downloadable;
    }
    
    public boolean hasOfflineAccess() {
        return offlineAccess;
    }
}

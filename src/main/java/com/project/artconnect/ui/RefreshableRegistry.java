package com.project.artconnect.ui;

import java.util.ArrayList;
import java.util.List;

/**
 * Registry for refreshable UI controllers.
 * Allows MainController to refresh all tabs when user switches.
 */
public class RefreshableRegistry {
    private static final List<Refreshable> refreshables = new ArrayList<>();
    
    /**
     * Register a refreshable controller.
     */
    public static void register(Refreshable refreshable) {
        refreshables.add(refreshable);
    }
    
    /**
     * Refresh all registered controllers.
     */
    public static void refreshAll() {
        for (Refreshable refreshable : refreshables) {
            try {
                refreshable.refresh();
            } catch (Exception e) {
                System.err.println("Error refreshing " + refreshable.getClass().getSimpleName() + ": " + e.getMessage());
            }
        }
    }
    
    /**
     * Interface for controllers that support refresh.
     */
    public interface Refreshable {
        void refresh();
    }
}

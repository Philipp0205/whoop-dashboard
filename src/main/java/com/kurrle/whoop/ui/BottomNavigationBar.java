package com.kurrle.whoop.ui;

import com.kurrle.whoop.data.WorkoutDataService;
import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.Tag;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.dependency.JsModule;
import com.vaadin.flow.spring.annotation.SpringComponent;
import com.vaadin.flow.spring.annotation.UIScope;

/**
 * Bottom navigation bar component that wraps the React BottomNavigationElement.
 * Provides navigation between Home, Calendar, and Heatmap views.
 * Disables Calendar and Heatmap navigation when no workout data is available.
 */
@Tag("bottom-navigation-element")
@JsModule("./components/BottomNavigationComponent.tsx")
@SpringComponent
@UIScope
public class BottomNavigationBar extends Component {
    
    private final WorkoutDataService workoutDataService;
    
    public BottomNavigationBar(WorkoutDataService workoutDataService) {
        this.workoutDataService = workoutDataService;
        
        // Listen for navigation events from the React component
        getElement().addEventListener("navigate", event -> {
            // Get the path from event data using Jackson JsonNode API
            String path = event.getEventData().get("event.detail.path").asText();
            handleNavigation(path);
        }).addEventData("event.detail.path");
        
        // Update the disabled state based on data availability
        updateDisabledState();
    }
    
    private void handleNavigation(String path) {
        // Handle null or empty path as home navigation
        if (path == null) {
            path = "";
        }
        
        // Check if navigation is allowed for Calendar and Heatmap
        if (("calendar".equals(path) || "heatmap".equals(path)) && !workoutDataService.hasData()) {
            // Don't navigate if no data is available
            return;
        }
        
        // Navigate to the requested path
        UI.getCurrent().navigate(path);
    }
    
    /**
     * Update the disabled state of navigation items based on data availability
     */
    public void updateDisabledState() {
        boolean hasData = workoutDataService.hasData();
        getElement().setProperty("hasData", hasData);
    }
}

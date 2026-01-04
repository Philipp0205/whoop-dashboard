package com.kurrle.whoop.data;

import com.kurrle.whoop.Workout;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.server.VaadinSession;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

/**
 * Service to manage workout data state across the application.
 * Data is stored in VaadinSession for per-user persistence during the session.
 */
@Service
public class WorkoutDataService {
    
    private static final String SESSION_KEY_WORKOUTS = "workouts";
    private static final String SESSION_KEY_HAS_DATA = "hasWorkoutData";
    
    /**
     * Store workout data in the session
     */
    public void setWorkouts(List<Workout> workouts) {
        VaadinSession session = VaadinSession.getCurrent();
        if (session != null) {
            session.setAttribute(SESSION_KEY_WORKOUTS, new ArrayList<>(workouts));
            session.setAttribute(SESSION_KEY_HAS_DATA, !workouts.isEmpty());
            
            // Broadcast to all UIs in this session that data has been updated
            broadcastDataUpdate();
        }
    }
    
    /**
     * Get workout data from the session
     */
    @SuppressWarnings("unchecked")
    public List<Workout> getWorkouts() {
        VaadinSession session = VaadinSession.getCurrent();
        if (session != null) {
            List<Workout> workouts = (List<Workout>) session.getAttribute(SESSION_KEY_WORKOUTS);
            return workouts != null ? new ArrayList<>(workouts) : new ArrayList<>();
        }
        return new ArrayList<>();
    }
    
    /**
     * Check if workout data has been uploaded
     */
    public boolean hasData() {
        VaadinSession session = VaadinSession.getCurrent();
        if (session != null) {
            Boolean hasData = (Boolean) session.getAttribute(SESSION_KEY_HAS_DATA);
            return hasData != null && hasData;
        }
        return false;
    }
    
    /**
     * Clear all workout data from the session
     */
    public void clearData() {
        VaadinSession session = VaadinSession.getCurrent();
        if (session != null) {
            session.setAttribute(SESSION_KEY_WORKOUTS, null);
            session.setAttribute(SESSION_KEY_HAS_DATA, false);
            
            // Broadcast to all UIs in this session that data has been cleared
            broadcastDataUpdate();
        }
    }
    
    /**
     * Broadcast data update event to all UIs in the current session
     */
    private void broadcastDataUpdate() {
        VaadinSession session = VaadinSession.getCurrent();
        if (session != null) {
            for (UI ui : session.getUIs()) {
                ui.access(() -> {
                    // Trigger a custom event that components can listen to
                    ui.getElement().executeJs(
                        "window.dispatchEvent(new CustomEvent('workout-data-changed', { detail: { hasData: $0 } }))",
                        hasData()
                    );
                });
            }
        }
    }
}

package com.kurrle.whoop.calendar;

import java.util.List;
import java.util.stream.Collectors;

import com.vaadin.flow.component.Tag;
import com.vaadin.flow.component.dependency.JsModule;
import com.vaadin.flow.component.dependency.NpmPackage;
import com.vaadin.flow.component.react.ReactAdapterComponent;

/**
 * Java wrapper for the react-calendar-heatmap React component.
 * Displays a GitHub-style heatmap calendar for activity tracking.
 */
@Tag("calendar-heatmap-component")
@NpmPackage(value = "react-calendar-heatmap", version = "^1.9.0")
@JsModule("./components/CalendarHeatMapComponent.tsx")
public class CalendarHeatMap extends ReactAdapterComponent {
    
    public CalendarHeatMap() {
        // Initialize with default values for current year
        int currentYear = java.time.Year.now().getValue();
        setStartDate(currentYear + "-01-01");
        setEndDate(currentYear + "-12-31");
        setValues(List.of());
        setTitle("");
    }
    
    /**
     * Set the start date for the heatmap.
     * @param startDate Date string in format "YYYY-MM-DD"
     */
    public void setStartDate(String startDate) {
        setState("startDate", startDate);
    }
    
    /**
     * Set the end date for the heatmap.
     * @param endDate Date string in format "YYYY-MM-DD"
     */
    public void setEndDate(String endDate) {
        setState("endDate", endDate);
    }
    
    /**
     * Set the title displayed above the heatmap.
     * @param title Title text
     */
    public void setTitle(String title) {
        setState("title", title);
    }
    
    /**
     * Set the values (activity dates) for the heatmap.
     * @param values List of HeatMapValue records
     */
    public void setValues(List<HeatMapValue> values) {
        // Manually build JSON array string
        String json = values.stream()
            .map(v -> "{\"date\":\"" + v.date() + "\",\"count\":" + v.count() + "}")
            .collect(Collectors.joining(",", "[", "]"));
        setState("values", json);
    }
    
    /**
     * Represents a single value in the heatmap.
     * @param date Date string in format "YYYY-MM-DD"
     * @param count Activity count for that day
     */
    public record HeatMapValue(String date, int count) {}
}

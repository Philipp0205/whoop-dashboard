package com.kurrle.whoop.ui;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import com.kurrle.whoop.Workout;
import com.kurrle.whoop.WorkoutAnalysis;
import com.kurrle.whoop.WorkoutAnalysisService;
import com.kurrle.whoop.data.WorkoutDataService;
import com.kurrle.whoop.calendar.CalendarHeatMap;
import com.kurrle.whoop.calendar.CalendarHeatMap.HeatMapValue;
import com.vaadin.flow.component.checkbox.CheckboxGroup;
import com.vaadin.flow.component.checkbox.CheckboxGroupVariant;
import com.vaadin.flow.component.dependency.CssImport;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.kurrle.base.ui.MainLayout;
import com.vaadin.flow.component.select.Select;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;

@Route(value = "heatmap", layout = MainLayout.class)
@PageTitle("Heat Map")
@CssImport("./styles.css")
public class HeatMapView extends VerticalLayout {

    private final WorkoutAnalysisService workoutAnalysisService;
    private final WorkoutDataService workoutDataService;
    private final Div controlsSection;
    private final Div heatmapsContainer;
    
    private Select<Integer> yearSelect;
    private CheckboxGroup<String> activityCheckboxGroup;

    public HeatMapView(
            WorkoutAnalysisService workoutAnalysisService,
            WorkoutDataService workoutDataService) {
        this.workoutAnalysisService = workoutAnalysisService;
        this.workoutDataService = workoutDataService;
        
        setSizeFull();
        setPadding(false);
        setSpacing(false);
        addClassName("dashboard-view");
        
        // Create controls section (year and activity selectors)
        controlsSection = createFiltersSection();
        
        // Create heatmaps container
        heatmapsContainer = new Div();
        heatmapsContainer.setWidthFull();
        heatmapsContainer.addClassName("heatmaps-container");
        
        // Create main content area
        VerticalLayout contentLayout = new VerticalLayout();
        contentLayout.setWidthFull();
        contentLayout.setHeight(null);
        contentLayout.setPadding(false);
        contentLayout.setSpacing(false);
        contentLayout.addClassName("dashboard-content-layout");
        
        contentLayout.add(controlsSection, heatmapsContainer);
        
        add(contentLayout);
        
        // Load persisted workout data
        loadWorkoutData();
    }
    
    private Div createFiltersSection() {
        Div section = new Div();
        section.setWidthFull();
        section.addClassName("dashboard-section");
        
        H3 title = new H3("Filters");
        title.addClassName("section-title");
        
        // Year selector
        yearSelect = new Select<>();
        yearSelect.setLabel("Year");
        yearSelect.setWidth("200px");
        yearSelect.addValueChangeListener(event -> {
            if (event.getValue() != null) {
                updateHeatmaps();
            }
        });
        
        // Activity multi-select (checkbox group)
        activityCheckboxGroup = new CheckboxGroup<>();
        activityCheckboxGroup.setLabel("Select Activities");
        activityCheckboxGroup.addThemeVariants(CheckboxGroupVariant.LUMO_VERTICAL);
        activityCheckboxGroup.addValueChangeListener(event -> {
            updateHeatmaps();
        });
        
        HorizontalLayout filtersLayout = new HorizontalLayout(yearSelect);
        filtersLayout.setDefaultVerticalComponentAlignment(FlexComponent.Alignment.END);
        filtersLayout.addClassName("filters-layout");
        
        section.add(title, filtersLayout, activityCheckboxGroup);
        return section;
    }
    
    private void loadWorkoutData() {
        // Check if workout data is available in session
        if (workoutDataService.hasData()) {
            // Initialize controls
            initializeControls();
            
            // Show sections
            controlsSection.setVisible(true);
        } else {
            // No data available, show message
            Notification.show("No workout data available. Please upload your Whoop data from the Home page.", 
                    5000, Notification.Position.MIDDLE)
                    .addThemeVariants(NotificationVariant.LUMO_CONTRAST);
        }
    }
    
    private void initializeControls() {
        List<Integer> years = workoutAnalysisService.getAvailableYears();
        yearSelect.setItems(years);
        if (!years.isEmpty()) {
            yearSelect.setValue(years.get(years.size() - 1)); // Select most recent year
        }
        
        Set<String> activities = workoutAnalysisService.getAvailableActivities();
        activityCheckboxGroup.setItems(activities);
        // No activities selected by default
    }

    
    private void updateHeatmaps() {
        heatmapsContainer.removeAll();
        
        Integer year = yearSelect.getValue();
        Set<String> selectedActivities = activityCheckboxGroup.getValue();
        
        if (year == null || selectedActivities == null || selectedActivities.isEmpty()) {
            return;
        }
        
        // Create section for heatmaps
        Div heatmapSection = new Div();
        heatmapSection.setWidthFull();
        heatmapSection.addClassName("dashboard-section");
        
        H3 sectionTitle = new H3("Activity Heat Maps - " + year);
        sectionTitle.addClassName("section-title");
        heatmapSection.add(sectionTitle);
        
        // Create responsive container for heatmaps
        Div heatmapGrid = new Div();
        heatmapGrid.addClassName("heatmap-grid");
        
        String startDate = year + "-01-01";
        String endDate = year + "-12-31";
        
        // Create a heatmap for each selected activity
        for (String activity : selectedActivities) {
            List<Workout> workouts = workoutAnalysisService.getWorkoutsByYearAndActivity(year, activity);
            
            // Group workouts by date and count
            Map<String, Integer> dateCountMap = new HashMap<>();
            for (Workout workout : workouts) {
                LocalDateTime startTime = workout.workoutStartTime();
                if (startTime != null && startTime.getYear() == year) {
                    String dateStr = startTime.toLocalDate().toString();
                    dateCountMap.put(dateStr, dateCountMap.getOrDefault(dateStr, 0) + 1);
                }
            }
            
            // Convert to HeatMapValue list
            List<HeatMapValue> values = dateCountMap.entrySet().stream()
                .map(entry -> new HeatMapValue(entry.getKey(), entry.getValue()))
                .toList();
            
            // Create heatmap component
            CalendarHeatMap heatmap = new CalendarHeatMap();
            heatmap.setTitle(getActivityEmoji(activity) + " " + activity);
            heatmap.setStartDate(startDate);
            heatmap.setEndDate(endDate);
            heatmap.setValues(values);
            heatmap.addClassName("heatmap-item");
            
            heatmapGrid.add(heatmap);
        }
        
        heatmapSection.add(heatmapGrid);
        heatmapsContainer.add(heatmapSection);
    }
    
    private String getActivityEmoji(String activity) {
        return switch (activity.toLowerCase()) {
            case "tennis" -> "🎾";
            case "running" -> "🏃";
            case "skiing" -> "⛷️";
            case "yoga" -> "🧘";
            case "strength trainer" -> "💪";
            case "cycling" -> "🚴";
            case "swimming" -> "🏊";
            case "hiking" -> "🥾";
            case "walking" -> "🚶";
            case "basketball" -> "🏀";
            case "soccer" -> "⚽";
            case "golf" -> "⛳";
            default -> "🏋️";
        };
    }
}

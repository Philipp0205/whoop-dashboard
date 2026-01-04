package com.kurrle.whoop.ui;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import com.kurrle.whoop.Workout;
import com.kurrle.whoop.WorkoutAnalysis;
import com.kurrle.whoop.WorkoutAnalysisService;
import com.kurrle.whoop.calendar.MuiCalendar;
import com.vaadin.flow.component.dependency.CssImport;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.select.Select;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;

@Route("calendar")
@PageTitle("Whoop Dashboard")
@CssImport("./styles.css")
public class CalendarView extends VerticalLayout {

    private final WorkoutAnalysisService workoutAnalysisService;
    private final Div controlsSection;
    private final Div calendarsContainer;
    
    private Select<Integer> yearSelect;
    private Select<String> activitySelect;

    public CalendarView(WorkoutAnalysisService workoutAnalysisService) {
        this.workoutAnalysisService = workoutAnalysisService;
        setWidthFull();
        setHeight(null); // Allow natural height growth
        setPadding(false);
        setSpacing(false);
        addClassName("dashboard-view");
        
        // Create controls section (year and activity selectors)
        controlsSection = createFiltersSection();
        controlsSection.setVisible(false);
        
        // Create calendars container
        calendarsContainer = new Div();
        calendarsContainer.setWidthFull();
        calendarsContainer.addClassName("calendars-container");
        
        // Create main content area
        VerticalLayout contentLayout = new VerticalLayout();
        contentLayout.setWidthFull();
        contentLayout.setHeight(null); // Allow natural height growth
        contentLayout.setPadding(false);
        contentLayout.setSpacing(false);
        contentLayout.addClassName("dashboard-content-layout");
        
        contentLayout.add(controlsSection, calendarsContainer);
        
        add(contentLayout);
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
            if (event.getValue() != null && activitySelect.getValue() != null) {
                updateCalendars(event.getValue(), activitySelect.getValue());
            }
        });
        
        // Activity selector (dropdown)
        activitySelect = new Select<>();
        activitySelect.setLabel("Select Activity");
        activitySelect.setWidth("200px");
        activitySelect.setPlaceholder("Choose an activity...");
        activitySelect.addValueChangeListener(event -> {
            String selectedActivity = event.getValue();
            if (selectedActivity != null && yearSelect.getValue() != null) {
                updateCalendars(yearSelect.getValue(), selectedActivity);
            } else {
                calendarsContainer.removeAll();
            }
        });
        
        HorizontalLayout filtersLayout = new HorizontalLayout(yearSelect, activitySelect);
        filtersLayout.setDefaultVerticalComponentAlignment(FlexComponent.Alignment.END);
        filtersLayout.addClassName("filters-layout");
        
        section.add(title, filtersLayout);
        return section;
    }
    
    private void processWhoopData(String fileName, InputStream inputStream) {
        try {
            WorkoutAnalysis analysis = workoutAnalysisService.analyzeWorkouts(inputStream);
            
            // Initialize controls
            initializeControls();
            
            // Show sections
            controlsSection.setVisible(true);
            
        } catch (Exception e) {
            e.printStackTrace();
            Notification.show("Error analyzing workout data: " + e.getMessage(), 
                    5000, Notification.Position.MIDDLE)
                    .addThemeVariants(NotificationVariant.LUMO_ERROR);
        }
    }
    
    private void initializeControls() {
        List<Integer> years = workoutAnalysisService.getAvailableYears();
        yearSelect.setItems(years);
        if (!years.isEmpty()) {
            yearSelect.setValue(years.get(years.size() - 1)); // Select most recent year
        }
        
        Set<String> activities = workoutAnalysisService.getAvailableActivities();
        activitySelect.setItems(activities);
        // No activities selected by default
    }
    
    private void updateCalendars(int year, String activity) {
        calendarsContainer.removeAll();
        
        // Get workouts for the selected year and activity
        List<Workout> workouts = workoutAnalysisService.getWorkoutsByYearAndActivity(year, activity);
        
        // Create section for calendars
        Div calendarSection = new Div();
        calendarSection.setWidthFull();
        calendarSection.addClassName("dashboard-section");
        
        H3 sectionTitle = new H3(activity + " - " + year);
        sectionTitle.addClassName("section-title");
        
        // Create responsive grid of calendars (12 total - one for each month)
        // 1 column on mobile (< 640px), 2 columns on tablet (640-1024px), 3 columns on desktop (>= 1024px)
        Div gridContainer = new Div();
        gridContainer.addClassName("calendar-grid");
        gridContainer.addClassName("calendar-grid-container");
        
        // Add exactly 12 calendars (one for each month)
        for (int month = 1; month <= 12; month++) {
            // Find all workout days for this month
            final int currentMonth = month;
            List<Integer> highlightedDays = workouts.stream()
                .filter(w -> w.workoutStartTime() != null)
                .filter(w -> w.workoutStartTime().getYear() == year)
                .filter(w -> w.workoutStartTime().getMonthValue() == currentMonth)
                .map(w -> w.workoutStartTime().getDayOfMonth())
                .distinct()
                .toList();
            
            MuiCalendar calendar = new MuiCalendar();
            calendar.setMonth(month);
            calendar.setYear(year);
            calendar.setHighlightedDays(highlightedDays);
            calendar.addClassName("calendar-item");
            gridContainer.add(calendar);
        }
        
        calendarSection.add(sectionTitle, gridContainer);
        calendarsContainer.add(calendarSection);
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
            default -> "🏋️";
        };
    }
    
    private void loadSampleData() {
        try {
            InputStream sampleCsv = getClass().getResourceAsStream("/data/my_whoop_data_2026_01_03/workouts.csv");
            if (sampleCsv != null) {
                List<Workout> workouts = parseSampleCsv(sampleCsv);
                workoutAnalysisService.setAllWorkouts(workouts);
                
                // Analyze all workouts
                var validWorkouts = workouts.stream()
                    .filter(w -> w.workoutStartTime() != null)
                    .toList();
                
                Map<String, Integer> activityCounts = new HashMap<>();
                for (var workout : validWorkouts) {
                    String activity = workout.activityName();
                    activityCounts.put(activity, activityCounts.getOrDefault(activity, 0) + 1);
                }
                
                WorkoutAnalysis analysis = new WorkoutAnalysis(validWorkouts.size(), activityCounts, 0); // 0 means all years
                
                // Initialize controls
                initializeControls();
                
                // Show sections
                controlsSection.setVisible(true);
                
                Notification.show("Sample data loaded successfully!", 
                        3000, Notification.Position.BOTTOM_END)
                        .addThemeVariants(NotificationVariant.LUMO_SUCCESS);
                
            } else {
                Notification.show("No sample data found in resources", 
                        3000, Notification.Position.MIDDLE)
                        .addThemeVariants(NotificationVariant.LUMO_ERROR);
            }
        } catch (Exception e) {
            e.printStackTrace();
            Notification.show("Error loading sample data: " + e.getMessage(), 
                    5000, Notification.Position.MIDDLE)
                    .addThemeVariants(NotificationVariant.LUMO_ERROR);
        }
    }
    
    private List<Workout> parseSampleCsv(InputStream csvInputStream) throws Exception {
        List<Workout> workouts = new ArrayList<>();
        
        try (java.io.BufferedReader reader = new java.io.BufferedReader(new java.io.InputStreamReader(csvInputStream))) {
            reader.readLine(); // Skip header
            
            String line;
            while ((line = reader.readLine()) != null) {
                try {
                    String[] parts = line.split(",(?=(?:[^\"]*\"[^\"]*\")*[^\"]*$)", -1);
                    
                    workouts.add(new Workout(
                        parseDateTime(parts[0]),
                        parseDateTime(parts[1]),
                        parts[2],
                        parseDateTime(parts[3]),
                        parseDateTime(parts[4]),
                        parseInteger(parts[5]),
                        parts[6],
                        parseDouble(parts[7]),
                        parseDouble(parts[8]),
                        parseInteger(parts[9]),
                        parseInteger(parts[10]),
                        parseDouble(parts[11]),
                        parseDouble(parts[12]),
                        parseDouble(parts[13]),
                        parseDouble(parts[14]),
                        parseDouble(parts[15]),
                        parseBoolean(parts[16])
                    ));
                } catch (Exception e) {
                    // Skip invalid lines
                }
            }
        }
        
        return workouts;
    }
    
    private java.time.LocalDateTime parseDateTime(String value) {
        if (value == null || value.trim().isEmpty()) {
            return null;
        }
        try {
            return java.time.LocalDateTime.parse(value.trim(), java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        } catch (Exception e) {
            return null;
        }
    }
    
    private Integer parseInteger(String value) {
        if (value == null || value.trim().isEmpty()) {
            return null;
        }
        try {
            return Integer.parseInt(value.trim());
        } catch (NumberFormatException e) {
            return null;
        }
    }
    
    private Double parseDouble(String value) {
        if (value == null || value.trim().isEmpty()) {
            return null;
        }
        try {
            return Double.parseDouble(value.trim());
        } catch (NumberFormatException e) {
            return null;
        }
    }
    
    private Boolean parseBoolean(String value) {
        if (value == null || value.trim().isEmpty()) {
            return null;
        }
        return Boolean.parseBoolean(value.trim());
    }
}

package com.kurrle.whoop.ui;

import java.util.List;
import java.util.Set;

import com.kurrle.base.ui.MainLayout;
import com.kurrle.whoop.Workout;
import com.kurrle.whoop.WorkoutAnalysisService;
import com.kurrle.whoop.data.WorkoutDataService;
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

@Route(value = "calendar", layout = MainLayout.class)
@PageTitle("Whoop Dashboard")
@CssImport("./styles.css")
public class CalendarView extends VerticalLayout {

    private final WorkoutAnalysisService workoutAnalysisService;
    private final WorkoutDataService workoutDataService;
    private final Div controlsSection;
    private final Div calendarsContainer;
    
    private Select<Integer> yearSelect;
    private Select<String> activitySelect;

    public CalendarView(
            WorkoutAnalysisService workoutAnalysisService,
            WorkoutDataService workoutDataService) {
        this.workoutAnalysisService = workoutAnalysisService;
        this.workoutDataService = workoutDataService;
        
        setWidthFull();
        setHeight(null); // Allow natural height growth
        setPadding(false);
        setSpacing(false);
        addClassName("dashboard-view");
        
        // Create controls section (year and activity selectors)
        controlsSection = createFiltersSection();
        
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
}

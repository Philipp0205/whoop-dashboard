package com.kurrle.whoop.ui;

import java.io.InputStream;
import java.util.List;

import com.kurrle.base.ui.MainLayout;
import com.kurrle.whoop.Workout;
import com.kurrle.whoop.WorkoutAnalysisService;
import com.kurrle.whoop.data.WorkoutDataService;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;

@Route(value = "", layout = MainLayout.class)
@PageTitle("Home - Whoop Dashboard")
public class HomeView extends VerticalLayout {

    private final WhoopUploadSection uploadSection;
    private final WhoopExportInstructionsCard instructionsCard;
    private final WorkoutAnalysisService workoutAnalysisService;
    private final WorkoutDataService workoutDataService;
	
	public HomeView(
	        WorkoutAnalysisService workoutAnalysisService,
	        WorkoutDataService workoutDataService) {
	    this.workoutAnalysisService = workoutAnalysisService;
	    this.workoutDataService = workoutDataService;
	    
		setSizeFull();
		setAlignItems(FlexComponent.Alignment.CENTER);
		setJustifyContentMode(FlexComponent.JustifyContentMode.START);
		setPadding(true);
		getStyle()
			.set("background-color", "#f5f7fa")
			.set("overflow-y", "auto");
		
		// Container for content with max width
		VerticalLayout contentContainer = new VerticalLayout();
		contentContainer.setMaxWidth("900px");
		contentContainer.setWidthFull();
		contentContainer.setPadding(false);
		contentContainer.setSpacing(true);
		contentContainer.getStyle().set("gap", "var(--lumo-space-l)");
		
		// Create export instructions card
        instructionsCard = new WhoopExportInstructionsCard();
		
		// Create upload section (reusable component)
        uploadSection = new WhoopUploadSection();
        uploadSection.setOnUploadSuccess(this::processWhoopData);
        uploadSection.setOnLoadSampleData(this::loadSampleData);
		
        contentContainer.add(instructionsCard, uploadSection);
		add(contentContainer);
	}
	
	private void processWhoopData(String fileName, InputStream inputStream) {
	    try {
	        // Parse and analyze the workout data (this also stores it in session)
	        var analysis = workoutAnalysisService.analyzeWorkouts(inputStream);
	        
	        // Update the bottom navigation bar to enable Calendar and Heatmap
	        // Access the parent MainLayout and update the bottom navigation state
	        getParent().ifPresent(parent -> {
	            if (parent instanceof MainLayout layout) {
	                layout.updateBottomNavigationState();
	            }
	        });
	        
	        // Show success message
	        Notification.show(
	            String.format("Processed %d workouts from %s", 
	                analysis.totalWorkouts(), fileName),
	            3000, 
	            Notification.Position.BOTTOM_END)
	            .addThemeVariants(NotificationVariant.LUMO_SUCCESS);
	        
	    } catch (Exception e) {
	        Notification.show(
	            "Error processing workout data: " + e.getMessage(),
	            5000,
	            Notification.Position.MIDDLE)
	            .addThemeVariants(NotificationVariant.LUMO_ERROR);
	    }
	}
	
	private void loadSampleData() {
	    // TODO: Implement sample data loading if needed
	    Notification.show(
	        "Sample data loading not yet implemented",
	        3000,
	        Notification.Position.BOTTOM_END)
	        .addThemeVariants(NotificationVariant.LUMO_CONTRAST);
	}
}

package com.kurrle.whoop.ui;

import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;

@Route("")
@PageTitle("Home - Whoop Dashboard")
public class HomeView extends VerticalLayout {

    private final WhoopUploadSection uploadSection;
    private final WhoopExportInstructionsCard instructionsCard;
	
	public HomeView() {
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
//        uploadSection.setOnUploadSuccess(this::processWhoopData);
//        uploadSection.setOnLoadSampleData(this::loadSampleData);
		
        contentContainer.add(instructionsCard, uploadSection);
		add(contentContainer);
	}
}

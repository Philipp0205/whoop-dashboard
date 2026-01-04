package com.kurrle.whoop.ui;

import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;

@Route("")
@PageTitle("Home - Whoop Dashboard")
public class HomeView extends VerticalLayout {

    private final WhoopUploadSection uploadSection;
	
	public HomeView() {
		setSizeFull();
		setAlignItems(FlexComponent.Alignment.CENTER);
		setJustifyContentMode(FlexComponent.JustifyContentMode.CENTER);
		
		
		// another card compoment that explains how to get the whoop data
		Div infoCard = new Div();
		infoCard.addClassName("info-card");
		infoCard.setWidth("400px");
		infoCard.add("<h2>Welcome to the Whoop Dashboard</h2>"
				+ "<p>To get started, please export your data from the Whoop app. "
				+ "Once you have the <code>my_whoop_data_*.zip"
				+ "</code> file, you can upload it below to analyze your workouts and view activity patterns.</p>"
				+ "<p>If you don't have a Whoop account yet, you can sign up");
		
		  // Create upload section (reusable component)
        uploadSection = new WhoopUploadSection();
//        uploadSection.setOnUploadSuccess(this::processWhoopData);
//        uploadSection.setOnLoadSampleData(this::loadSampleData);
		
		add(infoCard, uploadSection);
	}
}

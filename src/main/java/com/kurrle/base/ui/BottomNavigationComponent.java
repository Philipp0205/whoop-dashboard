package com.kurrle.base.ui;

import com.vaadin.flow.component.Tag;
import com.vaadin.flow.component.dependency.JsModule;
import com.vaadin.flow.component.dependency.NpmPackage;
import com.vaadin.flow.component.react.ReactAdapterComponent;

@Tag("bottom-navigation-element")
@NpmPackage(value = "@mui/material", version = "^6.1.0")
@NpmPackage(value = "@mui/icons-material", version = "^6.1.0")
@NpmPackage(value = "@emotion/react", version = "^11.13.0")
@JsModule("./components/BottomNavigationComponent.tsx")
public class BottomNavigationComponent extends ReactAdapterComponent {

	public BottomNavigationComponent() {
		// Set initial path
		setState("currentPath", "");

		// Listen for navigate events from React
		getElement().addEventListener("navigate", event -> {
			System.out.println("Navigation event received" + event.getEventData().get("event.detail.path").asText());
			String path = event.getEventData().get("event.detail.path").asText();
			getUI().ifPresent(ui -> ui.navigate(path));
		}).addEventData("event.detail.path");

	}
    
    private void setCurrentPath(String path) {
    	setState("currentPath", path);
    }
}

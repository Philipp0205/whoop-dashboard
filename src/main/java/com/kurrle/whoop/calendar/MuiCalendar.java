package com.kurrle.whoop.calendar;

import java.util.List;
import java.util.stream.Collectors;

import com.vaadin.flow.component.Tag;
import com.vaadin.flow.component.dependency.JsModule;
import com.vaadin.flow.component.dependency.NpmPackage;
import com.vaadin.flow.component.react.ReactAdapterComponent;

@Tag("mui-calendar")
@NpmPackage(value = "@mui/x-date-pickers", version = "^8.23.0")
@NpmPackage(value = "@mui/material", version = "^5.18.0")
@NpmPackage(value = "@mui/icons-material", version = "^5.15.0")
@NpmPackage(value = "@emotion/react", version = "^11.14.0")
@NpmPackage(value = "@emotion/styled", version = "^11.14.1")
@NpmPackage(value = "dayjs", version = "^1.11.13")
@JsModule("./components/MuiCalendar.tsx")
public class MuiCalendar extends ReactAdapterComponent {
	
	public MuiCalendar() {
		// Initialize with default values
		setMonth(1);
		setYear(java.time.Year.now().getValue());
		setHighlightedDays(List.of());
	}
	
	public void setMonth(int month) {
		getElement().setAttribute("month", String.valueOf(month));
	}
	
	public void setYear(int year) {
		getElement().setAttribute("year", String.valueOf(year));
	}
	
	public void setHighlightedDays(List<Integer> days) {
		// Manually build JSON array string
		String json = days.stream()
			.map(String::valueOf)
			.collect(Collectors.joining(",", "[", "]"));
		getElement().setAttribute("highlighted-days", json);
	}
}

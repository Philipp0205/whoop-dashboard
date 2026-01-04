package com.kurrle.whoop.ui;

import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.html.OrderedList;
import com.vaadin.flow.component.html.ListItem;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.Icon;
import com.vaadin.flow.component.icon.VaadinIcon;

/**
 * Card component that provides instructions on how to export Whoop data.
 * Matches the aesthetic style of WhoopUploadSection.
 */
public class WhoopExportInstructionsCard extends Div {

    public WhoopExportInstructionsCard() {
        setWidthFull();
        addClassName("dashboard-section");
        addClassName("export-instructions-card");
        
        // Title with icon
        Div titleContainer = new Div();
        titleContainer.getStyle()
            .set("display", "flex")
            .set("align-items", "center")
            .set("gap", "var(--lumo-space-m)")
            .set("margin-bottom", "var(--lumo-space-m)");
        
        Icon infoIcon = VaadinIcon.INFO_CIRCLE.create();
        infoIcon.setSize("28px");
        infoIcon.getStyle().set("color", "var(--lumo-primary-color)");
        
        H2 title = new H2("How to Export Your Whoop Data");
        title.addClassName("section-title");
        title.getStyle().set("margin", "0");
        
        titleContainer.add(infoIcon, title);
        
        // Introduction paragraph
        Paragraph intro = new Paragraph(
            "Follow these simple steps to download your personal Whoop data from the mobile app:"
        );
        intro.addClassName("secondary-text");
        intro.getStyle().set("margin-top", "0");
        
        // Numbered instructions list
        OrderedList instructionsList = new OrderedList();
        instructionsList.getStyle()
            .set("line-height", "1.8")
            .set("margin-left", "var(--lumo-space-m)")
            .set("padding-left", "var(--lumo-space-m)");
        
        ListItem step1 = new ListItem();
        step1.add(createStepText("Open the ", "Whoop mobile app", " on your smartphone"));
        
        ListItem step2 = new ListItem();
        step2.add(createStepText("Tap on your ", "profile icon", " (bottom right corner)"));
        
        ListItem step3 = new ListItem();
        step3.add(createStepText("Select ", "Settings", " from the menu"));
        
        ListItem step4 = new ListItem();
        step4.add(createStepText("Scroll down and tap ", "Privacy and Data", ""));
        
        ListItem step5 = new ListItem();
        step5.add(createStepText("Tap ", "Download My Data", ""));
        
        ListItem step6 = new ListItem();
        step6.add(createStepText("Confirm your request - you'll receive an email when your data is ready (usually within 24 hours)", "", ""));
        
        ListItem step7 = new ListItem();
        step7.add(createStepText("Download the ", "my_whoop_data_*.zip", " file from the email"));
        
        instructionsList.add(step1, step2, step3, step4, step5, step6, step7);
        
        // Tips section
        Div tipsSection = new Div();
        tipsSection.getStyle()
            .set("margin-top", "var(--lumo-space-l)")
            .set("padding", "var(--lumo-space-m)")
            .set("background-color", "var(--lumo-contrast-5pct)")
            .set("border-radius", "var(--lumo-border-radius-m)")
            .set("border-left", "4px solid var(--lumo-primary-color)");
        
        H3 tipsTitle = new H3("💡 Tips");
        tipsTitle.getStyle()
            .set("margin-top", "0")
            .set("margin-bottom", "var(--lumo-space-s)")
            .set("font-size", "var(--lumo-font-size-m)");
        
        Paragraph tip1 = new Paragraph("• The data export includes all your workouts, recovery, sleep, and strain data");
        tip1.getStyle()
            .set("margin", "var(--lumo-space-xs) 0")
            .set("color", "var(--lumo-secondary-text-color)");
        
        Paragraph tip2 = new Paragraph("• The file is typically 5-20 MB depending on how long you've been using Whoop");
        tip2.getStyle()
            .set("margin", "var(--lumo-space-xs) 0")
            .set("color", "var(--lumo-secondary-text-color)");
        
        Paragraph tip3 = new Paragraph("• You can request a new export anytime to get updated data");
        tip3.getStyle()
            .set("margin", "var(--lumo-space-xs) 0")
            .set("color", "var(--lumo-secondary-text-color)");
        
        tipsSection.add(tipsTitle, tip1, tip2, tip3);
        
        add(titleContainer, intro, instructionsList, tipsSection);
    }
    
    /**
     * Helper method to create styled text with emphasis on key terms
     */
    private Span createStepText(String before, String emphasis, String after) {
        Span container = new Span();
        
        if (!before.isEmpty()) {
            Span beforeText = new Span(before);
            container.add(beforeText);
        }
        
        if (!emphasis.isEmpty()) {
            Span emphasizedText = new Span(emphasis);
            emphasizedText.getStyle()
                .set("font-weight", "600")
                .set("color", "var(--lumo-primary-text-color)");
            container.add(emphasizedText);
        }
        
        if (!after.isEmpty()) {
            Span afterText = new Span(after);
            container.add(afterText);
        }
        
        return container;
    }
}

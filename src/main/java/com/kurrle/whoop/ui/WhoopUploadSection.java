package com.kurrle.whoop.ui;

import java.io.InputStream;
import java.util.function.BiConsumer;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.upload.Upload;
import com.vaadin.flow.component.upload.receivers.MemoryBuffer;

/**
 * Reusable upload section component for Whoop data files.
 * Can be used across different views that need to process Whoop data.
 */
public class WhoopUploadSection extends Div {
    
    private final Upload upload;
    private final MemoryBuffer buffer;
    private BiConsumer<String, InputStream> onUploadSuccess;
    private Runnable onLoadSampleData;

    public WhoopUploadSection() {
        setWidthFull();
        addClassName("dashboard-section");
        addClassName("upload-section");
        
        H2 title = new H2("Upload Your Whoop Data");
        title.addClassName("section-title");
        
        Paragraph instructions = new Paragraph(
            "Upload your Whoop data export file (my_whoop_data_*.zip) to analyze your workouts and view activity patterns."
        );
        instructions.addClassName("secondary-text");
        
        // Create upload component
        buffer = new MemoryBuffer();
        upload = new Upload(buffer);
        upload.setAcceptedFileTypes(".zip", "application/zip");
        upload.setMaxFiles(1);
        upload.setMaxFileSize(100 * 1024 * 1024); // 100 MB max
        upload.setWidthFull();
        
        // Use Upload's default button to avoid issues
        upload.getElement().setAttribute("nodrop", false);
        
        // Handle successful upload
        upload.addSucceededListener(event -> {
            System.out.println("Upload succeeded: " + event.getFileName());
            String fileName = event.getFileName();
            if (!fileName.matches("my_whoop_data_.*\\.zip")) {
                Notification.show("Please upload a file matching the pattern: my_whoop_data_*.zip", 
                        5000, Notification.Position.MIDDLE)
                        .addThemeVariants(NotificationVariant.LUMO_ERROR);
                return;
            }
            
            try {
                InputStream inputStream = buffer.getInputStream();
                if (onUploadSuccess != null) {
                    onUploadSuccess.accept(fileName, inputStream);
                }
                
                Notification.show("File uploaded successfully!", 
                        3000, Notification.Position.BOTTOM_END)
                        .addThemeVariants(NotificationVariant.LUMO_SUCCESS);
                
            } catch (Exception e) {
                Notification.show("Error processing file: " + e.getMessage(), 
                        5000, Notification.Position.MIDDLE)
                        .addThemeVariants(NotificationVariant.LUMO_ERROR);
            }
        });
        
        upload.addFailedListener(event -> {
            System.out.println("Upload failed: " + event.getReason().getMessage());
            Notification.show("Upload failed: " + event.getReason().getMessage(), 
                    5000, Notification.Position.MIDDLE)
                    .addThemeVariants(NotificationVariant.LUMO_ERROR);
        });
        
        // Add sample data button
        Button loadSampleButton = new Button("Load Sample Data", event -> {
            System.out.println("Load Sample Data button clicked");
            Notification.show("Load Sample Data clicked!", 3000, Notification.Position.BOTTOM_END);
            if (onLoadSampleData != null) {
                onLoadSampleData.run();
            }
        });
        loadSampleButton.addThemeVariants(ButtonVariant.LUMO_TERTIARY);
        loadSampleButton.getStyle().set("cursor", "pointer");
        
        HorizontalLayout buttonLayout = new HorizontalLayout(loadSampleButton);
        buttonLayout.addClassName("button-layout");
        
        add(title, instructions, upload, buttonLayout);
    }
    
    /**
     * Set the callback for when a file is successfully uploaded.
     * @param callback BiConsumer that receives the filename and input stream
     */
    public void setOnUploadSuccess(BiConsumer<String, InputStream> callback) {
        this.onUploadSuccess = callback;
    }
    
    /**
     * Set the callback for when "Load Sample Data" button is clicked.
     * @param callback Runnable to execute
     */
    public void setOnLoadSampleData(Runnable callback) {
        this.onLoadSampleData = callback;
    }
}

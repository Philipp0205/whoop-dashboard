package com.kurrle.base.ui;

import com.kurrle.whoop.ui.BottomNavigationBar;
import com.vaadin.flow.component.HasElement;
import com.vaadin.flow.component.applayout.AppLayout;
import com.vaadin.flow.component.dependency.CssImport;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.router.AfterNavigationEvent;
import com.vaadin.flow.router.AfterNavigationObserver;
import com.vaadin.flow.router.Layout;
import com.vaadin.flow.router.RouterLayout;

@Layout
@CssImport("./styles.css")
public final class MainLayout extends AppLayout implements RouterLayout, AfterNavigationObserver {

    private final BottomNavigationBar bottomNav;
    private final Div contentWrapper;

    MainLayout(BottomNavigationBar bottomNavigationBar) {
        this.bottomNav = bottomNavigationBar;
        
        addToNavbar(createHeader());
        
        // Create a wrapper for content with bottom padding
        contentWrapper = new Div();
        contentWrapper.setSizeFull();
        contentWrapper.addClassName("main-layout-content-wrapper");
        
        // Add CSS class for styling
        bottomNav.addClassName("main-layout-bottom-nav");
        
        // Add bottom navigation to the page
        getElement().appendChild(bottomNav.getElement());
    }

    private HorizontalLayout createHeader() {
        var appLogo = VaadinIcon.HEART.create();
        appLogo.setSize("32px");
        appLogo.addClassName("main-layout-app-logo");

        var appName = new H2("Whoop Dashboard");
        appName.addClassName("main-layout-app-name");

        var header = new HorizontalLayout(appLogo, appName);
        header.setAlignItems(FlexComponent.Alignment.CENTER);
        header.setSpacing(true);
        header.addClassName("main-layout-header");
        
        return header;
    }

    @Override
    public void showRouterLayoutContent(HasElement content) {
        // Let AppLayout handle the content display
        super.showRouterLayoutContent(content);
    }
    
    @Override
    public void afterNavigation(AfterNavigationEvent event) {
        // Update the bottom navigation state after each navigation
        // This ensures buttons are enabled/disabled based on current data availability
        bottomNav.updateDisabledState();
    }
    
    /**
     * Update the bottom navigation state based on current data availability.
     * Called when workout data is uploaded or cleared.
     */
    public void updateBottomNavigationState() {
        bottomNav.updateDisabledState();
    }
}

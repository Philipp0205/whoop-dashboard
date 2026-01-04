package com.kurrle.base.ui;

import com.vaadin.flow.component.HasElement;
import com.vaadin.flow.component.applayout.AppLayout;
import com.vaadin.flow.component.dependency.CssImport;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.router.Layout;
import com.vaadin.flow.router.RouterLayout;

@Layout
@CssImport("./styles.css")
public final class MainLayout extends AppLayout implements RouterLayout {

    private final BottomNavigationComponent bottomNav;
    private final Div contentWrapper;

    MainLayout() {
        addToNavbar(createHeader());
        
        // Create a wrapper for content with bottom padding
        contentWrapper = new Div();
        contentWrapper.setSizeFull();
        contentWrapper.addClassName("main-layout-content-wrapper");
        
        // Create bottom navigation
        bottomNav = new BottomNavigationComponent();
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
        if (content != null) {
            // Notify bottom nav about route changes
            if (bottomNav instanceof com.vaadin.flow.router.BeforeEnterObserver) {
                // The BeforeEnterObserver interface will be called automatically
            }
        }
        // Let AppLayout handle the content display
        super.showRouterLayoutContent(content);
    }
}

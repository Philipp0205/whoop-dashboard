# Whoop Dashboard - Data Persistence & Navigation Implementation

## Summary
This implementation adds session-based data persistence for uploaded Whoop workout data and conditionally enables/disables navigation to Calendar and HeatMap views based on whether data has been uploaded.

## Changes Made

### 1. **WorkoutDataService** (New)
**File:** `src/main/java/com/kurrle/whoop/data/WorkoutDataService.java`

A new service that manages workout data state across the application using VaadinSession:
- **`setWorkouts(List<Workout>)`**: Stores uploaded workout data in the user's session
- **`getWorkouts()`**: Retrieves stored workout data
- **`hasData()`**: Checks if workout data exists
- **`clearData()`**: Clears stored workout data
- Broadcasts data update events to all UIs in the session

### 2. **BottomNavigationBar** (New)
**File:** `src/main/java/com/kurrle/whoop/ui/BottomNavigationBar.java`

A Java wrapper component for the React BottomNavigationElement:
- Integrates with `WorkoutDataService` to check data availability
- Handles navigation events from the React component
- Blocks navigation to Calendar and HeatMap views when no data is available
- Updates disabled state via `updateDisabledState()` method

### 3. **BottomNavigationComponent.tsx** (Updated)
**File:** `src/main/frontend/components/BottomNavigationComponent.tsx`

React component for bottom navigation:
- Uses `hooks.useState` to manage `hasData` state property
- Disables Calendar and HeatMap navigation buttons when `hasData` is false
- Visual feedback: grayed out appearance with reduced opacity (0.4) and "not-allowed" cursor
- Prevents navigation attempts to disabled views

### 4. **HomeView** (Updated)
**File:** `src/main/java/com/kurrle/whoop/ui/HomeView.java`

Enhanced to persist uploaded data:
- Injects `WorkoutDataService` and `BottomNavigationBar` via constructor
- **`processWhoopData()`**: Processes uploaded files and persists workout data
  - Parses and analyzes workout data using `WorkoutAnalysisService`
  - Stores workouts in session via `workoutDataService.setWorkouts()`
  - Updates navigation bar state via `bottomNavigationBar.updateDisabledState()`
  - Shows success notification with workout count
- Adds `BottomNavigationBar` component to the view

### 5. **CalendarView** (Updated)
**File:** `src/main/java/com/kurrle/whoop/ui/CalendarView.java`

Modified to load persisted data:
- Injects `WorkoutDataService` and `BottomNavigationBar` via constructor
- **`loadWorkoutData()`**: Loads persisted workout data on view initialization
  - Retrieves workouts from `workoutDataService.getWorkouts()`
  - Initializes controls and displays data if available
  - Shows informational message if no data exists
- Removed old `processWhoopData()` and sample data methods (no longer needed)
- Adds `BottomNavigationBar` component to the view

### 6. **HeatMapView** (Updated)
**File:** `src/main/java/com/kurrle/whoop/ui/HeatMapView.java`

Modified to load persisted data:
- Injects `WorkoutDataService` and `BottomNavigationBar` via constructor
- **`loadWorkoutData()`**: Loads persisted workout data on view initialization
  - Retrieves workouts from `workoutDataService.getWorkouts()`
  - Initializes controls and displays data if available
  - Shows informational message if no data exists
- Removed old `processWhoopData()` and sample data methods (no longer needed)
- Adds `BottomNavigationBar` component to the view

## How It Works

### Data Flow
1. **User uploads Whoop data** on Home view
2. **HomeView processes the file**:
   - Parses workout data
   - Stores in `WorkoutDataService` (session-based)
   - Updates navigation bar state
3. **Navigation bar updates**:
   - Calendar and HeatMap buttons become enabled
   - Visual appearance changes (full opacity, pointer cursor)
4. **User navigates** to Calendar or HeatMap view:
   - View loads data from `WorkoutDataService`
   - Displays workout analysis and visualizations

### State Management
- **Session-based persistence**: Data persists during user's session (survives page refreshes within the same session)
- **Per-user isolation**: Each user's data is stored in their own VaadinSession
- **Reactive updates**: Changes to data availability automatically update navigation state

### Navigation Control
- **Before upload**: Calendar and HeatMap buttons are disabled (grayed out)
- **After upload**: Calendar and HeatMap buttons are enabled
- **User feedback**: Visual cues (opacity, cursor) indicate disabled state
- **Enforcement**: Navigation attempts to disabled views are blocked both in React and Java layers

## Benefits

1. **Better UX**: Users can't navigate to empty views
2. **Data persistence**: Uploaded data survives navigation between views
3. **Session-scoped**: Each user has their own data, no cross-contamination
4. **Reactive**: Navigation state automatically updates when data is uploaded
5. **Clean architecture**: Separation of concerns with dedicated data service

## Testing Recommendations

1. **Upload flow**: Test uploading Whoop data file from Home view
2. **Navigation state**: Verify Calendar/HeatMap buttons are disabled before upload
3. **Data persistence**: Navigate between views and verify data remains available
4. **Session isolation**: Test with multiple browser tabs/users
5. **Error handling**: Test with invalid files and verify error messages

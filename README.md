# Whoop Dashboard

A Vaadin Flow application with React UI for visualizing Whoop fitness data.

## Features

- 📊 **Dashboard Overview**: Summary cards showing average recovery, HRV, sleep duration, and total workouts
- 😴 **Sleep Analysis**: Sleep duration charts, sleep performance tracking, and sleep stage distribution (Light, Deep, REM)
- ❤️ **Recovery Tracking**: Recovery score trends with resting heart rate correlation
- 🏋️ **Workout Analysis**: Workout strain and calories burned, activity type distribution
- 📈 **Strain Monitoring**: Daily strain trends over time
- 💓 **HRV Trends**: Heart Rate Variability tracking for stress and recovery insights

## Getting Started

### Prerequisites

- Java 21+
- Maven 3.8+

### Running the Application

1. Start the application:
   ```bash
   ./mvnw spring-boot:run
   ```

2. Open your browser and navigate to `http://localhost:8080`

3. Upload your Whoop data export ZIP file (download from the Whoop app)

## Data Format

The application accepts Whoop data export files in ZIP format containing:
- `sleeps.csv` - Sleep data including duration, stages, and performance
- `workouts.csv` - Workout data including strain, calories, and heart rate zones
- `physiological_cycles.csv` - Daily recovery, HRV, and strain data
- `journal_entries.csv` - Daily journal entries

## Tech Stack

- **Backend**: Spring Boot 4.x, Vaadin Flow 25.x
- **Frontend**: React with Recharts for data visualization
- **UI Components**: Material UI (MUI)
- **Database**: H2 (in-memory for development)

## Project Structure

```
src/main/
├── java/com/kurrle/
│   ├── whoop/
│   │   ├── domain/         # Data models (SleepData, WorkoutData, etc.)
│   │   ├── service/        # WhoopDataService for parsing CSV files
│   │   └── ui/             # React component wrappers and views
│   └── base/ui/            # Layout components
└── frontend/
    └── components/
        └── WhoopDashboard.tsx  # React dashboard component
```

## Screenshots

The dashboard provides interactive charts showing:
- Recovery score over time with resting heart rate
- Sleep duration and performance
- Sleep stage distribution (pie chart)
- Workout strain and calories
- Activity type breakdown
- Daily strain trends
- HRV trends

## Building for Production

```bash
./mvnw -Pproduction package
```

## License

MIT License
package com.kurrle.whoop;

import com.kurrle.whoop.data.WorkoutDataService;
import org.springframework.stereotype.Service;

import java.io.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

@Service
public class WorkoutAnalysisService {
    
    private static final DateTimeFormatter DATE_TIME_FORMATTER = 
        DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    
    private final WorkoutDataService workoutDataService;
    
    public WorkoutAnalysisService(WorkoutDataService workoutDataService) {
        this.workoutDataService = workoutDataService;
    }
    
    public WorkoutAnalysis analyzeWorkouts(InputStream zipInputStream) throws IOException {
        List<Workout> allWorkouts = parseWorkoutsFromZip(zipInputStream);
        
        // Store workouts in session
        workoutDataService.setWorkouts(allWorkouts);
        
        // Analyze all workouts across all years
        List<Workout> validWorkouts = allWorkouts.stream()
            .filter(w -> w.workoutStartTime() != null)
            .toList();
        
        // Count activities
        Map<String, Integer> activityCounts = new HashMap<>();
        for (Workout workout : validWorkouts) {
            String activity = workout.activityName();
            activityCounts.put(activity, activityCounts.getOrDefault(activity, 0) + 1);
        }
        
        return new WorkoutAnalysis(validWorkouts.size(), activityCounts, 0); // 0 means all years
    }
    
    public WorkoutAnalysis analyzeWorkoutsByYear(int year) {
        List<Workout> allWorkouts = workoutDataService.getWorkouts();
        
        // Filter workouts for the specified year
        List<Workout> yearWorkouts = allWorkouts.stream()
            .filter(w -> w.workoutStartTime() != null && w.workoutStartTime().getYear() == year)
            .toList();
        
        // Count activities
        Map<String, Integer> activityCounts = new HashMap<>();
        for (Workout workout : yearWorkouts) {
            String activity = workout.activityName();
            activityCounts.put(activity, activityCounts.getOrDefault(activity, 0) + 1);
        }
        
        return new WorkoutAnalysis(yearWorkouts.size(), activityCounts, year);
    }
    
    public List<Workout> getAllWorkouts() {
        return workoutDataService.getWorkouts();
    }
    
    public List<Integer> getAvailableYears() {
        List<Workout> allWorkouts = workoutDataService.getWorkouts();
        return allWorkouts.stream()
            .filter(w -> w.workoutStartTime() != null)
            .map(w -> w.workoutStartTime().getYear())
            .distinct()
            .sorted()
            .toList();
    }
    
    public Set<String> getAvailableActivities() {
        List<Workout> allWorkouts = workoutDataService.getWorkouts();
        return allWorkouts.stream()
            .map(Workout::activityName)
            .filter(name -> name != null && !name.isEmpty())
            .collect(java.util.stream.Collectors.toCollection(TreeSet::new));
    }
    
    public List<Workout> getWorkoutsByYearAndActivity(int year, String activity) {
        List<Workout> allWorkouts = workoutDataService.getWorkouts();
        return allWorkouts.stream()
            .filter(w -> w.workoutStartTime() != null && w.workoutStartTime().getYear() == year)
            .filter(w -> activity.equals(w.activityName()))
            .toList();
    }
    
    private List<Workout> parseWorkoutsFromZip(InputStream zipInputStream) throws IOException {
        List<Workout> workouts = new ArrayList<>();
        
        // Support multiple language versions of the workouts CSV file
        List<String> possibleWorkoutFileNames = Arrays.asList(
            "workouts.csv",      // English
            "trainings.csv",     // German (Trainings.csv)
            "entrenamientos.csv", // Spanish
            "entraînements.csv",  // French
            "allenamenti.csv",    // Italian
            "treinos.csv",        // Portuguese
            "trainingen.csv",     // Dutch
            "träningar.csv",      // Swedish
            "treninger.csv"       // Norwegian
        );
        
        try (ZipInputStream zis = new ZipInputStream(zipInputStream)) {
            ZipEntry entry;
            while ((entry = zis.getNextEntry()) != null) {
                String entryName = entry.getName().toLowerCase();
                
                // Check if the entry matches any of the known workout file names
                boolean isWorkoutFile = possibleWorkoutFileNames.stream()
                    .anyMatch(fileName -> entryName.endsWith(fileName.toLowerCase()));
                
                if (isWorkoutFile) {
                    workouts = parseWorkoutsCsv(zis);
                    break;
                }
                zis.closeEntry();
            }
        }
        
        return workouts;
    }
    
    private List<Workout> parseWorkoutsCsv(InputStream csvInputStream) throws IOException {
        List<Workout> workouts = new ArrayList<>();
        
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(csvInputStream))) {
            // Skip header line
            String header = reader.readLine();
            
            String line;
            while ((line = reader.readLine()) != null) {
                try {
                    Workout workout = parseWorkoutLine(line);
                    workouts.add(workout);
                } catch (Exception e) {
                    // Skip invalid lines
                    System.err.println("Error parsing line: " + line + " - " + e.getMessage());
                }
            }
        }
        
        return workouts;
    }
    
    private Workout parseWorkoutLine(String line) {
        String[] parts = line.split(",(?=(?:[^\"]*\"[^\"]*\")*[^\"]*$)", -1);
        
        return new Workout(
            parseDateTime(parts[0]),
            parseDateTime(parts[1]),
            parts[2],
            parseDateTime(parts[3]),
            parseDateTime(parts[4]),
            parseInteger(parts[5]),
            parts[6],
            parseDouble(parts[7]),
            parseDouble(parts[8]),
            parseInteger(parts[9]),
            parseInteger(parts[10]),
            parseDouble(parts[11]),
            parseDouble(parts[12]),
            parseDouble(parts[13]),
            parseDouble(parts[14]),
            parseDouble(parts[15]),
            parseBoolean(parts[16])
        );
    }
    
    private LocalDateTime parseDateTime(String value) {
        if (value == null || value.trim().isEmpty()) {
            return null;
        }
        try {
            return LocalDateTime.parse(value.trim(), DATE_TIME_FORMATTER);
        } catch (Exception e) {
            return null;
        }
    }
    
    private Integer parseInteger(String value) {
        if (value == null || value.trim().isEmpty()) {
            return null;
        }
        try {
            return Integer.parseInt(value.trim());
        } catch (NumberFormatException e) {
            return null;
        }
    }
    
    private Double parseDouble(String value) {
        if (value == null || value.trim().isEmpty()) {
            return null;
        }
        try {
            return Double.parseDouble(value.trim());
        } catch (NumberFormatException e) {
            return null;
        }
    }
    
    private Boolean parseBoolean(String value) {
        if (value == null || value.trim().isEmpty()) {
            return null;
        }
        return Boolean.parseBoolean(value.trim());
    }
}

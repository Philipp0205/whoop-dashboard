package com.kurrle.whoop;

import java.util.Map;

public record WorkoutAnalysis(
    int totalWorkouts,
    Map<String, Integer> activityCounts,
    int currentYear
) {
    
    public String getFormattedSummary() {
        StringBuilder summary = new StringBuilder();
        if (currentYear == 0) {
            summary.append("📊 Your Workout Summary (All Years)\n\n");
        } else {
            summary.append("📊 Your Workout Summary for ").append(currentYear).append("\n\n");
        }
        summary.append("Total workouts: ").append(totalWorkouts).append("\n\n");
        
        summary.append("Activities breakdown:\n");
        activityCounts.entrySet().stream()
            .sorted((e1, e2) -> e2.getValue().compareTo(e1.getValue()))
            .forEach(entry -> {
                String emoji = getActivityEmoji(entry.getKey());
                summary.append(emoji).append(" ")
                       .append(entry.getKey()).append(": ")
                       .append(entry.getValue())
                       .append(entry.getValue() == 1 ? " time" : " times")
                       .append("\n");
            });
        
        return summary.toString();
    }
    
    private String getActivityEmoji(String activity) {
        return switch (activity.toLowerCase()) {
            case "tennis" -> "🎾";
            case "running" -> "🏃";
            case "skiing" -> "⛷️";
            case "yoga" -> "🧘";
            case "strength trainer" -> "💪";
            case "cycling" -> "🚴";
            case "swimming" -> "🏊";
            default -> "🏋️";
        };
    }
}

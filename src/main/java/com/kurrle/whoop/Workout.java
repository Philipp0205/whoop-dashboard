package com.kurrle.whoop;

import java.time.LocalDateTime;

public record Workout(
    LocalDateTime cycleStartTime,
    LocalDateTime cycleEndTime,
    String cycleTimezone,
    LocalDateTime workoutStartTime,
    LocalDateTime workoutEndTime,
    Integer durationMinutes,
    String activityName,
    Double activityStrain,
    Double energyBurned,
    Integer maxHR,
    Integer avgHR,
    Double hrZone1Pct,
    Double hrZone2Pct,
    Double hrZone3Pct,
    Double hrZone4Pct,
    Double hrZone5Pct,
    Boolean gpsEnabled
) {
}

import React from 'react';
import { Card, CardContent, CardHeader, Typography } from '@mui/material';
import CalendarHeatmap from 'react-calendar-heatmap';
import type { ReactCalendarHeatmapValue } from 'react-calendar-heatmap';
import 'react-calendar-heatmap/dist/styles.css';

interface WorkoutDataPoint {
    date: string;
    activity: string;
    duration: number;
    strain: number;
    calories: number;
    avgHR: number;
    maxHR: number;
}

interface ActivityCalendarViewProps {
    workoutData: WorkoutDataPoint[];
}

interface HeatmapValue extends ReactCalendarHeatmapValue<string> {
    date: string;
    count?: number;
}

const ActivityCalendarView: React.FC<ActivityCalendarViewProps> = ({ workoutData }) => {
    // Get date range for the calendar (last 365 days)
    const today = new Date();
    const oneYearAgo = new Date();
    oneYearAgo.setFullYear(today.getFullYear() - 1);

    // Aggregate workout data by date (sum of strain values per day)
    const heatmapValues: HeatmapValue[] = workoutData.map(workout => ({
        date: workout.date,
        count: Math.round(workout.strain * 10) // Scale strain for better visualization
    }));

    // Custom color scale based on workout strain
    const getColorClass = (value: HeatmapValue | undefined): string => {
        if (!value || !value.count || value.count === 0) {
            return 'color-empty';
        }
        if (value.count < 50) {
            return 'color-scale-1';
        }
        if (value.count < 100) {
            return 'color-scale-2';
        }
        if (value.count < 150) {
            return 'color-scale-3';
        }
        return 'color-scale-4';
    };

    return (
        <Card>
            <CardHeader
                title="Activity Calendar"
                subheader="Workout intensity over the past year"
            />
            <CardContent>
                <style>{`
                    .react-calendar-heatmap {
                        font-family: 'Roboto', sans-serif;
                    }
                    .react-calendar-heatmap text {
                        font-size: 10px;
                        fill: #666;
                    }
                    .react-calendar-heatmap .color-empty {
                        fill: #eee;
                    }
                    .react-calendar-heatmap .color-scale-1 {
                        fill: #c6e48b;
                    }
                    .react-calendar-heatmap .color-scale-2 {
                        fill: #7bc96f;
                    }
                    .react-calendar-heatmap .color-scale-3 {
                        fill: #239a3b;
                    }
                    .react-calendar-heatmap .color-scale-4 {
                        fill: #196127;
                    }
                    .react-calendar-heatmap rect:hover {
                        stroke: #555;
                        stroke-width: 1px;
                    }
                `}</style>
                <CalendarHeatmap
                    startDate={oneYearAgo}
                    endDate={today}
                    values={heatmapValues}
                    classForValue={getColorClass}
                    titleForValue={(value: HeatmapValue | undefined) => {
                        if (!value || !value.date) {
                            return 'No data';
                        }
                        const workout = workoutData.find(w => w.date === value.date);
                        if (workout) {
                            return `${value.date}: ${workout.activity} - Strain: ${workout.strain.toFixed(1)}`;
                        }
                        return `${value.date}: No activity`;
                    }}
                    showWeekdayLabels
                />
                <Typography variant="caption" color="textSecondary" sx={{ mt: 2, display: 'block' }}>
                    Less activity ← → More activity
                </Typography>
            </CardContent>
        </Card>
    );
};

export default ActivityCalendarView;

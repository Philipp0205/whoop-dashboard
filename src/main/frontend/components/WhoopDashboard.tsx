import React, { useState } from 'react';
import { ReactAdapterElement, type RenderHooks } from 'Frontend/generated/flow/ReactAdapter';
import {
    Box,
    Card,
    CardContent,
    CardHeader,
    Typography,
    Grid,
    Skeleton,
    Tabs,
    Tab,
    Chip,
    Paper
} from '@mui/material';
import {
    LineChart,
    Line,
    AreaChart,
    Area,
    BarChart,
    Bar,
    PieChart,
    Pie,
    Cell,
    XAxis,
    YAxis,
    CartesianGrid,
    Tooltip,
    Legend,
    ResponsiveContainer,
    ComposedChart
} from 'recharts';
import BedtimeIcon from '@mui/icons-material/Bedtime';
import FavoriteIcon from '@mui/icons-material/Favorite';
import FitnessCenterIcon from '@mui/icons-material/FitnessCenter';
import ShowChartIcon from '@mui/icons-material/ShowChart';
import TimelineIcon from '@mui/icons-material/Timeline';
import CalendarMonthIcon from '@mui/icons-material/CalendarMonth';
import ActivityCalendarView from './ActivityCalendarView';

interface SleepDataPoint {
    date: string;
    sleepPerformance: number;
    asleepDuration: number;
    lightSleep: number;
    deepSleep: number;
    remSleep: number;
    sleepEfficiency: number;
}

interface RecoveryDataPoint {
    date: string;
    recoveryScore: number;
    restingHR: number;
    hrv: number;
}

interface WorkoutDataPoint {
    date: string;
    activity: string;
    duration: number;
    strain: number;
    calories: number;
    avgHR: number;
    maxHR: number;
}

interface StrainDataPoint {
    date: string;
    strain: number;
}

interface HrvDataPoint {
    date: string;
    hrv: number;
}

interface ActivitySummary {
    name: string;
    count: number;
}

interface WhoopDashboardProps {
    sleepData: SleepDataPoint[];
    recoveryData: RecoveryDataPoint[];
    workoutData: WorkoutDataPoint[];
    strainData: StrainDataPoint[];
    hrvData: HrvDataPoint[];
    activitySummary: ActivitySummary[];
    isLoading: boolean;
    hasData: boolean;
}

const COLORS = ['#8884d8', '#82ca9d', '#ffc658', '#ff7300', '#00C49F', '#FFBB28', '#FF8042', '#0088FE'];

const getRecoveryColor = (score: number) => {
    if (score >= 67) return '#22c55e'; // Green
    if (score >= 34) return '#eab308'; // Yellow
    return '#ef4444'; // Red
};

function TabPanel({ children, value, index }: { children: React.ReactNode; value: number; index: number }) {
    return (
        <div hidden={value !== index} style={{ width: '100%' }}>
            {value === index && <Box sx={{ py: 2 }}>{children}</Box>}
        </div>
    );
}

function WhoopDashboard({
    sleepData = [],
    recoveryData = [],
    workoutData = [],
    strainData = [],
    hrvData = [],
    activitySummary = [],
    isLoading = true,
    hasData = false
}: WhoopDashboardProps) {
    const [tabValue, setTabValue] = useState(0);

    if (isLoading) {
        return (
            <Box sx={{ p: 3 }}>
                <Grid container spacing={3}>
                    {[1, 2, 3, 4].map((i) => (
                        <Grid xs={12} md={6} key={i}>
                            <Skeleton variant="rectangular" height={300} sx={{ borderRadius: 2 }} animation="wave" />
                        </Grid>
                    ))}
                </Grid>
            </Box>
        );
    }

    if (!hasData) {
        return (
            <Box sx={{ p: 3, textAlign: 'center' }}>
                <Typography variant="h5" color="text.secondary">
                    No data loaded. Please upload your Whoop data export.
                </Typography>
            </Box>
        );
    }

    // Calculate summary stats
    const avgRecovery = recoveryData.length > 0
        ? Math.round(recoveryData.reduce((sum, d) => sum + d.recoveryScore, 0) / recoveryData.length)
        : 0;
    const avgHrv = hrvData.length > 0
        ? Math.round(hrvData.reduce((sum, d) => sum + d.hrv, 0) / hrvData.length)
        : 0;
    const avgSleepDuration = sleepData.length > 0
        ? (sleepData.reduce((sum, d) => sum + d.asleepDuration, 0) / sleepData.length).toFixed(1)
        : '0';
    const totalWorkouts = workoutData.length;

    // Get last 30 days of data for charts
    const recentSleepData = sleepData.slice(-30);
    const recentRecoveryData = recoveryData.slice(-30);
    const recentStrainData = strainData.slice(-30);
    const recentHrvData = hrvData.slice(-30);
    const recentWorkoutData = workoutData.slice(-30);

    return (
        <Box sx={{ p: 2, maxWidth: 1400, margin: '0 auto' }}>
            {/* Summary Cards */}
            <Grid container spacing={2} sx={{ mb: 3 }}>
                <Grid xs={6} md={3}>
                    <Card sx={{ textAlign: 'center', height: '100%' }}>
                        <CardContent>
                            <FavoriteIcon sx={{ fontSize: 40, color: getRecoveryColor(avgRecovery), mb: 1 }} />
                            <Typography variant="h4" sx={{ fontWeight: 'bold' }}>{avgRecovery}%</Typography>
                            <Typography color="text.secondary">Avg Recovery</Typography>
                        </CardContent>
                    </Card>
                </Grid>
                <Grid xs={6} md={3}>
                    <Card sx={{ textAlign: 'center', height: '100%' }}>
                        <CardContent>
                            <TimelineIcon sx={{ fontSize: 40, color: '#8884d8', mb: 1 }} />
                            <Typography variant="h4" sx={{ fontWeight: 'bold' }}>{avgHrv} ms</Typography>
                            <Typography color="text.secondary">Avg HRV</Typography>
                        </CardContent>
                    </Card>
                </Grid>
                <Grid xs={6} md={3}>
                    <Card sx={{ textAlign: 'center', height: '100%' }}>
                        <CardContent>
                            <BedtimeIcon sx={{ fontSize: 40, color: '#6366f1', mb: 1 }} />
                            <Typography variant="h4" sx={{ fontWeight: 'bold' }}>{avgSleepDuration}h</Typography>
                            <Typography color="text.secondary">Avg Sleep</Typography>
                        </CardContent>
                    </Card>
                </Grid>
                <Grid xs={6} md={3}>
                    <Card sx={{ textAlign: 'center', height: '100%' }}>
                        <CardContent>
                            <FitnessCenterIcon sx={{ fontSize: 40, color: '#22c55e', mb: 1 }} />
                            <Typography variant="h4" sx={{ fontWeight: 'bold' }}>{totalWorkouts}</Typography>
                            <Typography color="text.secondary">Total Workouts</Typography>
                        </CardContent>
                    </Card>
                </Grid>
            </Grid>

            {/* Tabs */}
            <Paper sx={{ mb: 2 }}>
                <Tabs value={tabValue} onChange={(_, v) => setTabValue(v)} variant="scrollable" scrollButtons="auto">
                    <Tab icon={<FavoriteIcon />} label="Recovery" />
                    <Tab icon={<BedtimeIcon />} label="Sleep" />
                    <Tab icon={<FitnessCenterIcon />} label="Workouts" />
                    <Tab icon={<ShowChartIcon />} label="Strain" />
                    <Tab icon={<TimelineIcon />} label="HRV" />
                    <Tab icon={<CalendarMonthIcon />} label="Activity Calendar" />
                </Tabs>
            </Paper>

            {/* Recovery Tab */}
            <TabPanel value={tabValue} index={0}>
                <Grid container spacing={3}>
                    <Grid xs={12}>
                        <Card>
                            <CardHeader title="Recovery Score Over Time" />
                            <CardContent>
                                <ResponsiveContainer width="100%" height={350}>
                                    <ComposedChart data={recentRecoveryData}>
                                        <CartesianGrid strokeDasharray="3 3" />
                                        <XAxis dataKey="date" tick={{ fontSize: 12 }} />
                                        <YAxis yAxisId="left" domain={[0, 100]} />
                                        <YAxis yAxisId="right" orientation="right" />
                                        <Tooltip />
                                        <Legend />
                                        <Area
                                            yAxisId="left"
                                            type="monotone"
                                            dataKey="recoveryScore"
                                            name="Recovery %"
                                            fill="#22c55e"
                                            stroke="#22c55e"
                                            fillOpacity={0.3}
                                        />
                                        <Line
                                            yAxisId="right"
                                            type="monotone"
                                            dataKey="restingHR"
                                            name="Resting HR"
                                            stroke="#ef4444"
                                            strokeWidth={2}
                                            dot={false}
                                        />
                                    </ComposedChart>
                                </ResponsiveContainer>
                            </CardContent>
                        </Card>
                    </Grid>
                </Grid>
            </TabPanel>

            {/* Sleep Tab */}
            <TabPanel value={tabValue} index={1}>
                <Grid container spacing={3}>
                    <Grid xs={12} lg={8}>
                        <Card>
                            <CardHeader title="Sleep Duration & Performance" />
                            <CardContent>
                                <ResponsiveContainer width="100%" height={350}>
                                    <ComposedChart data={recentSleepData}>
                                        <CartesianGrid strokeDasharray="3 3" />
                                        <XAxis dataKey="date" tick={{ fontSize: 12 }} />
                                        <YAxis yAxisId="left" domain={[0, 12]} label={{ value: 'Hours', angle: -90, position: 'insideLeft' }} />
                                        <YAxis yAxisId="right" orientation="right" domain={[0, 100]} label={{ value: '%', angle: 90, position: 'insideRight' }} />
                                        <Tooltip />
                                        <Legend />
                                        <Bar yAxisId="left" dataKey="asleepDuration" name="Sleep (hours)" fill="#6366f1" />
                                        <Line yAxisId="right" type="monotone" dataKey="sleepPerformance" name="Performance %" stroke="#22c55e" strokeWidth={2} />
                                    </ComposedChart>
                                </ResponsiveContainer>
                            </CardContent>
                        </Card>
                    </Grid>
                    <Grid xs={12} lg={4}>
                        <Card>
                            <CardHeader title="Sleep Stage Distribution (Avg)" />
                            <CardContent>
                                <ResponsiveContainer width="100%" height={300}>
                                    <PieChart>
                                        <Pie
                                            data={[
                                                { name: 'Light', value: sleepData.reduce((s, d) => s + d.lightSleep, 0) / sleepData.length },
                                                { name: 'Deep', value: sleepData.reduce((s, d) => s + d.deepSleep, 0) / sleepData.length },
                                                { name: 'REM', value: sleepData.reduce((s, d) => s + d.remSleep, 0) / sleepData.length },
                                            ]}
                                            cx="50%"
                                            cy="50%"
                                            outerRadius={100}
                                            fill="#8884d8"
                                            dataKey="value"
                                            label={({ name, percent }) => `${name}: ${(percent * 100).toFixed(0)}%`}
                                        >
                                            <Cell fill="#93c5fd" />
                                            <Cell fill="#3b82f6" />
                                            <Cell fill="#1d4ed8" />
                                        </Pie>
                                        <Tooltip />
                                    </PieChart>
                                </ResponsiveContainer>
                            </CardContent>
                        </Card>
                    </Grid>
                </Grid>
            </TabPanel>

            {/* Workouts Tab */}
            <TabPanel value={tabValue} index={2}>
                <Grid container spacing={3}>
                    <Grid xs={12} md={8}>
                        <Card>
                            <CardHeader title="Workout Strain & Calories" />
                            <CardContent>
                                <ResponsiveContainer width="100%" height={350}>
                                    <ComposedChart data={recentWorkoutData}>
                                        <CartesianGrid strokeDasharray="3 3" />
                                        <XAxis dataKey="date" tick={{ fontSize: 12 }} />
                                        <YAxis yAxisId="left" domain={[0, 21]} label={{ value: 'Strain', angle: -90, position: 'insideLeft' }} />
                                        <YAxis yAxisId="right" orientation="right" label={{ value: 'Calories', angle: 90, position: 'insideRight' }} />
                                        <Tooltip content={({ active, payload }) => {
                                            if (active && payload && payload.length) {
                                                const data = payload[0].payload as WorkoutDataPoint;
                                                return (
                                                    <Paper sx={{ p: 1.5 }}>
                                                        <Typography variant="body2"><strong>{data.activity}</strong></Typography>
                                                        <Typography variant="body2">Date: {data.date}</Typography>
                                                        <Typography variant="body2">Strain: {data.strain.toFixed(1)}</Typography>
                                                        <Typography variant="body2">Calories: {Math.round(data.calories)}</Typography>
                                                        <Typography variant="body2">Duration: {data.duration} min</Typography>
                                                    </Paper>
                                                );
                                            }
                                            return null;
                                        }} />
                                        <Legend />
                                        <Bar yAxisId="right" dataKey="calories" name="Calories" fill="#f97316" />
                                        <Line yAxisId="left" type="monotone" dataKey="strain" name="Strain" stroke="#22c55e" strokeWidth={2} />
                                    </ComposedChart>
                                </ResponsiveContainer>
                            </CardContent>
                        </Card>
                    </Grid>
                    <Grid xs={12} md={4}>
                        <Card>
                            <CardHeader title="Activity Types" />
                            <CardContent>
                                <ResponsiveContainer width="100%" height={300}>
                                    <PieChart>
                                        <Pie
                                            data={activitySummary}
                                            cx="50%"
                                            cy="50%"
                                            outerRadius={80}
                                            fill="#8884d8"
                                            dataKey="count"
                                            nameKey="name"
                                            label={({ name, count }) => `${name}: ${count}`}
                                        >
                                            {activitySummary.map((_, index) => (
                                                <Cell key={`cell-${index}`} fill={COLORS[index % COLORS.length]} />
                                            ))}
                                        </Pie>
                                        <Tooltip />
                                    </PieChart>
                                </ResponsiveContainer>
                            </CardContent>
                        </Card>
                    </Grid>
                </Grid>
            </TabPanel>

            {/* Strain Tab */}
            <TabPanel value={tabValue} index={3}>
                <Card>
                    <CardHeader title="Daily Strain Over Time" />
                    <CardContent>
                        <ResponsiveContainer width="100%" height={400}>
                            <AreaChart data={recentStrainData}>
                                <CartesianGrid strokeDasharray="3 3" />
                                <XAxis dataKey="date" tick={{ fontSize: 12 }} />
                                <YAxis domain={[0, 21]} />
                                <Tooltip />
                                <Legend />
                                <Area
                                    type="monotone"
                                    dataKey="strain"
                                    name="Daily Strain"
                                    stroke="#f97316"
                                    fill="#fed7aa"
                                    strokeWidth={2}
                                />
                            </AreaChart>
                        </ResponsiveContainer>
                    </CardContent>
                </Card>
            </TabPanel>

            {/* HRV Tab */}
            <TabPanel value={tabValue} index={4}>
                <Card>
                    <CardHeader title="Heart Rate Variability Trend" />
                    <CardContent>
                        <ResponsiveContainer width="100%" height={400}>
                            <LineChart data={recentHrvData}>
                                <CartesianGrid strokeDasharray="3 3" />
                                <XAxis dataKey="date" tick={{ fontSize: 12 }} />
                                <YAxis />
                                <Tooltip />
                                <Legend />
                                <Line
                                    type="monotone"
                                    dataKey="hrv"
                                    name="HRV (ms)"
                                    stroke="#8884d8"
                                    strokeWidth={2}
                                    dot={{ fill: '#8884d8', r: 3 }}
                                />
                            </LineChart>
                        </ResponsiveContainer>
                    </CardContent>
                </Card>
            </TabPanel>

            {/* Activity Calendar Tab */}
            <TabPanel value={tabValue} index={5}>
                <ActivityCalendarView workoutData={workoutData} />
            </TabPanel>
        </Box>
    );
}

class WhoopDashboardElement extends ReactAdapterElement {
    protected override render(hooks: RenderHooks): React.ReactElement | null {
        const [sleepData] = hooks.useState<SleepDataPoint[]>('sleepData');
        const [recoveryData] = hooks.useState<RecoveryDataPoint[]>('recoveryData');
        const [workoutData] = hooks.useState<WorkoutDataPoint[]>('workoutData');
        const [strainData] = hooks.useState<StrainDataPoint[]>('strainData');
        const [hrvData] = hooks.useState<HrvDataPoint[]>('hrvData');
        const [activitySummary] = hooks.useState<ActivitySummary[]>('activitySummary');
        const [isLoading] = hooks.useState<boolean>('isLoading');
        const [hasData] = hooks.useState<boolean>('hasData');

        return (
            <WhoopDashboard
                sleepData={sleepData || []}
                recoveryData={recoveryData || []}
                workoutData={workoutData || []}
                strainData={strainData || []}
                hrvData={hrvData || []}
                activitySummary={activitySummary || []}
                isLoading={isLoading ?? true}
                hasData={hasData ?? false}
            />
        );
    }
}

customElements.define('whoop-dashboard-component', WhoopDashboardElement);
export default WhoopDashboard;

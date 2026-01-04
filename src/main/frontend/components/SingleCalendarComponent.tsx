import React, { type ReactElement } from 'react';
import { ReactAdapterElement, type RenderHooks } from 'Frontend/generated/flow/ReactAdapter';

interface ActivityValue {
    date: string;
    count: number;
}

class SingleCalendarComponentElement extends ReactAdapterElement {
    protected override render(hooks: RenderHooks): ReactElement | null {
        const [year] = hooks.useState<number>('year');
        const [month] = hooks.useState<number>('month'); // 0-11 (January-December)
        const [valuesString] = hooks.useState<string>('values');
        const [title] = hooks.useState<string>('title');
        const [maxCount] = hooks.useState<number>('maxCount');

        // Debug logging
        console.log('=== SingleCalendarComponent Render ===');
        console.log('Year:', year);
        console.log('Month:', month);
        console.log('Title:', title);
        console.log('Values String:', valuesString);
        console.log('Max Count:', maxCount);

        // Parse values from JSON string
        let values: ActivityValue[] = [];
        const valuesByDate = new Map<string, number>();
        
        try {
            if (valuesString && valuesString !== '[]') {
                values = JSON.parse(valuesString);
                values.forEach(v => valuesByDate.set(v.date, v.count));
            }
        } catch (e) {
            console.error('Error parsing activity values:', e);
        }

        console.log('Parsed values count:', values.length);
        console.log('ValuesByDate size:', valuesByDate.size);

        // If no data, show a message
        if (!year || year === 0 || month === undefined || month < 0 || month > 11) {
            return (
                <div style={{
                    width: '100%',
                    padding: '16px',
                    borderRadius: '8px',
                    color: '#333333',
                    textAlign: 'center',
                    minHeight: '150px',
                    display: 'flex',
                    alignItems: 'center',
                    justifyContent: 'center',
                    border: '1px solid #e0e0e0'
                }}>
                    <div>
                        <h3>Invalid calendar data</h3>
                        <p>Year: {year}, Month: {month}</p>
                    </div>
                </div>
            );
        }

        // Helper to get color intensity based on count
        const getColorForCount = (count: number): string => {
            if (count === 0) return '#e8e8e8'; // Light gray for no activity
            
            // Use blue scale
            const baseColor = { r: 0, g: 120, b: 255 }; // Bright blue
            const intensity = Math.min(count / (maxCount || 5), 1); // Normalize to max
            
            // Interpolate between light and bright blue
            const r = Math.round(200 + (baseColor.r - 200) * intensity);
            const g = Math.round(220 + (baseColor.g - 220) * intensity);
            const b = 255;
            
            return `rgb(${r}, ${g}, ${b})`;
        };

        // Get month name
        const monthNames = ['January', 'February', 'March', 'April', 'May', 'June', 
                           'July', 'August', 'September', 'October', 'November', 'December'];
        const monthName = monthNames[month];
        
        // Get days in month
        const daysInMonth = new Date(year, month + 1, 0).getDate();
        const firstDay = new Date(year, month, 1).getDay(); // 0 = Sunday
        
        // Create grid of dots (7 columns for days of week, up to 6 rows)
        const weeks = [];
        let currentWeek = [];
        
        // Fill initial empty days
        for (let i = 0; i < firstDay; i++) {
            currentWeek.push(null);
        }
        
        // Fill actual days
        for (let day = 1; day <= daysInMonth; day++) {
            const dateStr = `${year}-${String(month + 1).padStart(2, '0')}-${String(day).padStart(2, '0')}`;
            const count = valuesByDate.get(dateStr) || 0;
            
            currentWeek.push({ day, count, dateStr });
            
            if (currentWeek.length === 7) {
                weeks.push(currentWeek);
                currentWeek = [];
            }
        }
        
        // Fill remaining empty days in last week
        if (currentWeek.length > 0) {
            while (currentWeek.length < 7) {
                currentWeek.push(null);
            }
            weeks.push(currentWeek);
        }

        // Calculate total workouts for this month
        const monthTotal = values
            .filter(v => {
                const vDate = new Date(v.date);
                return vDate.getFullYear() === year && vDate.getMonth() === month;
            })
            .reduce((sum, v) => sum + v.count, 0);

        return (
            <div style={{
                width: '100%',
                padding: '20px',
                borderRadius: '8px',
                marginBottom: '16px',
                color: '#333333',
                minHeight: '200px',
                border: '1px solid #e0e0e0',
                backgroundColor: '#ffffff'
            }}>
                {title && (
                    <h3 style={{
                        margin: '0 0 8px 0',
                        color: '#333333',
                        fontSize: '16px',
                        fontWeight: '600',
                        textAlign: 'center'
                    }}>
                        {title}
                    </h3>
                )}
                <div style={{
                    fontSize: '14px',
                    fontWeight: '500',
                    marginBottom: '8px',
                    textAlign: 'center',
                    color: '#666666'
                }}>
                    {monthName} {year}
                </div>
                <div style={{
                    fontSize: '24px',
                    fontWeight: '700',
                    textAlign: 'center',
                    marginBottom: '12px',
                    color: '#0078ff'
                }}>
                    {monthTotal}
                </div>
                <div style={{
                    fontSize: '12px',
                    textAlign: 'center',
                    marginBottom: '16px',
                    color: '#666666'
                }}>
                    Workouts this month
                </div>
                
                {/* Day labels */}
                <div style={{
                    display: 'grid',
                    gridTemplateColumns: 'repeat(7, 1fr)',
                    gap: '4px',
                    marginBottom: '8px',
                    fontSize: '11px',
                    fontWeight: '600',
                    color: '#999',
                    textAlign: 'center'
                }}>
                    {['Sun', 'Mon', 'Tue', 'Wed', 'Thu', 'Fri', 'Sat'].map(day => (
                        <div key={day}>{day}</div>
                    ))}
                </div>

                {/* Calendar grid */}
                <div style={{
                    display: 'grid',
                    gridTemplateColumns: 'repeat(7, 1fr)',
                    gap: '4px',
                    width: '100%'
                }}>
                    {weeks.map((week, weekIdx) => 
                        week.map((dayData, dayIdx) => {
                            if (!dayData) {
                                return (
                                    <div 
                                        key={`${weekIdx}-${dayIdx}`}
                                        style={{ 
                                            width: '100%',
                                            paddingBottom: '100%',
                                            position: 'relative'
                                        }}
                                    />
                                );
                            }
                            
                            return (
                                <div
                                    key={`${weekIdx}-${dayIdx}`}
                                    style={{
                                        width: '100%',
                                        paddingBottom: '100%',
                                        position: 'relative'
                                    }}
                                >
                                    <div
                                        title={`${dayData.dateStr}: ${dayData.count} workout${dayData.count !== 1 ? 's' : ''}`}
                                        style={{
                                            position: 'absolute',
                                            top: 0,
                                            left: 0,
                                            width: '100%',
                                            height: '100%',
                                            borderRadius: '50%',
                                            backgroundColor: getColorForCount(dayData.count),
                                            cursor: dayData.count > 0 ? 'pointer' : 'default',
                                            transition: 'transform 0.2s',
                                            border: dayData.count > 0 ? '1px solid rgba(0, 120, 255, 0.3)' : '1px solid #e0e0e0',
                                            display: 'flex',
                                            alignItems: 'center',
                                            justifyContent: 'center'
                                        }}
                                        onMouseEnter={(e) => {
                                            if (dayData.count > 0) {
                                                e.currentTarget.style.transform = 'scale(1.3)';
                                            }
                                        }}
                                        onMouseLeave={(e) => {
                                            e.currentTarget.style.transform = 'scale(1)';
                                        }}
                                    />
                                </div>
                            );
                        })
                    )}
                </div>
            </div>
        );
    }
}

customElements.define('single-calendar-component', SingleCalendarComponentElement);

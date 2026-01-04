import React, { type ReactElement } from 'react';
import { ReactAdapterElement, type RenderHooks } from 'Frontend/generated/flow/ReactAdapter';

interface ActivityValue {
    date: string;
    count: number;
}

class MonthlyActivityGridComponentElement extends ReactAdapterElement {
    protected override render(hooks: RenderHooks): ReactElement | null {
        const [year] = hooks.useState<number>('year');
        const [valuesString] = hooks.useState<string>('values');
        const [title] = hooks.useState<string>('title');
        const [maxCount] = hooks.useState<number>('maxCount');

        // Debug logging
        console.log('=== MonthlyActivityGridComponent Render ===');
        console.log('Year:', year);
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
        if (!year || year === 0) {
            return (
                <div style={{
                    width: '100%',
                    padding: '24px',
                    borderRadius: '8px',
                    marginBottom: '16px',
                    color: '#333333',
                    textAlign: 'center',
                    minHeight: '200px',
                    display: 'flex',
                    alignItems: 'center',
                    justifyContent: 'center',
                    border: '1px solid #e0e0e0'
                }}>
                    <div>
                        <h3>No year specified</h3>
                        <p>Year: {year}</p>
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

        // Generate calendar for each month
        const renderMonth = (monthIndex: number) => {
            const monthNames = ['Jan', 'Feb', 'Mar', 'Apr', 'May', 'Jun', 
                               'Jul', 'Aug', 'Sep', 'Oct', 'Nov', 'Dec'];
            const monthName = monthNames[monthIndex];
            
            // Get days in month
            const daysInMonth = new Date(year, monthIndex + 1, 0).getDate();
            const firstDay = new Date(year, monthIndex, 1).getDay(); // 0 = Sunday
            
            // Create grid of dots (7 columns for days of week, up to 6 rows)
            const weeks = [];
            let currentWeek = [];
            
            // Fill initial empty days
            for (let i = 0; i < firstDay; i++) {
                currentWeek.push(null);
            }
            
            // Fill actual days
            for (let day = 1; day <= daysInMonth; day++) {
                const dateStr = `${year}-${String(monthIndex + 1).padStart(2, '0')}-${String(day).padStart(2, '0')}`;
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
            
            return (
                <div key={monthIndex} style={{
                    display: 'inline-block',
                    margin: 'clamp(8px, 1.5vw, 16px)',
                    textAlign: 'center'
                }}>
                    <div style={{
                        fontSize: 'clamp(11px, 1.2vw, 14px)',
                        fontWeight: '500',
                        marginBottom: 'clamp(4px, 0.8vw, 8px)',
                        color: '#666666'
                    }}>
                        {monthName}
                    </div>
                    <div style={{
                        display: 'grid',
                        gridTemplateRows: `repeat(${weeks.length}, clamp(8px, 1vw, 12px))`,
                        gridTemplateColumns: 'repeat(7, clamp(8px, 1vw, 12px))',
                        gap: 'clamp(2px, 0.4vw, 4px)'
                    }}>
                        {weeks.map((week, weekIdx) => 
                            week.map((dayData, dayIdx) => {
                                if (!dayData) {
                                    return (
                                        <div 
                                            key={`${weekIdx}-${dayIdx}`}
                                            style={{ 
                                                width: 'clamp(8px, 1vw, 12px)', 
                                                height: 'clamp(8px, 1vw, 12px)' 
                                            }}
                                        />
                                    );
                                }
                                
                                return (
                                    <div
                                        key={`${weekIdx}-${dayIdx}`}
                                        title={`${dayData.dateStr}: ${dayData.count} workout${dayData.count !== 1 ? 's' : ''}`}
                                        style={{
                                            width: 'clamp(8px, 1vw, 12px)',
                                            height: 'clamp(8px, 1vw, 12px)',
                                            borderRadius: '50%',
                                            backgroundColor: getColorForCount(dayData.count),
                                            cursor: dayData.count > 0 ? 'pointer' : 'default',
                                            transition: 'transform 0.2s',
                                            border: dayData.count > 0 ? '1px solid rgba(0, 120, 255, 0.3)' : '1px solid #e0e0e0'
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
                                );
                            })
                        )}
                    </div>
                </div>
            );
        };

        return (
            <div style={{
                width: '100%',
                padding: 'clamp(16px, 3vw, 24px)',
                borderRadius: '8px',
                marginBottom: '16px',
                color: '#333333',
                minHeight: '300px',
                border: '1px solid #e0e0e0',
                backgroundColor: '#ffffff'
            }}>
                {title && (
                    <h3 style={{
                        margin: '0 0 8px 0',
                        color: '#333333',
                        fontSize: 'clamp(14px, 1.5vw, 18px)',
                        fontWeight: '600',
                        textAlign: 'center'
                    }}>
                        {title}
                    </h3>
                )}
                <div style={{
                    fontSize: 'clamp(32px, 5vw, 48px)',
                    fontWeight: '700',
                    textAlign: 'center',
                    marginBottom: '4px',
                    color: '#0078ff'
                }}>
                    {values.reduce((sum, v) => sum + v.count, 0)}
                </div>
                <div style={{
                    fontSize: 'clamp(12px, 1.5vw, 16px)',
                    textAlign: 'center',
                    marginBottom: 'clamp(16px, 2.5vw, 24px)',
                    color: '#666666'
                }}>
                    Workouts this year
                </div>
                
                <div style={{
                    display: 'flex',
                    flexWrap: 'wrap',
                    justifyContent: 'center',
                    maxWidth: '100%',
                    margin: '0 auto'
                }}>
                    {[0, 1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11].map(monthIndex => 
                        renderMonth(monthIndex)
                    )}
                </div>
            </div>
        );
    }
}

customElements.define('monthly-activity-grid-component', MonthlyActivityGridComponentElement);

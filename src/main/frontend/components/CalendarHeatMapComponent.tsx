import React, { type ReactElement } from 'react';
import { ReactAdapterElement, type RenderHooks } from 'Frontend/generated/flow/ReactAdapter';
import CalendarHeatmap from 'react-calendar-heatmap';
import 'react-calendar-heatmap/dist/styles.css';

interface HeatMapValue {
    date: string;
    count: number;
}

class CalendarHeatMapComponentElement extends ReactAdapterElement {
    protected override render(hooks: RenderHooks): ReactElement | null {
        const [startDate] = hooks.useState<string>('startDate');
        const [endDate] = hooks.useState<string>('endDate');
        const [valuesString] = hooks.useState<string>('values');
        const [title] = hooks.useState<string>('title');

        // Parse values from JSON string
        let values: HeatMapValue[] = [];
        let convertedValues: any[] = [];
        try {
            if (valuesString && valuesString !== '[]') {
                values = JSON.parse(valuesString);
                // Convert date strings to Date objects as required by react-calendar-heatmap
                convertedValues = values.map(v => ({
                    date: new Date(v.date),
                    count: v.count
                }));
            }
        } catch (e) {
            console.error('Error parsing heat map values:', e);
        }

        // Debug logging
        console.log('=== CalendarHeatMapComponent Render ===');
        console.log('Title:', title);
        console.log('Start Date:', startDate);
        console.log('End Date:', endDate);
        console.log('Values String Length:', valuesString?.length || 0);
        console.log('Parsed Values Count:', values.length);
        console.log('Converted Values Count:', convertedValues.length);
        console.log('First 5 values:', values.slice(0, 5));
        console.log('First 5 converted:', convertedValues.slice(0, 5));

        return (
            <div style={{ 
                width: '100%', 
                padding: '20px', 
                backgroundColor: 'white', 
                borderRadius: 'var(--lumo-border-radius-m)',
                boxShadow: '0 2px 4px rgba(0,0,0,0.1)',
                marginBottom: '16px',
                position: 'relative',
                minWidth: '300px',
                overflow: 'auto'
            }}>
                {title && (
                    <h4 style={{ 
                        margin: '0 0 16px 0', 
                        color: 'var(--lumo-primary-text-color)', 
                        fontSize: 'var(--lumo-font-size-l)',
                        fontWeight: '600'
                    }}>
                        {title}
                    </h4>
                )}
                <div style={{ minWidth: '700px', width: '100%' }}>
                <CalendarHeatmap
                    startDate={new Date(startDate || '2026-01-01')}
                    endDate={new Date(endDate || '2026-12-31')}
                    values={convertedValues}
                    gutterSize={2}
                    classForValue={(value) => {
                        if (!value || value.count === 0) {
                            return 'color-empty';
                        }
                        // Even 1 activity gets 100% color intensity
                        return 'color-scale-full';
                    }}
                    showWeekdayLabels={true}
                    onMouseOver={(event: any, value: any) => {
                        if (value && value.date) {
                            const date = value.date instanceof Date ? value.date.toISOString().split('T')[0] : value.date;
                            console.log('Hover - Date:', date, 'Count:', value.count);
                        }
                    }}
                    titleForValue={(value) => {
                        if (value && value.date) {
                            const date = value.date instanceof Date ? value.date.toISOString().split('T')[0] : value.date;
                            const tooltip = `${date}: ${value.count || 0} workout${value.count !== 1 ? 's' : ''}`;
                            console.log('Title for value:', tooltip);
                            return tooltip;
                        }
                        return '';
                    }}
                />
                </div>
            </div>
        );
    }
}

customElements.define('calendar-heatmap-component', CalendarHeatMapComponentElement);

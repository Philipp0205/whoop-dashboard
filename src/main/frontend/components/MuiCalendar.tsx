import React, { useState } from 'react';
import { createRoot } from 'react-dom/client';
import { DateCalendar, DayCalendarSkeleton } from '@mui/x-date-pickers';
import { LocalizationProvider } from '@mui/x-date-pickers/LocalizationProvider';
import { AdapterDayjs } from '@mui/x-date-pickers/AdapterDayjs';
import { PickersDay, PickersDayProps } from '@mui/x-date-pickers/PickersDay';
import dayjs, { Dayjs } from 'dayjs';
import { styled } from '@mui/material/styles';

interface ServerDayProps extends PickersDayProps {
    highlightedDays?: number[];
}

const CustomPickersDay = styled(PickersDay, {
    shouldForwardProp: (prop) => prop !== 'isHighlighted',
})<{ isHighlighted?: boolean }>(({ theme, isHighlighted }) => ({
    border: 'none !important',
    outline: 'none !important',
    '&.MuiPickersDay-today': {
        border: 'none !important',
        backgroundColor: 'transparent !important',
        outline: 'none !important',
        color: 'inherit !important',
        fontWeight: 'normal !important',
    },
    ...(isHighlighted && {
        backgroundColor: '#5b7ff5 !important',
        color: '#fff !important',
        borderRadius: '8px',
        border: 'none !important',
        fontWeight: 'normal !important',
        '&:hover': {
            backgroundColor: '#4c6fd9 !important',
        },
        '&:focus': {
            backgroundColor: '#5b7ff5 !important',
        },
        '&.MuiPickersDay-today': {
            backgroundColor: '#5b7ff5 !important',
            border: 'none !important',
            color: '#fff !important',
            fontWeight: 'normal !important',
        },
    }),
}));

function ServerDay(props: ServerDayProps) {
    const { highlightedDays = [], ...pickersDayProps } = props;
    const { day, outsideCurrentMonth } = pickersDayProps;
    const isHighlighted = !outsideCurrentMonth && day && highlightedDays.includes(day.date());

    return (
        <CustomPickersDay 
            {...pickersDayProps}
            today={false}
            selected={false}
            isHighlighted={isHighlighted || false}
        />
    );
}

interface MuiCalendarProps {
    month?: number; // 1-12
    year?: number;
    highlightedDays?: number[]; // Array of day numbers (1-31)
}

// Empty component to hide navigation arrows
const EmptyComponent = () => null;

function MuiCalendar({ month = 1, year = new Date().getFullYear(), highlightedDays = [] }: MuiCalendarProps) {
    const fixedDate = dayjs(`${year}-${String(month).padStart(2, '0')}-01`);
    const [isLoading] = useState(false);

    // Get month name for the header
    const monthName = fixedDate.format('MMMM YYYY');

    return (
        <div style={{ width: '100%', height: '100%', display: 'flex', flexDirection: 'column', alignItems: 'center' }}>
            <LocalizationProvider dateAdapter={AdapterDayjs}>
                <DateCalendar
                    referenceDate={fixedDate}
                    value={null}
                    views={['day']}
                    loading={isLoading}
                    renderLoading={() => <DayCalendarSkeleton />}
                    readOnly
                    showDaysOutsideCurrentMonth
                    disableHighlightToday
                    // Lock to the specific month - prevent any navigation
                    minDate={fixedDate.startOf('month')}
                    maxDate={fixedDate.endOf('month')}
                    slots={{
                        day: ServerDay as any,
                        // Hide navigation arrows by using empty components
                        leftArrowIcon: EmptyComponent,
                        rightArrowIcon: EmptyComponent,
                    }}
                    slotProps={{
                        day: {
                            highlightedDays,
                        } as any,
                    }}
                    sx={{
                        width: '100%',
                        maxWidth: '320px',
                        // Hide the navigation buttons completely
                        '& .MuiPickersArrowSwitcher-button': {
                            display: 'none',
                        },
                        '& .MuiPickersCalendarHeader-switchViewButton': {
                            display: 'none',
                        },
                        '& .MuiPickersCalendarHeader-root': {
                            paddingLeft: '16px',
                            paddingRight: '16px',
                        },
                        '& .MuiDayCalendar-header': {
                            justifyContent: 'space-around',
                            paddingLeft: 0,
                            paddingRight: 0,
                        },
                        '& .MuiDayCalendar-weekContainer': {
                            justifyContent: 'space-around',
                            margin: 0,
                        },
                        '& .MuiPickersDay-root': {
                            width: '36px',
                            height: '36px',
                            fontSize: '0.875rem',
                            border: 'none',
                            '&.Mui-selected': {
                                backgroundColor: 'transparent !important',
                                color: 'inherit !important',
                                fontWeight: 'normal !important',
                            },
                            '&:first-child': {
                                backgroundColor: 'transparent !important',
                                color: 'inherit !important',
                                border: 'none !important',
                            },
                        },
                        '& .MuiPickersDay-root.MuiPickersDay-today': {
                            border: 'none !important',
                            backgroundColor: 'transparent !important',
                            color: 'inherit !important',
                            fontWeight: 'normal !important',
                        },
                        '& .MuiDayCalendar-slideTransition': {
                            minHeight: '220px',
                        },
                    }}
                />
            </LocalizationProvider>
        </div>
    );
}

class MuiCalendarElement extends HTMLElement {
    private root: any;
    private _month: number = 1;
    private _year: number = new Date().getFullYear();
    private _highlightedDays: number[] = [];

    static get observedAttributes() {
        return ['month', 'year', 'highlighted-days'];
    }

    connectedCallback() {
        this.root = createRoot(this);
        this.render();
    }

    disconnectedCallback() {
        if (this.root) {
            this.root.unmount();
        }
    }

    attributeChangedCallback(name: string, oldValue: string, newValue: string) {
        if (oldValue === newValue) return;

        switch (name) {
            case 'month':
                this._month = parseInt(newValue) || 1;
                break;
            case 'year':
                this._year = parseInt(newValue) || new Date().getFullYear();
                break;
            case 'highlighted-days':
                try {
                    this._highlightedDays = newValue ? JSON.parse(newValue) : [];
                } catch (e) {
                    this._highlightedDays = [];
                }
                break;
        }

        this.render();
    }

    private render() {
        if (this.root) {
            this.root.render(
                <MuiCalendar 
                    month={this._month} 
                    year={this._year} 
                    highlightedDays={this._highlightedDays}
                />
            );
        }
    }
}

customElements.define('mui-calendar', MuiCalendarElement);
export default MuiCalendar;
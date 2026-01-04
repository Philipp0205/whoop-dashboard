import React from 'react';
import { ReactAdapterElement, type RenderHooks } from 'Frontend/generated/flow/ReactAdapter';
import BottomNavigation from '@mui/material/BottomNavigation';
import BottomNavigationAction from '@mui/material/BottomNavigationAction';
import HomeIcon from '@mui/icons-material/Home';
import FavoriteIcon from '@mui/icons-material/Favorite';
import CalendarMonthIcon from '@mui/icons-material/CalendarMonth';

class BottomNavigationElement extends ReactAdapterElement {
  protected override render(hooks: RenderHooks): React.ReactElement | null {
    const [currentPath, setCurrentPath] = hooks.useState<string>('currentPath');

    const handleChange = (_event: React.SyntheticEvent, newValue: string) => {
      setCurrentPath(newValue);
      // Dispatch custom event to notify Java side
      this.dispatchEvent(new CustomEvent('navigate', { 
        detail: { path: newValue } 
      }));
    };

    return (
      <div style={{
        position: 'fixed',
        bottom: 0,
        left: 0,
        right: 0,
        zIndex: 1000,
        boxShadow: '0 -2px 8px rgba(0, 0, 0, 0.1)',
        backgroundColor: '#fff'
      }}>
        <BottomNavigation value={currentPath || ''} onChange={handleChange} showLabels>
          <BottomNavigationAction
            label="Home"
            value=""
            icon={<HomeIcon />}
          />
          <BottomNavigationAction
            label="Calendar"
            value="calendar"
            icon={<CalendarMonthIcon />}
          />
          <BottomNavigationAction
            label="Heatmap"
            value="heatmap"
            icon={<FavoriteIcon />}
          />
        </BottomNavigation>
      </div>
    );
  }
}

customElements.define('bottom-navigation-element', BottomNavigationElement);

import { createTheme } from '@mui/material/styles'

// DigiCart brand palette. Keep component colours in one place so the light
// storefront and admin workspace can stay visually consistent.
export const digiCartColors = {
  midnightNavy: '#17243A',
  deepNavy: '#26364D',
  copper: '#C08A57',
  copperDark: '#94683F',
  champagne: '#F5F1E9',
  white: '#FFFFFF',
  charcoal: '#252525',
  success: '#16A34A',
  error: '#DC2626',
  warning: '#F59E0B',
  info: '#2563EB',
  border: '#E5E7EB',
  secondaryText: '#6B7280',
}

export const theme = createTheme({
  palette: {
    mode: 'light',
    primary: { main: digiCartColors.midnightNavy, dark: '#111B2D', light: digiCartColors.deepNavy, contrastText: digiCartColors.white },
    secondary: { main: digiCartColors.copper, dark: digiCartColors.copperDark, contrastText: digiCartColors.white },
    success: { main: digiCartColors.success },
    error: { main: digiCartColors.error },
    warning: { main: digiCartColors.warning },
    info: { main: digiCartColors.info },
    background: { default: digiCartColors.white, paper: digiCartColors.white },
    text: { primary: digiCartColors.charcoal, secondary: digiCartColors.secondaryText },
    divider: digiCartColors.border,
  },
  shape: { borderRadius: 12 },
  typography: {
    fontFamily: 'Inter, ui-sans-serif, system-ui, -apple-system, BlinkMacSystemFont, "Segoe UI", sans-serif',
    h1: { fontWeight: 700, letterSpacing: '-0.045em' },
    h2: { fontWeight: 700, letterSpacing: '-0.035em' },
    h3: { fontWeight: 680, letterSpacing: '-0.03em' },
    button: { textTransform: 'none', fontWeight: 650 },
  },
  components: {
    MuiButton: { styleOverrides: { root: { borderRadius: 10, paddingInline: 18, minHeight: 42 } } },
    MuiPaper: { styleOverrides: { rounded: { borderRadius: 14 } } },
    MuiCard: { styleOverrides: { root: { borderRadius: 14 } } },
  },
})

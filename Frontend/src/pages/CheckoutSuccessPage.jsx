import { Box, Button, Container, Paper, Stack, Typography } from '@mui/material'
import CheckCircleOutlineRounded from '@mui/icons-material/CheckCircleOutlineRounded'
import { Link as RouterLink, useLocation, Navigate } from 'react-router-dom'
import StoreHeader from '../components/layout/StoreHeader.jsx'
import StoreFooter from '../components/layout/StoreFooter.jsx'
import { storePaths } from '../app/storePaths.js'
import { formatCurrency } from '../utils/currency.js'

export default function CheckoutSuccessPage() {
  const result = useLocation().state
  if (!result?.orderId) return <Navigate to={storePaths.home} replace />
  return <Box className="page-shell"><StoreHeader /><Container maxWidth="sm" sx={{ py: 8 }}>
    <Paper elevation={0} sx={{ p: { xs: 3, sm: 5 }, textAlign: 'center', border: '1px solid', borderColor: 'divider' }}>
      <CheckCircleOutlineRounded color="success" sx={{ fontSize: 64 }} />
      <Typography component="h1" variant="h4" sx={{ mt: 2 }}>Payment confirmed</Typography>
      <Typography color="text.secondary" sx={{ mt: 1 }}>Your order #{result.orderId} has been placed.</Typography>
      <Typography variant="h5" fontWeight={700} sx={{ mt: 2 }}>{formatCurrency(Number(result.totalAmount))}</Typography>
      <Stack direction={{ xs: 'column', sm: 'row' }} spacing={1.5} sx={{ mt: 3 }}>
        <Button component={RouterLink} to={storePaths.order(result.orderId)} variant="contained">View order</Button>
        <Button component={RouterLink} to={storePaths.home} variant="outlined">Continue shopping</Button>
      </Stack>
    </Paper>
  </Container><StoreFooter /></Box>
}

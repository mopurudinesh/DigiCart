import { Navigate, Outlet, useLocation } from 'react-router-dom'
import { Alert, Box, Button, CircularProgress, Container, Paper } from '@mui/material'
import { useAuth } from './useAuth.js'

export function AdminRoute() {
  const { user, loading } = useAuth()
  const location = useLocation()
  if (loading) return <Box className="auth-loading"><CircularProgress aria-label="Checking administrator access" /></Box>
  if (!user) return <Navigate to="/admin/login" replace state={{ from: location.pathname }} />
  if (user.role !== 'ADMIN') return <Container maxWidth="sm" sx={{ py: 10 }}><Paper sx={{ p: 4 }}><Alert severity="error">Access denied. This account is not authorized for administrator access.</Alert><Button href="/" sx={{ mt: 2 }}>Return to storefront</Button></Paper></Container>
  return <Outlet />
}

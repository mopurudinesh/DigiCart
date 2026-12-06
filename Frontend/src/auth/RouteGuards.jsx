import { Navigate, Outlet, useLocation } from 'react-router-dom'
import { Box, CircularProgress } from '@mui/material'
import { useAuth } from './useAuth.js'
import { storePaths } from '../app/storePaths.js'

export function ProtectedRoute() {
  const { user, loading } = useAuth(); const location = useLocation()
  if (loading) return <Box className="auth-loading"><CircularProgress aria-label="Loading account" /></Box>
  return user ? <Outlet /> : <Navigate to={storePaths.login} replace state={{ from: location.pathname }} />
}

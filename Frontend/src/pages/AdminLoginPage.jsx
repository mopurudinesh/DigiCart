import { useEffect, useState } from 'react'
import { Alert, Box, Button, Container, InputAdornment, Link, Paper, Stack, TextField, Typography, IconButton } from '@mui/material'
import Visibility from '@mui/icons-material/Visibility'
import VisibilityOff from '@mui/icons-material/VisibilityOff'
import AdminPanelSettingsOutlined from '@mui/icons-material/AdminPanelSettingsOutlined'
import { Link as RouterLink, useLocation, useNavigate } from 'react-router-dom'
import { useAuth } from '../auth/useAuth.js'
import BrandLogo from '../components/brand/BrandLogo.jsx'

export default function AdminLoginPage() {
  const { user, loading, loginAdmin } = useAuth()
  const navigate = useNavigate()
  const location = useLocation()
  const [error, setError] = useState('')
  const [busy, setBusy] = useState(false)
  const [showPassword, setShowPassword] = useState(false)
  useEffect(() => { if (!loading && user?.role === 'ADMIN') navigate('/admin/dashboard', { replace: true }) }, [loading, user, navigate])

  async function submit(event) {
    event.preventDefault(); setBusy(true); setError('')
    const data = new FormData(event.currentTarget)
    try {
      const account = await loginAdmin({ email: data.get('email'), password: data.get('password') })
      if (account.role !== 'ADMIN') { setError('Access denied. This account is not authorized for administrator access.'); return }
      navigate(location.state?.from || '/admin/dashboard', { replace: true })
    } catch (err) {
      setError(err.status === 403 ? 'Access denied. This account is not authorized for administrator access.' : err.message || 'Unable to sign in. Please try again.')
    } finally { setBusy(false) }
  }
  return <Box className="admin-login-shell"><Container maxWidth="sm"><Link component={RouterLink} to="/" underline="none" className="auth-brand" aria-label="DigiCart home"><BrandLogo className="auth-brand-image" /></Link>
    <Paper elevation={0} className="admin-login-card"><Box className="admin-login-icon"><AdminPanelSettingsOutlined /></Box><Typography className="eyebrow">Administrator workspace</Typography><Typography variant="h3" className="auth-title">Admin sign in</Typography><Typography color="text.secondary" sx={{ mb: 3 }}>Sign in with your authorized administrator account.</Typography>
      <Stack component="form" spacing={2} onSubmit={submit}>{error && <Alert severity="error">{error}</Alert>}<TextField name="email" label="Email address" type="email" autoComplete="username" required fullWidth autoFocus /><TextField name="password" label="Password" type={showPassword ? 'text' : 'password'} autoComplete="current-password" required fullWidth slotProps={{ input: { endAdornment: <InputAdornment position="end"><IconButton aria-label={showPassword ? 'Hide password' : 'Show password'} onClick={() => setShowPassword(value => !value)} edge="end">{showPassword ? <VisibilityOff /> : <Visibility />}</IconButton></InputAdornment> } }} /><Button type="submit" variant="contained" size="large" disabled={busy}>{busy ? 'Signing in…' : 'Sign in to admin'}</Button></Stack>
      <Box className="admin-login-divider" /><Typography align="center" variant="body2"><Link component={RouterLink} to="/" underline="hover">Return to storefront</Link></Typography>
    </Paper><Typography className="auth-footnote">Administrator access is provisioned by an operator. Customer registration cannot create admin accounts.</Typography>
  </Container></Box>
}

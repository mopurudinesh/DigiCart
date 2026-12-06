import { useEffect, useState } from 'react'
import { Link as RouterLink, useLocation, useNavigate, useSearchParams } from 'react-router-dom'
import { Alert, Box, Button, Container, Divider, IconButton, InputAdornment, Link, Paper, Stack, TextField, Typography } from '@mui/material'
import Visibility from '@mui/icons-material/Visibility'
import VisibilityOff from '@mui/icons-material/VisibilityOff'
import CheckCircleRounded from '@mui/icons-material/CheckCircleRounded'
import { useAuth } from '../auth/useAuth.js'
import { apiClient } from '../api/client.js'
import { storePaths } from '../app/storePaths.js'

function AuthLayout({ eyebrow, title, subtitle, children, footer }) {
  const isLogin = title === 'Sign in'
  return <Box className="auth-page"><Container maxWidth={isLogin ? 'xs' : 'sm'}>
    <Paper className={`auth-card${isLogin ? ' auth-card--login' : ''}`} elevation={0}>
      <Link component={RouterLink} to={storePaths.home} underline="none" className="auth-brand">DigiCart</Link>
      <Typography className="eyebrow">{eyebrow}</Typography><Typography variant="h4" className="auth-title">{title}</Typography>
      {subtitle && <Typography className="auth-subtitle" color="text.secondary">{subtitle}</Typography>}{children}<Divider sx={{ my: 2 }} />{footer}
    </Paper>
    <Typography className="auth-footnote">© 2026 DigiCart. All rights reserved.</Typography></Container></Box>
}
export function LoginPage() {
  const { login }=useAuth(); const nav=useNavigate(); const location=useLocation(); const [error,setError]=useState(''); const [accountMissing,setAccountMissing]=useState(false); const [busy,setBusy]=useState(false); const [showPassword,setShowPassword]=useState(false)
  async function submit(e){e.preventDefault();setBusy(true);setError('');setAccountMissing(false);const d=new FormData(e.currentTarget);try{await login({email:d.get('email'),password:d.get('password')});nav(location.state?.from || storePaths.home,{replace:true})}catch(err){setAccountMissing(err.code==='ACCOUNT_NOT_FOUND');setError(err.message||'Unable to sign in. Please try again.')}finally{setBusy(false)}}
  return <AuthLayout eyebrow="Welcome back" title="Sign in" subtitle="Use your email to access your account."
    footer={<Stack spacing={1.25} alignItems="center"><Typography className="auth-footer-prompt" align="center" variant="body2">New to DigiCart? <Link component={RouterLink} to={storePaths.register} underline="hover">Create an account</Link></Typography><Typography className="auth-admin-prompt" align="center" variant="body2">Admin? <Link component={RouterLink} to="/admin/login" underline="hover">Log in here</Link></Typography></Stack>}>
    <Stack component="form" spacing={1.5} onSubmit={submit}>{location.state?.message&&<Alert severity="success">{location.state.message}</Alert>}{error&&<Alert severity={accountMissing?'info':'error'} action={accountMissing&&<Button component={RouterLink} to={storePaths.register} color="inherit" size="small">Create account</Button>}>{error}</Alert>}<TextField name="email" label="Email address" type="email" autoComplete="email" required fullWidth autoFocus />
      <TextField name="password" label="Password" type={showPassword?'text':'password'} autoComplete="current-password" required fullWidth
        slotProps={{ input: { endAdornment: <InputAdornment position="end"><IconButton aria-label={showPassword?'Hide password':'Show password'} onClick={()=>setShowPassword(value=>!value)} edge="end">{showPassword?<VisibilityOff />:<Visibility />}</IconButton></InputAdornment> } }} />
      <Typography className="auth-forgot-link" variant="body2"><Link component={RouterLink} to={storePaths.forgotPassword} underline="hover">Forgot password?</Link></Typography>
      <Button type="submit" variant="contained" size="large" disabled={busy}>{busy?'Signing in…':'Sign in'}</Button></Stack>
  </AuthLayout>
}
export function RegisterPage() {
  const { register }=useAuth(); const nav=useNavigate(); const [error,setError]=useState(''); const [busy,setBusy]=useState(false); const [showPassword,setShowPassword]=useState(false)
  async function submit(e){e.preventDefault();setBusy(true);setError('');const d=new FormData(e.currentTarget);if(d.get('password')!==d.get('confirmPassword')){setError('Passwords do not match.');setBusy(false);return}const values={firstName:d.get('firstName'),lastName:d.get('lastName'),email:d.get('email'),password:d.get('password'),phoneNumber:d.get('phoneNumber')||null};try{await register(values);nav(`${storePaths.verifyEmail}?email=${encodeURIComponent(values.email)}`,{replace:true})}catch(err){setError(err.message||'Unable to start registration.')}finally{setBusy(false)}}
  return <AuthLayout eyebrow="Join DigiCart" title="Create account"
    footer={<Typography align="center" variant="body2">Already a member? <Link component={RouterLink} to={storePaths.login} underline="hover">Sign in</Link></Typography>}>
    <Stack component="form" spacing={1.75} onSubmit={submit}>{error&&<Alert severity="error">{error}</Alert>}
      <Stack direction={{ xs: 'column', sm: 'row' }} spacing={1.5}>
        <TextField sx={{ flex: 1 }} name="firstName" label="First name" autoComplete="given-name" inputProps={{maxLength:80}} required fullWidth />
        <TextField sx={{ flex: 1 }} name="lastName" label="Last name" autoComplete="family-name" inputProps={{maxLength:80}} required fullWidth />
      </Stack>
      <TextField name="email" label="Email address" type="email" autoComplete="email" required fullWidth />
      <TextField name="phoneNumber" label="Phone number (optional)" autoComplete="tel" fullWidth />
      <TextField name="password" label="Password" type={showPassword?'text':'password'} autoComplete="new-password" helperText="At least 8 characters, including an uppercase letter, a number, and a special character." inputProps={{minLength:8,maxLength:72,pattern:'(?=.*[A-Z])(?=.*[0-9])(?=.*[^A-Za-z0-9]).+'}} required fullWidth
        slotProps={{ input: { endAdornment: <InputAdornment position="end"><IconButton aria-label={showPassword?'Hide password':'Show password'} onClick={()=>setShowPassword(value=>!value)} edge="end">{showPassword?<VisibilityOff />:<Visibility />}</IconButton></InputAdornment> } }} />
      <TextField name="confirmPassword" label="Confirm password" type={showPassword?'text':'password'} autoComplete="new-password" required fullWidth
        slotProps={{ input: { endAdornment: <InputAdornment position="end"><IconButton aria-label={showPassword?'Hide passwords':'Show passwords'} onClick={()=>setShowPassword(value=>!value)} edge="end">{showPassword?<VisibilityOff />:<Visibility />}</IconButton></InputAdornment> } }} />
      <Button className="register-submit-button" type="submit" variant="contained" size="large" disabled={busy}>{busy?'Creating account…':'Create account'}</Button></Stack>
  </AuthLayout>
}
function OtpSuccess({ title, message }) {
  return <Stack className="otp-success-state" alignItems="center" spacing={1.25} role="status" aria-live="polite">
    <CheckCircleRounded className="otp-success-mark" aria-hidden="true" />
    <Typography variant="h5" fontWeight={750}>{title}</Typography>
    <Typography color="text.secondary" align="center">{message}</Typography>
  </Stack>
}

function useResendCountdown() {
  const [seconds,setSeconds]=useState(60)
  useEffect(()=>{if(seconds<=0)return undefined;const timer=window.setTimeout(()=>setSeconds(value=>value-1),1000);return()=>window.clearTimeout(timer)},[seconds])
  return [seconds,()=>setSeconds(60)]
}

export function VerifyEmailPage() {
  const [params]=useSearchParams(); const nav=useNavigate(); const [email,setEmail]=useState(params.get('email')||'');
  const [otp,setOtp]=useState(''); const [error,setError]=useState(''); const [busy,setBusy]=useState(false); const [verified,setVerified]=useState(false);
  const [seconds,restartCountdown]=useResendCountdown()
  useEffect(()=>{if(!verified)return undefined;const timer=window.setTimeout(()=>nav(storePaths.login,{replace:true,state:{message:'Registration successful. Your email is verified; please sign in.'}}),2200);return()=>window.clearTimeout(timer)},[verified,nav])
  async function verify(event){event.preventDefault();setBusy(true);setError('');try{await apiClient.request('/auth/register/verify',{method:'POST',body:{email,otp}});setVerified(true)}catch(err){setError(err.message||'That code could not be verified.')}finally{setBusy(false)}}
  async function resend(){setBusy(true);setError('');try{await apiClient.request('/auth/register/resend',{method:'POST',body:{email}});restartCountdown()}catch(err){setError(err.message||'Could not resend the code.')}finally{setBusy(false)}}
  return <AuthLayout eyebrow="Email verification" title={verified?'Registration successful':'Verify your email'} subtitle={verified?undefined:'Enter the 6-digit code we sent to your email address.'}
    footer={!verified&&<Typography align="center" variant="body2">Already a member? <Link component={RouterLink} to={storePaths.login} underline="hover">Sign in</Link></Typography>}>
    {verified?<><OtpSuccess title="Successfully registered" message="Your email is verified. Taking you to sign in…"/><Link className="otp-back-link" component={RouterLink} to={storePaths.login} state={{message:'Registration successful. Your email is verified; please sign in.'}}>Go to sign in now</Link></>:<Stack component="form" spacing={1.75} onSubmit={verify}>
      {error&&<Alert severity="error">{error}</Alert>}
      <TextField label="Email address" type="email" value={email} onChange={event=>setEmail(event.target.value)} autoComplete="email" required fullWidth />
      <TextField label="Verification code" value={otp} onChange={event=>setOtp(event.target.value.replace(/\D/g,'').slice(0,6))} inputProps={{inputMode:'numeric',maxLength:6,pattern:'[0-9]{6}',autoComplete:'one-time-code'}} required fullWidth />
      <Button type="submit" variant="contained" size="large" disabled={busy||otp.length!==6}>{busy?'Verifying…':'Verify email'}</Button>
      <Typography className="otp-resend-prompt" variant="body2">{seconds>0?`Resend code in ${seconds}s`:<Button type="button" variant="text" onClick={resend} disabled={busy}>Resend code</Button>}</Typography>
    </Stack>}
  </AuthLayout>
}

export function ForgotPasswordPage() {
  const nav=useNavigate(); const [email,setEmail]=useState(''); const [otp,setOtp]=useState(''); const [password,setPassword]=useState(''); const [confirmPassword,setConfirmPassword]=useState('');
  const [requested,setRequested]=useState(false); const [complete,setComplete]=useState(false); const [busy,setBusy]=useState(false); const [error,setError]=useState(''); const [showPassword,setShowPassword]=useState(false);
  const [seconds,restartCountdown]=useResendCountdown()
  useEffect(()=>{if(!complete)return undefined;const timer=window.setTimeout(()=>nav(storePaths.login,{replace:true,state:{message:'Password updated. Sign in with your new password.'}}),2200);return()=>window.clearTimeout(timer)},[complete,nav])
  async function requestCode(event){event.preventDefault();setBusy(true);setError('');try{await apiClient.request('/auth/password-reset/request',{method:'POST',body:{email}});setRequested(true);restartCountdown()}catch(err){setError(err.message||'Could not request a reset code.')}finally{setBusy(false)}}
  async function resetPassword(event){event.preventDefault();setBusy(true);setError('');if(password!==confirmPassword){setError('Passwords do not match.');setBusy(false);return}try{await apiClient.request('/auth/password-reset/confirm',{method:'POST',body:{email,otp,newPassword:password}});setComplete(true)}catch(err){setError(err.message||'That code could not be verified.')}finally{setBusy(false)}}
  async function resendCode(){setBusy(true);setError('');try{await apiClient.request('/auth/password-reset/request',{method:'POST',body:{email}});restartCountdown()}catch(err){setError(err.message||'Could not resend the code.')}finally{setBusy(false)}}
  return <AuthLayout eyebrow="Account recovery" title={complete?'Password updated':'Forgot password'} subtitle={complete?undefined:requested?'Enter your email code and choose a new password.':'We’ll email you a code to reset your password.'}
    footer={!complete&&<Typography align="center" variant="body2">Remembered it? <Link component={RouterLink} to={storePaths.login} underline="hover">Sign in</Link></Typography>}>
    {complete?<><OtpSuccess title="Password changed" message="Your password was updated. Taking you to sign in…"/><Link className="otp-back-link" component={RouterLink} to={storePaths.login} state={{message:'Password updated. Sign in with your new password.'}}>Go to sign in now</Link></>:requested?<Stack component="form" spacing={1.5} onSubmit={resetPassword}>
      {error&&<Alert severity="error">{error}</Alert>}
      <TextField label="Email address" type="email" value={email} onChange={event=>setEmail(event.target.value)} autoComplete="email" required fullWidth />
      <TextField label="Verification code" value={otp} onChange={event=>setOtp(event.target.value.replace(/\D/g,'').slice(0,6))} inputProps={{inputMode:'numeric',maxLength:6,pattern:'[0-9]{6}',autoComplete:'one-time-code'}} required fullWidth />
      <TextField label="New password" type={showPassword?'text':'password'} value={password} onChange={event=>setPassword(event.target.value)} autoComplete="new-password" helperText="At least 8 characters, including an uppercase letter, a number, and a special character." inputProps={{minLength:8,maxLength:72,pattern:'(?=.*[A-Z])(?=.*[0-9])(?=.*[^A-Za-z0-9]).+'}} required fullWidth slotProps={{input:{endAdornment:<InputAdornment position="end"><IconButton aria-label={showPassword?'Hide password':'Show password'} onClick={()=>setShowPassword(value=>!value)} edge="end">{showPassword?<VisibilityOff/>:<Visibility/>}</IconButton></InputAdornment>}}}/>
      <TextField label="Confirm new password" type={showPassword?'text':'password'} value={confirmPassword} onChange={event=>setConfirmPassword(event.target.value)} autoComplete="new-password" required fullWidth />
      <Button type="submit" variant="contained" size="large" disabled={busy||otp.length!==6}>{busy?'Updating…':'Change password'}</Button>
      <Typography className="otp-resend-prompt" variant="body2">{seconds>0?`Resend code in ${seconds}s`:<Button type="button" variant="text" onClick={resendCode} disabled={busy}>Resend code</Button>}</Typography>
    </Stack>:<Stack component="form" spacing={1.75} onSubmit={requestCode}>{error&&<Alert severity="error">{error}</Alert>}<TextField label="Email address" type="email" value={email} onChange={event=>setEmail(event.target.value)} autoComplete="email" required fullWidth /><Button type="submit" variant="contained" size="large" disabled={busy}>{busy?'Sending code…':'Send verification code'}</Button></Stack>}
  </AuthLayout>
}

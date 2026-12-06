import { useEffect, useState } from 'react'
import { Alert, Avatar, Box, Button, Card, CardContent, CircularProgress, Container, Divider, Link, Paper, Stack, Typography } from '@mui/material'
import ArrowForwardRounded from '@mui/icons-material/ArrowForwardRounded'
import CheckCircleOutlineRounded from '@mui/icons-material/CheckCircleOutlineRounded'
import Inventory2Outlined from '@mui/icons-material/Inventory2Outlined'
import LogoutRounded from '@mui/icons-material/LogoutRounded'
import PersonOutlineRounded from '@mui/icons-material/PersonOutlineRounded'
import ShoppingBagOutlined from '@mui/icons-material/ShoppingBagOutlined'
import WatchOutlined from '@mui/icons-material/WatchOutlined'
import FavoriteBorderRounded from '@mui/icons-material/FavoriteBorderRounded'
import HomeOutlined from '@mui/icons-material/HomeOutlined'
import { Link as RouterLink, useNavigate } from 'react-router-dom'
import { useAuth } from '../auth/useAuth.js'
import { ordersApi } from '../api/ordersApi.js'
import { storePaths } from '../app/storePaths.js'
import StoreHeader from '../components/layout/StoreHeader.jsx'
import StoreFooter from '../components/layout/StoreFooter.jsx'
import { formatCurrency } from '../utils/currency.js'
import { usePageMetadata } from '../hooks/usePageMetadata.js'

function formatDate(value) {
  if (!value) return 'Date unavailable'
  const date = new Date(`${value}Z`)
  return Number.isNaN(date.getTime()) ? 'Date unavailable' : new Intl.DateTimeFormat('en-IN', { dateStyle: 'medium' }).format(date)
}

function OrderPreview({ order }) {
  const firstItem = order.items?.[0]
  return <Card elevation={0} className="account-order-card"><CardContent>
    <Stack direction={{ xs: 'column', sm: 'row' }} alignItems={{ xs: 'stretch', sm: 'center' }} justifyContent="space-between" gap={1.5}>
      <Stack direction="row" alignItems="center" spacing={1.5} sx={{ minWidth: 0 }}>
        <Box className="account-order-image">
          {firstItem?.imageUrl ? <img src={firstItem.imageUrl} alt="" loading="lazy" /> : <Inventory2Outlined aria-hidden="true" />}
        </Box>
        <Box sx={{ minWidth: 0 }}>
          <Typography fontWeight={700} noWrap>{firstItem?.productName || `Order #${order.orderId}`}</Typography>
          <Typography variant="body2" color="text.secondary">Order #{order.orderId} · {formatDate(order.paidAt || order.placedAt)}</Typography>
          <Typography variant="caption" color="text.secondary">{order.itemCount} {order.itemCount === 1 ? 'item' : 'items'} · Paid</Typography>
        </Box>
      </Stack>
      <Stack direction="row" alignItems="center" justifyContent="space-between" spacing={2}>
        <Typography fontWeight={750}>{formatCurrency(Number(order.totalAmount))}</Typography>
        <Button component={RouterLink} to={storePaths.order(order.orderId)} endIcon={<ArrowForwardRounded />} size="small">Details</Button>
      </Stack>
    </Stack>
  </CardContent></Card>
}

export default function AccountPage() {
  usePageMetadata('Your Account | DigiCart', 'Manage your DigiCart profile, saved addresses, wishlist and orders.', { noIndex: true })
  const { user, logout } = useAuth()
  const navigate = useNavigate()
  const [result, setResult] = useState(null)
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')
  const [signOutError, setSignOutError] = useState('')

  useEffect(() => {
    let active = true
    ordersApi.list({ page: 0, size: 3 })
      .then(data => { if (active) setResult(data) })
      .catch(err => { if (active) setError(err.message || 'Recent orders could not be loaded.') })
      .finally(() => { if (active) setLoading(false) })
    return () => { active = false }
  }, [])

  function loadOrders() {
    setLoading(true)
    setError('')
    ordersApi.list({ page: 0, size: 3 })
      .then(setResult)
      .catch(err => setError(err.message || 'Recent orders could not be loaded.'))
      .finally(() => setLoading(false))
  }

  async function signOut() {
    setSignOutError('')
    try { await logout(); navigate(storePaths.home, { replace: true }) }
    catch (err) { setSignOutError(err.message || 'Could not sign out. Please try again.') }
  }

  const name = `${user?.firstName || ''} ${user?.lastName || ''}`.trim() || 'DigiCart member'
  const initial = user?.firstName?.trim()?.[0]?.toUpperCase() || 'D'

  return <Box className="page-shell"><StoreHeader />
    <Container maxWidth="lg" className="account-page-content">
      <Paper elevation={0} className="account-welcome"><Stack direction="row" alignItems="center" spacing={2}>
        <Avatar className="account-welcome-avatar">{initial}</Avatar><Box>
          <Typography className="account-eyebrow">YOUR DIGICART</Typography>
          <Typography component="h1" className="account-title">Welcome, {user?.firstName || 'back'}</Typography>
          <Typography className="account-welcome-copy">Your orders, profile and shopping links in one place.</Typography>
        </Box>
      </Stack></Paper>

      {signOutError && <Alert severity="error" sx={{ mt: 2 }}>{signOutError}</Alert>}
      <Box className="account-layout">
        <Paper component="nav" aria-label="Account navigation" elevation={0} className="account-nav">
          <Typography className="account-nav-heading">MY DIGICART</Typography>
          <Link href="#recent-orders" underline="none" className="account-nav-link account-nav-link-active"><ShoppingBagOutlined /> Orders</Link>
          <Link href="#profile-details" underline="none" className="account-nav-link"><PersonOutlineRounded /> Profile details</Link>
          <Link component={RouterLink} to={storePaths.wishlist} underline="none" className="account-nav-link"><FavoriteBorderRounded /> Wishlist</Link>
          <Link component={RouterLink} to={storePaths.addresses} underline="none" className="account-nav-link"><HomeOutlined /> Saved addresses</Link>
          <Divider sx={{ my: 1.5 }} />
          <Typography className="account-nav-heading">SHOP COLLECTIONS</Typography>
          <Link component={RouterLink} to={storePaths.shop('Footwear')} underline="none" className="account-nav-link"><ShoppingBagOutlined /> Footwear</Link>
          <Link component={RouterLink} to={storePaths.shop('Watches')} underline="none" className="account-nav-link"><WatchOutlined /> Watches</Link>
          <Button onClick={signOut} startIcon={<LogoutRounded />} className="account-signout-link">Sign out</Button>
        </Paper>

        <Stack className="account-main" spacing={2.5}>
          <Paper component="section" id="recent-orders" elevation={0} className="account-section">
            <Stack direction="row" alignItems="center" justifyContent="space-between" gap={1} className="account-section-heading">
              <Box><Typography className="account-eyebrow">ORDER HISTORY</Typography><Typography component="h2" variant="h5">Recent orders</Typography></Box>
              <Button component={RouterLink} to={storePaths.orders} endIcon={<ArrowForwardRounded />}>View all</Button>
            </Stack>
            {loading && <Box className="catalog-loading"><CircularProgress size={30} aria-label="Loading recent orders" /></Box>}
            {error && <Alert severity="error" action={<Button color="inherit" size="small" onClick={loadOrders}>Retry</Button>}>{error}</Alert>}
            {!loading && !error && result?.orders?.length === 0 && <Box className="account-empty-orders">
              <Inventory2Outlined /><Typography component="h3" variant="h6">Your first order starts here</Typography>
              <Typography color="text.secondary">Completed purchases will appear here so you can revisit their details.</Typography>
              <Button component={RouterLink} to={storePaths.home} variant="contained" endIcon={<ArrowForwardRounded />} sx={{ mt: 1 }}>Explore DigiCart</Button>
            </Box>}
            {!loading && !error && Boolean(result?.orders?.length) && <Stack spacing={1.25} className="account-order-list">{result.orders.map(order => <OrderPreview key={order.orderId} order={order} />)}</Stack>}
          </Paper>

          <Paper component="section" id="profile-details" elevation={0} className="account-section">
            <Stack direction="row" alignItems="center" spacing={1.25} className="account-section-heading"><PersonOutlineRounded color="primary" />
              <Box><Typography className="account-eyebrow">ACCOUNT INFORMATION</Typography><Typography component="h2" variant="h5">Profile details</Typography></Box>
            </Stack>
            <Box className="account-profile-grid">
              <Box><Typography className="account-detail-label">Name</Typography><Typography>{name}</Typography></Box>
              <Box><Typography className="account-detail-label">Email address</Typography><Typography className="account-email">{user?.email || 'Not available'}</Typography></Box>
              {user?.phoneNumber && <Box><Typography className="account-detail-label">Phone number</Typography><Typography>{user.phoneNumber}</Typography></Box>}
              <Box className="account-verified"><CheckCircleOutlineRounded /><Typography variant="body2">Email verified</Typography></Box>
            </Box>
          </Paper>

          <Paper component="section" elevation={0} className="account-shop-panel">
            <Box><Typography className="account-eyebrow">FIND YOUR NEXT FAVOURITE</Typography><Typography component="h2" variant="h5">Keep exploring</Typography></Box>
            <Stack direction="row" spacing={1.25} className="paired-action-buttons">
              <Button component={RouterLink} to={storePaths.shop('Footwear')} variant="contained">Shop footwear</Button>
              <Button component={RouterLink} to={storePaths.shop('Watches')} variant="outlined">Shop watches</Button>
            </Stack>
          </Paper>
        </Stack>
      </Box>
    </Container><StoreFooter />
  </Box>
}

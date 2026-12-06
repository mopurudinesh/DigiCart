import { useEffect, useState } from 'react'
import {
  Alert, Box, Button, Card, CardContent, Chip, CircularProgress, Container, Divider,
  Pagination, Paper, Stack, Typography,
} from '@mui/material'
import { Link as RouterLink } from 'react-router-dom'
import ArrowBackRounded from '@mui/icons-material/ArrowBackRounded'
import Inventory2Outlined from '@mui/icons-material/Inventory2Outlined'
import StoreHeader from '../components/layout/StoreHeader.jsx'
import StoreFooter from '../components/layout/StoreFooter.jsx'
import { storePaths } from '../app/storePaths.js'
import { ordersApi } from '../api/ordersApi.js'
import { formatCurrency } from '../utils/currency.js'

const PAGE_SIZE = 10

function formatDate(value) {
  if (!value) return 'Date unavailable'
  const date = new Date(`${value}Z`)
  return Number.isNaN(date.getTime()) ? 'Date unavailable' : new Intl.DateTimeFormat('en-IN', {
    dateStyle: 'medium', timeStyle: 'short',
  }).format(date)
}

export default function OrdersPage() {
  const [page, setPage] = useState(0)
  const [result, setResult] = useState(null)
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')

  useEffect(() => {
    let active = true
    ordersApi.list({ page, size: PAGE_SIZE })
      .then((data) => { if (active) { setResult(data); setError('') } })
      .catch((err) => { if (active) setError(err.message || 'Your orders could not be loaded.') })
      .finally(() => { if (active) setLoading(false) })
    return () => { active = false }
  }, [page])

  async function retry() {
    setLoading(true); setError('')
    try { setResult(await ordersApi.list({ page, size: PAGE_SIZE })) }
    catch (err) { setError(err.message || 'Your orders could not be loaded.') }
    finally { setLoading(false) }
  }

  function changePage(_event, nextPage) {
    const zeroBasedPage = nextPage - 1
    setLoading(true); setError('')
    setPage(zeroBasedPage)
  }

  return <Box className="page-shell"><StoreHeader /><Container maxWidth="md" className="orders-page-content">
    <Button component={RouterLink} to={storePaths.home} startIcon={<ArrowBackRounded />} className="back-to-store">Continue shopping</Button>
    <Typography component="h1" className="cart-page-title">Your orders</Typography>
    <Typography color="text.secondary" sx={{ mb: 3 }}>Your completed purchases, newest first.</Typography>

    {error && <Alert severity="error" sx={{ mb: 2 }} action={<Button color="inherit" onClick={retry}>Try again</Button>}>{error}</Alert>}
    {loading && <Box className="catalog-loading"><CircularProgress aria-label="Loading your orders" /></Box>}
    {!loading && !error && result?.orders?.length === 0 && <Paper elevation={0} className="orders-empty">
      <Inventory2Outlined color="primary" />
      <Typography component="h2" variant="h6" sx={{ mt: 1 }}>No completed orders yet</Typography>
      <Typography color="text.secondary" sx={{ mt: 1 }}>Your paid purchases will appear here.</Typography>
      <Button component={RouterLink} to={storePaths.home} variant="contained" sx={{ mt: 2 }}>Explore the store</Button>
    </Paper>}

    {!loading && !error && result?.orders?.length > 0 && <Stack spacing={2}>
      {result.orders.map((order) => <Card key={order.orderId} elevation={0} className="order-history-card">
        <CardContent>
          <Stack direction={{ xs: 'column', sm: 'row' }} justifyContent="space-between" alignItems={{ xs: 'flex-start', sm: 'center' }} gap={1}>
            <Box>
              <Typography component="h2" variant="h6">Order #{order.orderId}</Typography>
              <Typography variant="body2" color="text.secondary">Placed {formatDate(order.paidAt || order.placedAt)}</Typography>
            </Box>
            <Stack direction="row" spacing={1} alignItems="center">
              <Chip size="small" color="success" label="Paid" />
              <Typography fontWeight={700}>{formatCurrency(Number(order.totalAmount))}</Typography>
            </Stack>
          </Stack>
          <Divider sx={{ my: 2 }} />
          <Stack spacing={1.5}>
            {order.items.slice(0, 2).map((item) => <Stack key={item.lineId} direction="row" spacing={1.5} alignItems="center">
              <Box className="order-history-image">
                {item.imageUrl ? <img src={item.imageUrl} alt="" loading="lazy" /> : <Inventory2Outlined aria-hidden="true" />}
              </Box>
              <Box sx={{ minWidth: 0, flex: 1 }}>
                <Typography fontWeight={650} noWrap>{item.productName}</Typography>
                {item.variantLabel && <Typography variant="caption" color="text.secondary">{item.variantLabel}</Typography>}
                <Typography variant="body2" color="text.secondary">{item.categoryName} · Qty {item.quantity}</Typography>
              </Box>
              <Typography variant="body2" fontWeight={650}>{formatCurrency(Number(item.lineTotal))}</Typography>
            </Stack>)}
            {order.items.length > 2 && <Typography variant="body2" color="text.secondary">+ {order.items.length - 2} more item types</Typography>}
          </Stack>
          <Stack direction="row" justifyContent="space-between" alignItems="center" sx={{ mt: 2 }}>
            <Typography variant="body2" color="text.secondary">{order.itemCount} {order.itemCount === 1 ? 'item' : 'items'}</Typography>
            <Button component={RouterLink} to={storePaths.order(order.orderId)} variant="outlined">View order details</Button>
          </Stack>
        </CardContent>
      </Card>)}
      {result.totalPages > 1 && <Pagination
        className="orders-pagination" count={result.totalPages} page={page + 1}
        onChange={changePage} color="primary" aria-label="Order history pages" />}
    </Stack>}
  </Container><StoreFooter /></Box>
}

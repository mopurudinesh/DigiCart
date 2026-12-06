import { useEffect, useState } from 'react'
import {
  Alert, Box, Button, Chip, CircularProgress, Container, Divider, Paper, Stack, Typography,
} from '@mui/material'
import { Link as RouterLink, useParams } from 'react-router-dom'
import ArrowBackRounded from '@mui/icons-material/ArrowBackRounded'
import CheckCircleOutlineRounded from '@mui/icons-material/CheckCircleOutlineRounded'
import Inventory2Outlined from '@mui/icons-material/Inventory2Outlined'
import StoreHeader from '../components/layout/StoreHeader.jsx'
import StoreFooter from '../components/layout/StoreFooter.jsx'
import { storePaths } from '../app/storePaths.js'
import { ordersApi } from '../api/ordersApi.js'
import { formatCurrency } from '../utils/currency.js'
import { usePageMetadata } from '../hooks/usePageMetadata.js'

function formatDate(value) {
  if (!value) return 'Date unavailable'
  const date = new Date(`${value}Z`)
  return Number.isNaN(date.getTime()) ? 'Date unavailable' : new Intl.DateTimeFormat('en-IN', {
    dateStyle: 'medium', timeStyle: 'short',
  }).format(date)
}

export default function OrderDetailsPage() {
  usePageMetadata('Order details | DigiCart', 'View your DigiCart order, payment summary and delivery address.', { noIndex: true })
  const { orderId } = useParams()
  const [result, setResult] = useState(null)
  const [failure, setFailure] = useState(null)

  useEffect(() => {
    let active = true
    ordersApi.get(orderId).then((data) => { if (active) setResult({ id: orderId, order: data }) })
      .catch((err) => { if (active) setFailure({ id: orderId, message: err.message || 'Order details could not be loaded.' }) })
    return () => { active = false }
  }, [orderId])

  const order = result?.id === orderId ? result.order : null
  const error = failure?.id === orderId ? failure.message : ''
  const loading = !order && !error

  return <Box className="page-shell"><StoreHeader /><Container maxWidth="md" className="orders-page-content">
    <Button component={RouterLink} to={storePaths.orders} startIcon={<ArrowBackRounded />} className="back-to-store">All orders</Button>
    {loading && <Box className="catalog-loading"><CircularProgress aria-label="Loading order details" /></Box>}
    {error && <Alert severity="error" sx={{ mt: 2 }}>{error}</Alert>}
    {!loading && !error && order && <>
      <Paper elevation={0} className="order-confirmation-banner">
        <CheckCircleOutlineRounded color="success" />
        <Box sx={{ flex: 1 }}>
          <Typography component="h1" variant="h5">Payment confirmed</Typography>
          <Typography color="text.secondary">Order #{order.orderId} · {formatDate(order.paidAt || order.placedAt)}</Typography>
        </Box>
        <Chip color="success" label="Paid" />
      </Paper>
      <Typography component="h2" variant="h5" sx={{ mt: 3, mb: 1 }}>Items in this order</Typography>
      <Stack spacing={1.5}>
        {order.items.map((item) => <Paper key={item.lineId} elevation={0} className="order-detail-item">
          <Box className="order-detail-image">
            {item.imageUrl ? <img src={item.imageUrl} alt={item.productName} /> : <Inventory2Outlined aria-hidden="true" />}
          </Box>
          <Box sx={{ minWidth: 0, flex: 1 }}>
            <Typography variant="overline" color="text.secondary">{item.categoryName}</Typography>
            <Typography component="h3" variant="h6">{item.productName}</Typography>
            {item.variantLabel && <Typography variant="body2" color="text.secondary">{item.variantLabel}</Typography>}
            <Typography color="text.secondary" sx={{ mt: .5, whiteSpace: 'pre-line' }}>{item.productDescription}</Typography>
            <Typography variant="body2" sx={{ mt: 1 }}>{formatCurrency(Number(item.unitPrice))} each · Qty {item.quantity}</Typography>
          </Box>
          <Typography fontWeight={700}>{formatCurrency(Number(item.lineTotal))}</Typography>
        </Paper>)}
      </Stack>
      <Paper component="section" elevation={0} className="order-totals-card">
        <Typography component="h2" variant="h6" sx={{ mb: 2 }}>Payment summary</Typography>
        <Stack spacing={1.2}>
          <Stack direction="row" justifyContent="space-between"><Typography color="text.secondary">Items subtotal</Typography><Typography>{formatCurrency(Number(order.subtotal))}</Typography></Stack>
          {Number(order.shippingAmount) > 0 && <Stack direction="row" justifyContent="space-between"><Typography color="text.secondary">Delivery</Typography><Typography>{formatCurrency(Number(order.shippingAmount))}</Typography></Stack>}
          <Stack direction="row" justifyContent="space-between"><Typography color="text.secondary">Platform fee</Typography><Typography>{formatCurrency(Number(order.platformFee))}</Typography></Stack>
          <Stack direction="row" justifyContent="space-between"><Typography color="text.secondary">GST (0.8%)</Typography><Typography>{formatCurrency(Number(order.gstAmount))}</Typography></Stack>
          <Divider />
          <Stack direction="row" justifyContent="space-between"><Typography fontWeight={700}>Total paid</Typography><Typography fontWeight={750} color="primary.main">{formatCurrency(Number(order.totalAmount))}</Typography></Stack>
        </Stack>
      </Paper>
      {order.deliveryAddressLine1 && <Paper component="section" elevation={0} className="order-totals-card" sx={{ mt: 2 }}>
        <Typography component="h2" variant="h6" sx={{ mb: 1 }}>Delivered to</Typography>
        <Typography fontWeight={650}>{order.deliveryRecipientName} · {order.deliveryPhoneNumber}</Typography>
        <Typography color="text.secondary">{[order.deliveryAddressLine1, order.deliveryAddressLine2, order.deliveryCity, order.deliveryState, order.deliveryPostalCode, order.deliveryCountry].filter(Boolean).join(', ')}</Typography>
      </Paper>}
      <Stack direction={{ xs: 'column', sm: 'row' }} spacing={1.5} sx={{ mt: 2 }}>
        <Button component={RouterLink} to={storePaths.orders} variant="outlined">Back to orders</Button>
        <Button component={RouterLink} to={storePaths.home} variant="contained">Continue shopping</Button>
      </Stack>
    </>}
  </Container><StoreFooter /></Box>
}

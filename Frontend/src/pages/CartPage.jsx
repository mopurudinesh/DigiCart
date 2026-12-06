import { useEffect, useState } from 'react'
import { Alert, Box, Button, CircularProgress, Container, FormControl, IconButton, InputLabel, MenuItem, Paper, Select, Stack, TextField, Typography } from '@mui/material'
import AddRounded from '@mui/icons-material/AddRounded'
import ArrowBackRounded from '@mui/icons-material/ArrowBackRounded'
import RemoveRounded from '@mui/icons-material/RemoveRounded'
import DeleteOutlineRounded from '@mui/icons-material/DeleteOutlineRounded'
import { Link as RouterLink, useNavigate } from 'react-router-dom'
import { useCart } from '../cart/useCart.js'
import StoreHeader from '../components/layout/StoreHeader.jsx'
import StoreFooter from '../components/layout/StoreFooter.jsx'
import { formatCurrency } from '../utils/currency.js'
import { paymentApi } from '../api/paymentApi.js'
import { storePaths } from '../app/storePaths.js'
import { digiCartColors } from '../app/theme.js'
import { accountApi } from '../api/accountApi.js'

function loadRazorpay() {
  if (window.Razorpay) return Promise.resolve(true)
  return new Promise((resolve) => {
    const existing = document.querySelector('script[data-razorpay-checkout]')
    if (existing) { existing.addEventListener('load', () => resolve(true), { once: true }); existing.addEventListener('error', () => resolve(false), { once: true }); return }
    const script = document.createElement('script')
    script.src = 'https://checkout.razorpay.com/v1/checkout.js'
    script.async = true; script.dataset.razorpayCheckout = 'true'
    script.onload = () => resolve(true); script.onerror = () => resolve(false)
    document.body.appendChild(script)
  })
}

export default function CartPage() {
  const { cart, loading, error, refresh, updateItem, removeItem } = useCart()
  const navigate = useNavigate()
  const [actionError, setActionError] = useState('')
  const [busyProduct, setBusyProduct] = useState(null)
  const [checkoutBusy, setCheckoutBusy] = useState(false)
  const [pendingOrders, setPendingOrders] = useState([])
  const [recoveringOrder, setRecoveringOrder] = useState(null)
  const [addresses, setAddresses] = useState([])
  const [selectedAddressId, setSelectedAddressId] = useState('')
  const [addressError, setAddressError] = useState('')
  const [couponCode,setCouponCode]=useState('')
  const [couponQuote,setCouponQuote]=useState(null)
  const [couponError,setCouponError]=useState('')
  const [couponBusy,setCouponBusy]=useState(false)

  useEffect(() => {
    let active = true
    accountApi.addresses().then(items => {
      if (active) {
        setAddresses(items)
        setSelectedAddressId(String(items.find(item => item.defaultAddress)?.id ?? items[0]?.id ?? ''))
        setAddressError('')
      }
    }).catch(err => { if (active) setAddressError(err.message || 'Saved delivery addresses could not be loaded.') })
    return () => { active = false }
  }, [])

  async function refreshPending() {
    try { setPendingOrders(await paymentApi.pending()) } catch { /* cart remains available if status lookup is offline */ }
  }
  useEffect(() => {
    let active = true
    paymentApi.returnedFromCheckout()
      .then(async (results) => {
        if (!active) return
        const paid = results.find((result) => result.status === 'SUCCESS')
        if (paid) { navigate(storePaths.checkoutSuccess, { state: paid }); return }
        const pending = await paymentApi.pending()
        if (active) setPendingOrders(pending)
        await refresh()
      })
      .catch(() => paymentApi.pending().then((orders) => { if (active) setPendingOrders(orders) }).catch(() => {}))
    return () => { active = false }
  }, [navigate, refresh])

  async function update(productId, variantId, quantity) {
    setBusyProduct(productId); setActionError('')
    try { await updateItem(productId, variantId, quantity);setCouponQuote(null) }
    catch (err) { setActionError(err.message || 'Could not update your cart.') }
    finally { setBusyProduct(null) }
  }
  async function remove(productId, variantId) {
    setBusyProduct(productId); setActionError('')
    try { await removeItem(productId, variantId);setCouponQuote(null) }
    catch (err) { setActionError(err.message || 'Could not remove this product.') }
    finally { setBusyProduct(null) }
  }

  async function applyCoupon(event) {
    event.preventDefault();setCouponBusy(true);setCouponError('')
    try { const quote=await paymentApi.quoteCoupon(couponCode.trim());setCouponQuote(quote);setCouponCode(quote.code) }
    catch(err){setCouponQuote(null);setCouponError(err.message||'That coupon could not be applied.')}
    finally{setCouponBusy(false)}
  }

  async function recover(orderId) {
    setRecoveringOrder(orderId); setActionError('')
    try {
      const result = await paymentApi.reconcile(orderId)
      if (result.status === 'SUCCESS') { navigate(storePaths.checkoutSuccess, { state: result }); await refresh(); return }
      setActionError(result.message || 'Payment is still being checked. Your cart is safe.')
      await refreshPending()
    } catch (err) { setActionError(err.message || 'Could not check payment status yet.') }
    finally { setRecoveringOrder(null) }
  }

  async function cancelPendingCheckout(orderId) {
    setRecoveringOrder(orderId); setActionError('')
    try {
      const result = await paymentApi.cancel(orderId)
      if (result.status === 'SUCCESS') { navigate(storePaths.checkoutSuccess, { state: result }); await refresh(); return }
      if (result.status === 'CANCELLED' || result.status === 'FAILED') {
        await refreshPending(); await refresh()
        setActionError('The old checkout is closed. Your cart is unchanged; proceed to checkout again for the current total.')
        return
      }
      setActionError(result.message || 'Payment is still processing, so this checkout cannot be cancelled yet.')
      await refreshPending()
    } catch (err) { setActionError(err.message || 'Could not cancel this checkout yet.') }
    finally { setRecoveringOrder(null) }
  }

  async function checkout() {
    if (!selectedAddressId) { setActionError(addresses.length ? 'Choose a delivery address before checkout.' : 'Add a delivery address before checkout.'); return }
    setCheckoutBusy(true); setActionError('')
    let session
    try {
      session = await paymentApi.createCheckout(crypto.randomUUID(), selectedAddressId, couponQuote?.code)
      const loaded = await loadRazorpay()
      if (!loaded || !window.Razorpay) throw new Error('Secure checkout could not load. Please check your connection and try again.')
      const options = {
        key: session.keyId, amount: session.amountPaise, currency: session.currency,
        name: 'DigiCart', description: `Order #${session.orderId}`, order_id: session.razorpayOrderId,
        prefill: { name: session.customerName, email: session.customerEmail, contact: session.customerPhone || '' },
        notes: { digicart_order_id: String(session.orderId) }, theme: { color: digiCartColors.midnightNavy },
        handler: async (response) => {
          try {
            const verified = await paymentApi.verify({ orderId: session.orderId, ...response })
            if (verified.status !== 'SUCCESS') throw new Error('Payment is not confirmed yet.')
            await refresh(); navigate(storePaths.checkoutSuccess, { state: verified })
          } catch (err) {
            setActionError(err.message || 'Payment confirmation is pending. Your cart is safe.')
            await recover(session.orderId)
          }
        },
        modal: { ondismiss: () => { paymentApi.cancel(session.orderId).then(async (result) => { await refreshPending(); if (result.status === 'CANCELLED' || result.status === 'FAILED') await refresh() }).catch(() => {}) } },
      }
      const widget = new window.Razorpay(options)
      widget.on('payment.failed', () => { paymentApi.reconcile(session.orderId).then(async (result) => { if (result.status !== 'SUCCESS') setActionError('Payment was not confirmed. Your cart is unchanged.'); await refresh() }).catch(() => setActionError('Payment status is being checked. Your cart is safe.')).finally(refreshPending) })
      widget.open()
    } catch (err) {
      setActionError(err.message || 'Checkout could not start. Your cart is unchanged.')
      await refreshPending()
      if (session?.orderId) { await refresh() }
    } finally { setCheckoutBusy(false) }
  }

  return <Box className="page-shell"><StoreHeader /><Container maxWidth="lg" className="cart-page-content">
    <Button component={RouterLink} to={storePaths.home} startIcon={<ArrowBackRounded />} className="back-to-store">Continue shopping</Button>
    <Typography component="h1" className="cart-page-title">Your cart</Typography>
    {error && <Alert severity="error" action={<Button color="inherit" onClick={() => refresh().catch(() => {})}>Try again</Button>}>{error}</Alert>}
    {actionError && <Alert severity="error" sx={{ mb: 2 }}>{actionError}</Alert>}
    {pendingOrders.length > 0 && <Stack spacing={1} sx={{ mb: 2 }}>{pendingOrders.map((order) => {
      const oldTotal = Math.abs(Number(order.totalAmount) - Number(cart.grandTotal)) > 0.001
      return <Alert key={order.orderId} severity="info" action={<Stack direction="row" spacing={1}><Button color="inherit" disabled={recoveringOrder === order.orderId} onClick={() => recover(order.orderId)}>{recoveringOrder === order.orderId ? 'Checking…' : 'Check status'}</Button><Button color="inherit" disabled={recoveringOrder === order.orderId} onClick={() => cancelPendingCheckout(order.orderId)}>{recoveringOrder === order.orderId ? 'Please wait…' : oldTotal ? 'Cancel old checkout' : 'Cancel checkout'}</Button></Stack>}>{oldTotal ? `Checkout #${order.orderId} uses an older total. Close any open Razorpay window first, then check payment status or cancel it to create a fresh checkout for your current cart. Your cart is safe.` : `Payment for checkout #${order.orderId} needs confirmation. Your cart is safe.`}</Alert>
    })}</Stack>}
    {cart.items.length > 0 && <Paper component="section" elevation={0} className="checkout-address-section">
      <Box><Typography className="account-eyebrow">DELIVERY ADDRESS</Typography><Typography component="h2" variant="h6">Where should we send your order?</Typography></Box>
      {addressError && <Alert severity="error" sx={{ mt: 1 }}>{addressError}</Alert>}
      {addresses.length ? <FormControl size="small" className="checkout-address-select"><InputLabel id="checkout-address-label">Select saved address</InputLabel><Select labelId="checkout-address-label" label="Select saved address" value={selectedAddressId} onChange={event => setSelectedAddressId(event.target.value)}>
        {addresses.map(address => <MenuItem key={address.id} value={String(address.id)}>{address.label}{address.defaultAddress ? ' · Default' : ''} — {address.recipientName}, {address.city}</MenuItem>)}
      </Select></FormControl> : <Stack direction={{ xs: 'column', sm: 'row' }} alignItems={{ xs: 'flex-start', sm: 'center' }} spacing={1}><Typography color="text.secondary">Add a saved delivery address to continue.</Typography><Button component={RouterLink} to={storePaths.addresses} variant="outlined">Add address</Button></Stack>}
    </Paper>}
    {loading && !cart.items.length ? <Box className="catalog-loading"><CircularProgress aria-label="Loading your cart" /></Box>
      : !cart.items.length ? <Paper elevation={0} className="cart-empty"><Typography component="h2" variant="h5">Your cart is empty. Start shopping!</Typography><Typography color="text.secondary" sx={{ my: 1.5 }}>Explore footwear and watches to find something you like.</Typography><Button component={RouterLink} to={storePaths.home} variant="contained">Browse collections</Button></Paper>
      : <Box className="cart-layout"><Stack spacing={1.5} className="cart-item-list">{cart.items.map((item) => <Paper key={`${item.productId}-${item.variantId ?? 'base'}`} component="article" elevation={0} className="cart-item-card">
        {item.imageUrl ? <img src={item.imageUrl} alt={item.productName} className="cart-item-image" /> : <Box className="cart-item-image cart-item-no-image">No image</Box>}
        <Box className="cart-item-details"><Typography variant="caption" color="text.secondary">{item.categoryName}</Typography><Typography component="h2" variant="h6" className="cart-item-name">{item.productName}</Typography>{item.variantLabel&&<Typography variant="body2" color="text.secondary">{item.variantLabel}</Typography>}<Typography className="cart-item-unit">{formatCurrency(Number(item.unitPrice))} each</Typography>
          <Stack direction="row" spacing={1} alignItems="center" className="cart-quantity-control"><IconButton size="small" disabled={busyProduct === item.productId} aria-label={`Decrease ${item.productName} quantity`} onClick={() => update(item.productId, item.variantId, item.quantity - 1)}><RemoveRounded /></IconButton><Typography aria-live="polite" className="cart-quantity">{item.quantity}</Typography><IconButton size="small" disabled={busyProduct === item.productId || item.quantity >= item.availableStock} aria-label={`Increase ${item.productName} quantity`} onClick={() => update(item.productId, item.variantId, item.quantity + 1)}><AddRounded /></IconButton><Button color="inherit" startIcon={<DeleteOutlineRounded />} disabled={busyProduct === item.productId} onClick={() => remove(item.productId,item.variantId)} className="cart-remove-button">Remove</Button></Stack>
        </Box><Typography className="cart-line-total">{formatCurrency(Number(item.lineTotal))}</Typography>
      </Paper>)}</Stack>
      <Paper component="aside" elevation={0} className="order-summary"><Typography component="h2" variant="h6">Order summary</Typography><Stack spacing={1.4} sx={{ mt: 2 }}>
        <Stack component="form" direction="row" spacing={1} onSubmit={applyCoupon}><TextField size="small" fullWidth label="Coupon code" value={couponQuote?.code||couponCode} onChange={event=>{setCouponCode(event.target.value.toUpperCase());setCouponQuote(null);setCouponError('')}} inputProps={{maxLength:40}} disabled={couponBusy}/>{couponQuote?<Button color="inherit" onClick={()=>{setCouponQuote(null);setCouponCode('');setCouponError('')}}>Remove</Button>:<Button variant="outlined" type="submit" disabled={!couponCode.trim()||couponBusy}>{couponBusy?'Checking…':'Apply'}</Button>}</Stack>
        {couponError&&<Alert severity="error" onClose={()=>setCouponError('')}>{couponError}</Alert>}
        {couponQuote&&<Stack direction="row" justifyContent="space-between"><Typography color="success.main">Coupon {couponQuote.code}</Typography><Typography color="success.main">−{formatCurrency(Number(couponQuote.discountAmount))}</Typography></Stack>}
        <Stack direction="row" justifyContent="space-between"><Typography color="text.secondary">Subtotal ({cart.itemCount} items)</Typography><Typography>{formatCurrency(Number(cart.subtotal))}</Typography></Stack>
        <Stack direction="row" justifyContent="space-between"><Typography color="text.secondary">Platform fee</Typography><Typography>{formatCurrency(Number(cart.platformFee))}</Typography></Stack>
        <Stack direction="row" justifyContent="space-between"><Typography color="text.secondary">GST (0.8%)</Typography><Typography>{formatCurrency(Number(couponQuote?.gstAmount??cart.gstAmount))}</Typography></Stack>
        <Box className="summary-divider" /><Stack direction="row" justifyContent="space-between"><Typography fontWeight={700}>Total</Typography><Typography fontWeight={750} color="primary.main">{formatCurrency(Number(couponQuote?.totalAmount??cart.grandTotal))}</Typography></Stack>
        <Button fullWidth variant="contained" size="large" disabled={checkoutBusy || loading} onClick={checkout} className="checkout-button">{checkoutBusy ? 'Preparing secure checkout…' : 'Proceed to checkout'}</Button><Typography variant="caption" color="text.secondary" align="center">Your cart is kept safe until payment is confirmed.</Typography>
      </Stack></Paper></Box>}
  </Container><StoreFooter /></Box>
}

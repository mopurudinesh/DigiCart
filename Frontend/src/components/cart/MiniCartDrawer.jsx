import { useState } from 'react'
import { Alert, Box, Button, CircularProgress, Divider, Drawer, IconButton, Stack, Typography } from '@mui/material'
import AddRounded from '@mui/icons-material/AddRounded'
import CloseRounded from '@mui/icons-material/CloseRounded'
import DeleteOutlineRounded from '@mui/icons-material/DeleteOutlineRounded'
import RemoveRounded from '@mui/icons-material/RemoveRounded'
import { Link as RouterLink } from 'react-router-dom'
import { useCart } from '../../cart/useCart.js'
import { storePaths } from '../../app/storePaths.js'
import { formatCurrency } from '../../utils/currency.js'

export default function MiniCartDrawer({ open, onClose }) {
  const { cart, count, loading, error, refresh, updateItem, removeItem } = useCart()
  const [busyItem, setBusyItem] = useState('')
  const [actionError, setActionError] = useState('')

  function keyFor(item) { return `${item.productId}-${item.variantId ?? 'base'}` }

  async function changeQuantity(item, quantity) {
    const key = keyFor(item)
    setBusyItem(key)
    setActionError('')
    try { await updateItem(item.productId, item.variantId, quantity) }
    catch (err) { setActionError(err.message || 'Could not update your cart.') }
    finally { setBusyItem('') }
  }

  async function remove(item) {
    const key = keyFor(item)
    setBusyItem(key)
    setActionError('')
    try { await removeItem(item.productId, item.variantId) }
    catch (err) { setActionError(err.message || 'Could not remove this product.') }
    finally { setBusyItem('') }
  }

  return (
    <Drawer anchor="right" open={open} onClose={onClose} slotProps={{ paper: { className: 'mini-cart-drawer', role: 'dialog', 'aria-modal': true, 'aria-labelledby': 'mini-cart-title' } }}>
      <Stack className="mini-cart-shell">
        <Stack direction="row" alignItems="center" justifyContent="space-between" className="mini-cart-heading">
          <Box>
            <Typography id="mini-cart-title" component="h2" variant="h6">Your bag</Typography>
            <Typography variant="caption" color="text.secondary">{count} {count === 1 ? 'item' : 'items'}</Typography>
          </Box>
          <IconButton aria-label="Close shopping bag" onClick={onClose}><CloseRounded /></IconButton>
        </Stack>

        {(error || actionError) && <Alert severity="error" className="mini-cart-alert" action={error && !actionError
          ? <Button color="inherit" size="small" onClick={() => refresh().catch(() => {})}>Retry</Button> : undefined}>{actionError || error}</Alert>}

        {loading && !cart.items.length ? (
          <Box className="mini-cart-loading"><CircularProgress size={30} aria-label="Loading your bag" /></Box>
        ) : !cart.items.length ? (
          <Box className="mini-cart-empty">
            <Typography component="h3" variant="h6">Your bag is empty</Typography>
            <Typography color="text.secondary">Find a new everyday favourite in footwear or watches.</Typography>
            <Stack direction="row" spacing={1} justifyContent="center" className="paired-action-buttons">
              <Button component={RouterLink} to={storePaths.shop('Footwear')} variant="contained" onClick={onClose}>Footwear</Button>
              <Button component={RouterLink} to={storePaths.shop('Watches')} variant="outlined" onClick={onClose}>Watches</Button>
            </Stack>
          </Box>
        ) : (
          <>
            <Stack className="mini-cart-items" spacing={1.25}>
              {cart.items.map(item => {
                const key = keyFor(item)
                const busy = busyItem === key
                return <Box key={key} className="mini-cart-item">
                  {item.imageUrl ? <img src={item.imageUrl} alt={item.productName} className="mini-cart-image" /> : <Box className="mini-cart-image mini-cart-no-image">No image</Box>}
                  <Box className="mini-cart-item-copy">
                    <Typography variant="caption" color="text.secondary">{item.categoryName}</Typography>
                    <Typography component="h3" variant="body2" className="mini-cart-product-name">{item.productName}</Typography>
                    {item.variantLabel && <Typography variant="caption" color="text.secondary">{item.variantLabel}</Typography>}
                    <Typography variant="body2" className="mini-cart-price">{formatCurrency(Number(item.unitPrice))}</Typography>
                    <Stack direction="row" alignItems="center" justifyContent="space-between" className="mini-cart-item-actions">
                      <Stack direction="row" alignItems="center" className="mini-cart-quantity">
                        <IconButton size="small" aria-label={`Decrease ${item.productName} quantity`} disabled={busy || item.quantity <= 1} onClick={() => changeQuantity(item, item.quantity - 1)}><RemoveRounded fontSize="small" /></IconButton>
                        <Typography aria-live="polite" variant="body2">{item.quantity}</Typography>
                        <IconButton size="small" aria-label={`Increase ${item.productName} quantity`} disabled={busy || item.quantity >= item.availableStock} onClick={() => changeQuantity(item, item.quantity + 1)}><AddRounded fontSize="small" /></IconButton>
                      </Stack>
                      <IconButton size="small" aria-label={`Remove ${item.productName}`} disabled={busy} onClick={() => remove(item)}><DeleteOutlineRounded fontSize="small" /></IconButton>
                    </Stack>
                  </Box>
                </Box>
              })}
            </Stack>
            <Box className="mini-cart-summary">
              <Stack spacing={1}>
                <Stack direction="row" justifyContent="space-between"><Typography color="text.secondary">Subtotal</Typography><Typography>{formatCurrency(Number(cart.subtotal))}</Typography></Stack>
                <Stack direction="row" justifyContent="space-between"><Typography color="text.secondary">Platform fee</Typography><Typography>{formatCurrency(Number(cart.platformFee))}</Typography></Stack>
                <Stack direction="row" justifyContent="space-between"><Typography color="text.secondary">GST (0.8%)</Typography><Typography>{formatCurrency(Number(cart.gstAmount))}</Typography></Stack>
                <Divider />
                <Stack direction="row" justifyContent="space-between"><Typography fontWeight={700}>Total</Typography><Typography fontWeight={750} color="primary.main">{formatCurrency(Number(cart.grandTotal))}</Typography></Stack>
              </Stack>
              <Button component={RouterLink} to={storePaths.cart} variant="contained" fullWidth className="mini-cart-checkout" onClick={onClose}>View cart &amp; checkout</Button>
              <Button component={RouterLink} to={storePaths.home} fullWidth className="mini-cart-continue" onClick={onClose}>Continue shopping</Button>
            </Box>
          </>
        )}
      </Stack>
    </Drawer>
  )
}

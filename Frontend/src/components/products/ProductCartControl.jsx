import { useEffect, useState } from 'react'
import { Alert, Button, IconButton, Stack, Typography } from '@mui/material'
import AddRounded from '@mui/icons-material/AddRounded'
import RemoveRounded from '@mui/icons-material/RemoveRounded'
import { useLocation, useNavigate } from 'react-router-dom'
import { useAuth } from '../../auth/useAuth.js'
import { useCart } from '../../cart/useCart.js'
import { storePaths } from '../../app/storePaths.js'

export default function ProductCartControl({ product, fullWidth = true, selectBeforeAdd = false, variantReady = true }) {
  const [busy, setBusy] = useState(false)
  const [error, setError] = useState('')
  const [pendingQuantity, setPendingQuantity] = useState(1)
  const [addedMessage, setAddedMessage] = useState('')
  const { user, loading: authLoading, refresh: refreshAuth } = useAuth()
  const { addItem, updateItem, cart, loading: cartLoading } = useCart()
  const navigate = useNavigate()
  const location = useLocation()
  const item = cart.items.find((entry) => entry.productId === product.id && (entry.variantId ?? null) === (product.variantId ?? null))
  const quantity = item?.quantity ?? 0
  const disabled = busy || cartLoading

  useEffect(() => { setPendingQuantity(1); setAddedMessage(''); setError('') }, [product.id, product.variantId])

  function requireSignIn() { navigate(storePaths.login, { state: { from: location.pathname } }) }
  async function changeQuantity(nextQuantity) {
    if (!user) { requireSignIn(); return }
    setBusy(true); setError('')
    try {
      if (quantity === 0 && nextQuantity === 1) await addItem(product.id,product.variantId ?? null)
      else if (product.variantId == null) await updateItem(product.id,nextQuantity)
      else await updateItem(product.id,product.variantId,nextQuantity)
    } catch (err) {
      if (err.status === 401) { await refreshAuth(); requireSignIn(); return }
      setError(err.message || 'Could not update your cart.')
    } finally { setBusy(false) }
  }

  async function addSelectedQuantity() {
    if (!variantReady) { setError('Choose every available option before adding this item.'); return }
    if (!user) { requireSignIn(); return }
    setBusy(true); setError('')
    try {
      await addItem(product.id, product.variantId ?? null, pendingQuantity)
      setAddedMessage(`${pendingQuantity} ${pendingQuantity === 1 ? 'item' : 'items'} added to your cart.`)
    }
    catch (err) {
      if (err.status === 401) { await refreshAuth(); requireSignIn(); return }
      setError(err.message || 'Could not update your cart.')
    } finally { setBusy(false) }
  }

  if (!selectBeforeAdd && (product.hasVariants || product.variants?.length) && !product.variantId) return <Button fullWidth={fullWidth} variant="outlined" disabled={!product.stockAvailable} onClick={()=>navigate(storePaths.product(product.id))}>Choose options</Button>
  if (selectBeforeAdd) return <Stack spacing={.9} className="product-cart-control">
    <Stack direction="row" spacing={1} className="product-detail-add-control">
      <Stack direction="row" alignItems="center" className="product-quantity-control" aria-label={`${product.name} quantity selection`}>
        <IconButton size="small" disabled={disabled || pendingQuantity <= 1} onClick={() => { setAddedMessage(''); setPendingQuantity(value => Math.max(1, value - 1)) }} aria-label="Decrease quantity"><RemoveRounded /></IconButton>
        <Typography aria-live="polite" className="product-quantity-value">{pendingQuantity}</Typography>
        <IconButton size="small" disabled={disabled || pendingQuantity >= Math.min(100, product.stock || 0)} onClick={() => { setAddedMessage(''); setPendingQuantity(value => Math.min(100, product.stock || 0, value + 1)) }} aria-label="Increase quantity"><AddRounded /></IconButton>
      </Stack>
      <Button fullWidth={fullWidth} variant="contained" disabled={!product.stockAvailable || disabled || authLoading || !variantReady} onClick={addSelectedQuantity} aria-label={`${user ? 'Add' : 'Sign in to add'} ${product.name} to cart`}>
        {!product.stockAvailable ? 'Out of stock' : authLoading ? 'Checking account…' : busy ? 'Adding…' : user ? 'Add to cart' : 'Sign in to add'}
      </Button>
    </Stack>
    {quantity > 0 && <Typography variant="caption" color="text.secondary">{quantity} of this option already in your cart.</Typography>}
    {addedMessage && <Alert severity="success" className="cart-card-message">{addedMessage}</Alert>}
    {error && <Alert severity="error" className="cart-card-message">{error}</Alert>}
  </Stack>
  return <Stack spacing={.75} className="product-cart-control">
    {quantity > 0 ? <Stack direction="row" alignItems="center" justifyContent="center" className="product-quantity-control" aria-label={`${product.name} quantity controls`}>
      <IconButton size="small" disabled={disabled} onClick={() => changeQuantity(quantity - 1)} aria-label={`Decrease ${product.name} quantity`}><RemoveRounded /></IconButton>
      <Typography aria-live="polite" className="product-quantity-value">{quantity}</Typography>
      <IconButton size="small" disabled={disabled || quantity >= (item?.availableStock ?? 0)} onClick={() => changeQuantity(quantity + 1)} aria-label={`Increase ${product.name} quantity`}><AddRounded /></IconButton>
    </Stack> : <Button fullWidth={fullWidth} variant="outlined" disabled={!product.stockAvailable || disabled || authLoading} onClick={() => changeQuantity(1)} aria-label={`${user ? 'Add' : 'Sign in to add'} ${product.name} to cart`}>
      {!product.stockAvailable ? 'Out of stock' : authLoading ? 'Checking account…' : busy ? 'Updating…' : user ? 'Add to cart' : 'Sign in to add'}
    </Button>}
    {error && <Alert severity="error" className="cart-card-message">{error}</Alert>}
  </Stack>
}

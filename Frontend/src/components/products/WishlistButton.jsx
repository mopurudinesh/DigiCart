import { useState } from 'react'
import { IconButton, Tooltip } from '@mui/material'
import FavoriteBorderRounded from '@mui/icons-material/FavoriteBorderRounded'
import FavoriteRounded from '@mui/icons-material/FavoriteRounded'
import { useLocation, useNavigate } from 'react-router-dom'
import { useAuth } from '../../auth/useAuth.js'
import { useWishlist } from '../../account/useWishlist.js'
import { storePaths } from '../../app/storePaths.js'

export default function WishlistButton({ product, size = 'medium', inline = false }) {
  const { user, loading: authLoading } = useAuth()
  const wishlist = useWishlist()
  const navigate = useNavigate()
  const location = useLocation()
  const [busy, setBusy] = useState(false)
  const [error, setError] = useState(false)
  if (!wishlist) return null
  const saved = wishlist.has(product.id)
  const label = saved ? `Remove ${product.name} from wishlist` : `Add ${product.name} to wishlist`
  async function toggle(event) {
    event.preventDefault()
    event.stopPropagation()
    if (!user) { navigate(storePaths.login, { state: { from: location.pathname } }); return }
    setBusy(true); setError(false)
    try { if (saved) await wishlist.remove(product.id); else await wishlist.add(product.id) }
    catch { setError(true) }
    finally { setBusy(false) }
  }
  return <Tooltip title={error ? 'Could not update wishlist. Try again.' : authLoading ? 'Checking account' : label}>
    <span className={`product-wishlist-wrap${inline ? ' product-wishlist-inline' : ''}`}><IconButton className={`product-wishlist-button${saved ? ' is-saved' : ''}`} size={size} aria-label={label} aria-pressed={saved} disabled={busy || authLoading || wishlist.loading} onClick={toggle}>
      {saved ? <FavoriteRounded /> : <FavoriteBorderRounded />}
    </IconButton></span>
  </Tooltip>
}

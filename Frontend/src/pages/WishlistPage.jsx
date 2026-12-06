import { useEffect, useState } from 'react'
import { Alert, Box, Button, CircularProgress, Container, Paper, Stack, Typography } from '@mui/material'
import ArrowBackRounded from '@mui/icons-material/ArrowBackRounded'
import FavoriteBorderRounded from '@mui/icons-material/FavoriteBorderRounded'
import { Link as RouterLink } from 'react-router-dom'
import { accountApi } from '../api/accountApi.js'
import { usePageMetadata } from '../hooks/usePageMetadata.js'
import { storePaths } from '../app/storePaths.js'
import { useWishlist } from '../account/useWishlist.js'
import StoreHeader from '../components/layout/StoreHeader.jsx'
import StoreFooter from '../components/layout/StoreFooter.jsx'
import ProductCard from '../components/products/ProductCard.jsx'

export default function WishlistPage() {
  usePageMetadata('Your wishlist | DigiCart', 'View products saved in your DigiCart wishlist.', { noIndex: true })
  const wishlist = useWishlist()
  const [products, setProducts] = useState([])
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')
  useEffect(() => {
    let active = true
    accountApi.wishlist().then(items => { if (active) setProducts(items) })
      .catch(err => { if (active) setError(err.message || 'Your wishlist could not be loaded.') })
      .finally(() => { if (active) setLoading(false) })
    return () => { active = false }
  }, [])

  async function remove(product) {
    setError('')
    try { await wishlist.remove(product.id); setProducts(current => current.filter(item => item.id !== product.id)) }
    catch (err) { setError(err.message || 'This item could not be removed.') }
  }

  return <Box className="page-shell"><StoreHeader /><Container maxWidth="lg" className="account-subpage-content">
    <Button component={RouterLink} to={storePaths.account} startIcon={<ArrowBackRounded />}>My account</Button>
    <Stack direction="row" alignItems="center" justifyContent="space-between" className="account-subpage-heading">
      <Box><Typography className="account-eyebrow">YOUR DIGICART</Typography><Typography component="h1" variant="h4">Wishlist</Typography><Typography color="text.secondary">Your saved footwear and watches.</Typography></Box>
      <Typography color="text.secondary">{products.length} {products.length === 1 ? 'item' : 'items'}</Typography>
    </Stack>
    {error && <Alert severity="error" sx={{ mb: 2 }}>{error}</Alert>}
    {loading && <Box className="catalog-loading"><CircularProgress aria-label="Loading wishlist" /></Box>}
    {!loading && !error && products.length === 0 && <Paper elevation={0} className="account-feature-empty">
      <FavoriteBorderRounded /> <Typography component="h2" variant="h5">Save pieces for later</Typography>
      <Typography color="text.secondary">Tap the heart on a product to add it to this list.</Typography>
      <Stack direction="row" spacing={1} className="paired-action-buttons"><Button component={RouterLink} to={storePaths.shop('Footwear')} variant="contained">Shop footwear</Button><Button component={RouterLink} to={storePaths.shop('Watches')} variant="outlined">Shop watches</Button></Stack>
    </Paper>}
    {!loading && products.length > 0 && <Box className="product-grid">{products.map(product => <Box key={product.id} className="wishlist-card-wrap"><ProductCard product={product} /><Button color="inherit" size="small" onClick={() => remove(product)} className="wishlist-remove">Remove from wishlist</Button></Box>)}</Box>}
  </Container><StoreFooter /></Box>
}

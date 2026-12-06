import { useEffect, useRef, useState } from 'react'
import { Link as RouterLink, NavLink, useNavigate, useSearchParams } from 'react-router-dom'
import {
  Avatar, Badge, Box, Button, Container, IconButton, Link, Menu, MenuItem, Paper, Stack, TextField, Tooltip, Typography,
} from '@mui/material'
import Alert from '@mui/material/Alert'
import Snackbar from '@mui/material/Snackbar'
import AccountCircleOutlinedIcon from '@mui/icons-material/AccountCircleOutlined'
import ShoppingCartOutlinedIcon from '@mui/icons-material/ShoppingCartOutlined'
import SearchRounded from '@mui/icons-material/SearchRounded'
import CameraAltOutlined from '@mui/icons-material/CameraAltOutlined'
import MiniCartDrawer from '../cart/MiniCartDrawer.jsx'
import { catalogApi } from '../../api/catalogApi.js'
import { useAuth } from '../../auth/useAuth.js'
import { useCart } from '../../cart/useCart.js'
import { storePaths } from '../../app/storePaths.js'

const RECENT_SEARCHES_KEY = 'digicart.recentSearches'

function readRecentSearches() {
  try {
    const parsed = JSON.parse(window.localStorage.getItem(RECENT_SEARCHES_KEY) || '[]')
    return Array.isArray(parsed) ? parsed.filter(item => typeof item === 'string').slice(0, 5) : []
  } catch { return [] }
}

export default function StoreHeader() {
  const { user, logout } = useAuth()
  const { count } = useCart()
  const navigate = useNavigate()
  const [searchParams] = useSearchParams()
  const [profileAnchor, setProfileAnchor] = useState(null)
  const [cartOpen, setCartOpen] = useState(false)
  const [searchText, setSearchText] = useState(searchParams.get('q') || '')
  const [recentSearches, setRecentSearches] = useState(readRecentSearches)
  const [photoError, setPhotoError] = useState('')
  const [suggestions, setSuggestions] = useState({ query: '', items: [] })
  const [searchOpen, setSearchOpen] = useState(false)
  const photoInput = useRef(null)

  useEffect(() => {
    const query = searchText.trim()
    if (query.length < 2) return undefined
    let alive = true
    const timer = window.setTimeout(() => {
      catalogApi.getProducts({ q: query, size: 5 })
        .then(result => { if (alive) setSuggestions({ query, items: result.items || [] }) })
        .catch(() => { if (alive) setSuggestions({ query, items: [] }) })
    }, 220)
    return () => { alive = false; window.clearTimeout(timer) }
  }, [searchText])

  async function signOut() {
    setProfileAnchor(null)
    try {
      await logout()
      navigate(storePaths.home, { replace: true })
    } catch { }
  }

  const displayName = user ? `${user.firstName} ${user.lastName}`.trim() : ''
  function saveRecentSearch(query) {
    const next = [query, ...recentSearches.filter(item => item.toLowerCase() !== query.toLowerCase())].slice(0, 5)
    setRecentSearches(next)
    try { window.localStorage.setItem(RECENT_SEARCHES_KEY, JSON.stringify(next)) } catch { }
  }
  function search(event) {
    event.preventDefault()
    const query = searchText.trim()
    setSearchOpen(false)
    if (query) { saveRecentSearch(query); navigate(storePaths.search(query)) }
  }
  function choosePhoto(event) {
    const file = event.target.files?.[0]
    if (file) {
      if (!['image/jpeg', 'image/png'].includes(file.type)) {
        setPhotoError('Choose a JPG or PNG product photo.')
      } else if (file.size > 5 * 1024 * 1024) {
        setPhotoError('Choose an image smaller than 5 MB.')
      } else {
        navigate(`${storePaths.searchPage}?mode=photo`, { state: { photoFile: file, photoPreview: URL.createObjectURL(file) } })
      }
    }
    event.target.value = ''
  }

  return (
    <Box component="header" className="site-header">
      <Box className="store-announcement" role="note">Footwear &amp; watches, thoughtfully chosen for every day.</Box>
      <Container maxWidth="lg" className="header-inner">
        <Link component={RouterLink} to={storePaths.home} underline="none" className="store-brand" aria-label="DigiCart home">
          <span className="store-brand-mark" aria-hidden="true">D</span>
          <Typography component="span" variant="h6" className="brand-name">DigiCart</Typography>
        </Link>

        <Box component="form" className="header-search-wrap" onSubmit={search} onBlur={event => { if (!event.currentTarget.contains(event.relatedTarget)) window.setTimeout(() => setSearchOpen(false), 120) }} role="search">
          <Box className="header-search">
          <SearchRounded className="header-search-icon" />
          <TextField value={searchText} onFocus={() => setSearchOpen(true)} onChange={event => { setSearchText(event.target.value); setSearchOpen(true) }} placeholder="Search footwear, watches and more" size="small" inputProps={{ 'aria-label': 'Search products', autoComplete: 'off' }} />
          <input ref={photoInput} className="photo-search-input" type="file" accept="image/*" onChange={choosePhoto} aria-label="Choose a product photo" />
          <Tooltip title="Search by photo">
            <IconButton type="button" aria-label="Search by photo" onClick={() => photoInput.current?.click()}>
              <CameraAltOutlined />
            </IconButton>
          </Tooltip>
          <IconButton type="submit" aria-label="Submit product search"><SearchRounded /></IconButton>
          </Box>
          {searchOpen && searchText.trim().length >= 2 && suggestions.query === searchText.trim() && <Paper className="search-suggestions" role="listbox" elevation={6}>
            {suggestions.items.map(product => <Box key={product.id} component={RouterLink} to={storePaths.product(product.id)} onClick={() => setSearchOpen(false)} className="search-suggestion" role="option">
              {product.imageUrls?.[0] && <img className="search-suggestion-image" src={product.imageUrls[0]} alt="" />}
              <Box className="search-suggestion-copy"><Typography variant="body2" noWrap>{product.name}</Typography><Typography variant="caption" color="text.secondary">{product.categoryName || 'DigiCart collection'}</Typography></Box>
            </Box>)}
            {suggestions.items.length === 0 && <Box className="search-suggestion search-suggestion-empty" role="option" aria-disabled="true">No matching products</Box>}
            <Box component={RouterLink} to={storePaths.search(searchText.trim())} onClick={() => setSearchOpen(false)} className="search-suggestion search-all-results" role="option">See all results for “{searchText.trim()}”</Box>
          </Paper>}
          {searchOpen && searchText.trim().length < 2 && <Paper className="search-suggestions search-quick-panel" elevation={6}>
            <Stack direction="row" alignItems="center" justifyContent="space-between" className="search-quick-heading">
              <Typography variant="overline">{recentSearches.length ? 'Recent searches' : 'Browse DigiCart'}</Typography>
              {recentSearches.length > 0 && <Button size="small" onMouseDown={event => event.preventDefault()} onClick={() => { setRecentSearches([]); try { window.localStorage.removeItem(RECENT_SEARCHES_KEY) } catch { } }}>Clear</Button>}
            </Stack>
            {recentSearches.length > 0 ? recentSearches.map(item => <Box key={item} component={RouterLink} to={storePaths.search(item)} className="search-quick-link" role="option" onMouseDown={event => event.preventDefault()} onClick={() => { setSearchText(item); setSearchOpen(false) }}>
              <SearchRounded fontSize="small" /><span>{item}</span>
            </Box>) : <Stack direction="row" spacing={1} className="search-quick-departments">
              <Button component={RouterLink} to={storePaths.shop('Footwear')} size="small" variant="outlined" onMouseDown={event => event.preventDefault()} onClick={() => setSearchOpen(false)}>Footwear</Button>
              <Button component={RouterLink} to={storePaths.shop('Watches')} size="small" variant="outlined" onMouseDown={event => event.preventDefault()} onClick={() => setSearchOpen(false)}>Watches</Button>
            </Stack>}
          </Paper>}
        </Box>
        <Snackbar open={Boolean(photoError)} autoHideDuration={4500} onClose={() => setPhotoError('')} anchorOrigin={{ vertical: 'top', horizontal: 'center' }}>
          <Alert severity="warning" variant="filled" onClose={() => setPhotoError('')}>{photoError}</Alert>
        </Snackbar>
        <Stack direction="row" spacing={{ xs: 0.5, sm: 1.5 }} alignItems="center">
          {user ? (
            <>
              <Tooltip title="View your cart">
                <IconButton aria-label={`Open shopping bag, ${count} items`} aria-haspopup="dialog" aria-expanded={cartOpen} onClick={() => setCartOpen(true)} className="header-icon">
                  <Badge badgeContent={count} max={99} color="primary"><ShoppingCartOutlinedIcon /></Badge>
                </IconButton>
              </Tooltip>
              <Button
                aria-label={`Open profile menu for ${displayName}`}
                aria-controls={profileAnchor ? 'customer-profile-menu' : undefined}
                aria-haspopup="true"
                aria-expanded={profileAnchor ? 'true' : undefined}
                onClick={(event) => setProfileAnchor(event.currentTarget)}
                startIcon={<Avatar className="profile-avatar">{user.firstName?.[0]?.toUpperCase() || <AccountCircleOutlinedIcon />}</Avatar>}
                className="profile-button"
              >
                <Box component="span" className="profile-name">{displayName || 'My account'}</Box>
              </Button>
              <Menu
                id="customer-profile-menu"
                anchorEl={profileAnchor}
                open={Boolean(profileAnchor)}
                onClose={() => setProfileAnchor(null)}
                anchorOrigin={{ vertical: 'bottom', horizontal: 'right' }}
                transformOrigin={{ vertical: 'top', horizontal: 'right' }}
              >
                <MenuItem component={RouterLink} to={storePaths.account} onClick={() => setProfileAnchor(null)}>My account</MenuItem>
                <MenuItem component={RouterLink} to={storePaths.orders} onClick={() => setProfileAnchor(null)}>My orders</MenuItem>
                <MenuItem component={RouterLink} to={storePaths.wishlist} onClick={() => setProfileAnchor(null)}>Wishlist</MenuItem>
                <MenuItem component={RouterLink} to={storePaths.addresses} onClick={() => setProfileAnchor(null)}>Saved addresses</MenuItem>
                <MenuItem onClick={signOut}>Sign out</MenuItem>
              </Menu>
            </>
          ) : (
            <>
              <Button component={RouterLink} to={storePaths.login} color="inherit">Sign in</Button>
              <Button component={RouterLink} to={storePaths.register} variant="contained" size="small">Create account</Button>
            </>
          )}
        </Stack>
      </Container>
      <Box component="nav" className="store-category-nav" aria-label="Shop collections"><Container maxWidth="lg">
        <Stack direction="row" spacing={3}>
          <Link component={NavLink} to={storePaths.home} end underline="none">Home</Link>
          <Link component={NavLink} to={storePaths.shop('Footwear')} underline="none">Footwear</Link>
          <Link component={NavLink} to={storePaths.shop('Watches')} underline="none">Watches</Link>
          <Link component={NavLink} to={storePaths.newArrivals} underline="none">New arrivals</Link>
          <Link component={NavLink} to={storePaths.bestSellers} underline="none">Best sellers</Link>
          <Link component={NavLink} to={storePaths.offers} underline="none">Offers</Link>
        </Stack>
      </Container></Box>
      <MiniCartDrawer open={cartOpen} onClose={() => setCartOpen(false)} />
    </Box>
  )
}

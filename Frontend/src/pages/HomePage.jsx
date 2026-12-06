import { useEffect, useMemo, useState } from 'react'
import { Alert, Box, Button, CircularProgress, Container, Paper, Stack, Typography } from '@mui/material'
import ArrowBackIosNewRounded from '@mui/icons-material/ArrowBackIosNewRounded'
import ArrowForwardIosRounded from '@mui/icons-material/ArrowForwardIosRounded'
import BrokenImageOutlinedIcon from '@mui/icons-material/BrokenImageOutlined'
import { Link as RouterLink } from 'react-router-dom'
import { catalogApi } from '../api/catalogApi.js'
import { useAuth } from '../auth/useAuth.js'
import StoreHeader from '../components/layout/StoreHeader.jsx'
import StoreFooter from '../components/layout/StoreFooter.jsx'
import ProductCard from '../components/products/ProductCard.jsx'
import { storePaths } from '../app/storePaths.js'
import { usePageMetadata } from '../hooks/usePageMetadata.js'

const promos = [
  { title: 'Step into something better', text: 'Fresh sneakers for every day.', image: 'photo-1542291026-7eec264c27ff', tag: 'NEW SEASON · FOOTWEAR' },
  { title: 'Time, well chosen', text: 'Find a watch that fits your every day.', image: 'photo-1523275335684-37898b6baf30', tag: 'THE WATCH EDIT' },
  { title: 'Make every occasion count', text: 'Polished styles for the moments that matter.', image: 'photo-1614252235316-8c857d38b5f4', tag: 'FOOTWEAR · CLASSICS' },
  { title: 'A smarter way to stay on time', text: 'Explore modern watches and smartwatches.', image: 'photo-1524805444758-089113d48a6d', tag: 'WATCHES · NEW ARRIVALS' },
  { title: 'Made for the way you move', text: 'Discover dependable favourites and new finds.', image: 'photo-1608256246200-53e635b5b65f', tag: 'BUILT FOR EVERY DAY' },
]
const categoryArt = {
  Sneakers: 'photo-1542291026-7eec264c27ff', Boots: 'photo-1608256246200-53e635b5b65f', Loafers: 'photo-1614252235316-8c857d38b5f4',
  'Formal Shoes': 'photo-1614252235316-8c857d38b5f4', Sandals: 'photo-1603487742131-4160ec999306', 'Ethnic Footwear': 'photo-1608231387042-66d1773070a5',
  'Clogs & Slides': 'photo-1600185365483-26d7a4cc7519', 'Premium Studio': 'photo-1523275335684-37898b6baf30', Smartwatches: 'photo-1524805444758-089113d48a6d',
  Classics: 'photo-1524592094714-0f0654e20314', 'Value Picks': 'photo-1523170335258-f5ed11844a49', Exclusives: 'photo-1524592094714-0f0654e20314',
  'New Launches': 'photo-1524805444758-089113d48a6d',
}
const imageUrl = (id, width = 480) => `https://images.unsplash.com/${id}?auto=format&fit=crop&w=${width}&q=82`

function PromoCarousel() {
  const [index, setIndex] = useState(0)
  const [paused, setPaused] = useState(false)
  useEffect(() => {
    if (paused || window.matchMedia('(prefers-reduced-motion: reduce)').matches) return undefined
    const timer = window.setInterval(() => setIndex((current) => (current + 1) % promos.length), 5500)
    return () => window.clearInterval(timer)
  }, [paused])
  const promo = promos[index]
  const move = (delta) => setIndex((current) => (current + delta + promos.length) % promos.length)
  return <Box component="section" className="promo-carousel" aria-label="Featured promotions" onMouseEnter={() => setPaused(true)} onMouseLeave={() => setPaused(false)} onFocus={() => setPaused(true)} onBlur={(event) => { if (!event.currentTarget.contains(event.relatedTarget)) setPaused(false) }}>
    <img className="promo-image" src={imageUrl(promo.image, 1800)} alt="" />
    <Box className="promo-shade" />
    <Box className="promo-copy" aria-live="polite"><Typography className="promo-tag">{promo.tag}</Typography><Typography component="h1" className="promo-title">{promo.title}</Typography><Typography className="promo-text">{promo.text}</Typography><Button href="#shop-departments" variant="contained" className="promo-cta">Explore collections</Button></Box>
    <Button className="promo-arrow promo-prev" aria-label="Previous promotion" onClick={() => move(-1)}><ArrowBackIosNewRounded /></Button><Button className="promo-arrow promo-next" aria-label="Next promotion" onClick={() => move(1)}><ArrowForwardIosRounded /></Button>
    <Stack direction="row" className="promo-dots" role="group" aria-label="Choose a promotion">{promos.map((item, dot) => <button key={item.title} type="button" className={`promo-dot${index === dot ? ' active' : ''}`} aria-label={`Go to slide ${dot + 1}`} aria-pressed={index === dot} onClick={() => setIndex(dot)} />)}</Stack>
  </Box>
}

function CategoryItem({ category }) {
  const src = categoryArt[category.name]
  return <Box component={RouterLink} to={storePaths.shop(category.name)} className="category-round-item" aria-label={`Browse ${category.name}`}>
    <span className="category-round-image">{src ? <img src={imageUrl(src, 240)} alt="" loading="lazy" /> : <BrokenImageOutlinedIcon />}</span><span className="category-round-label">{category.name}</span>
  </Box>
}

export default function HomePage() {
  usePageMetadata("DigiCart | Men's Footwear & Watches", "Shop men's footwear and watches at DigiCart. Discover new arrivals, customer favourites and genuine offers.")
  const { user } = useAuth()
  const [categories, setCategories] = useState([])
  const [featuredProducts, setFeaturedProducts] = useState({ Footwear: [], Watches: [], 'New Arrivals': [], 'Best Sellers': [] })
  const [brandNames, setBrandNames] = useState([])
  const [activeDepartment, setActiveDepartment] = useState(null)
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')
  useEffect(() => {
    let alive = true
    catalogApi.getCategories().then((result) => { if (alive) setCategories(result) }).catch((err) => { if (alive) setError(err.message || 'Could not load collections.') }).finally(() => { if (alive) setLoading(false) })
    return () => { alive = false }
  }, [])
  useEffect(() => {
    let alive = true
    Promise.all(['Footwear', 'Watches'].map(async (department) => {
      try {
        const result = await catalogApi.getProducts({ category: department, size: 4, sort: 'newest' })
        return [department, result.items || []]
      } catch { return [department, []] }
    }).concat([
      catalogApi.getProducts({ size: 4, sort: 'newest' })
        .then(result => ['New Arrivals', result.items || []])
        .catch(() => ['New Arrivals', []]),
    ])).then((entries) => { if (alive) setFeaturedProducts(Object.fromEntries(entries)) })
    return () => { alive = false }
  }, [])
  useEffect(() => {
    let alive = true
    catalogApi.getBestSellers(4).then(items => { if (alive) setFeaturedProducts(current => ({ ...current, 'Best Sellers': items || [] })) }).catch(() => {})
    return () => { alive = false }
  }, [])
  useEffect(() => {
    let alive = true
    catalogApi.getProducts({ offers: true, size: 4, sort: 'newest' }).then(result => { if (alive) setFeaturedProducts(current => ({ ...current, 'Exclusive Offers': result.items || [] })) }).catch(() => {})
    return () => { alive = false }
  }, [])
  useEffect(() => {
    let alive = true
    catalogApi.getProducts({ size: 48 }).then(result => {
      if (alive) setBrandNames([...new Set((result.items || []).map(product => product.brand?.trim()).filter(Boolean))].sort((a, b) => a.localeCompare(b)))
    }).catch(() => {})
    return () => { alive = false }
  }, [])
  const departments = useMemo(() => categories.filter((item) => ['Footwear', 'Watches'].includes(item.name)), [categories])
  return <Box className="page-shell"><StoreHeader /><Container maxWidth="lg" className="store-content niche-store">
    <PromoCarousel />
    <Box id="shop-departments" className="department-picker"><Typography variant="overline" className="eyebrow">Find your next favourite</Typography><Typography component="h2" className="department-picker-title">Shop by collection</Typography>
      <Stack direction="row" className="department-toggle-row" role="group" aria-label="Choose a collection">{['Footwear', 'Watches'].map((name) => <Button key={name} variant={activeDepartment === name ? 'contained' : 'outlined'} aria-pressed={activeDepartment === name} className="department-toggle" onClick={() => setActiveDepartment((current) => current === name ? null : name)}>{name}<span>Explore {name.toLowerCase()} styles</span></Button>)}</Stack>
    </Box>
    {loading && <Box className="catalog-loading"><CircularProgress aria-label="Loading collections" /></Box>}
    {error && <Alert severity="error" action={<Button color="inherit" onClick={() => window.location.reload()}>Try again</Button>}>{error}</Alert>}
    {activeDepartment && <Paper component="section" elevation={0} className="department-panel"><Stack direction="row" alignItems="center" justifyContent="space-between" className="department-heading"><Box><Typography variant="overline" className="eyebrow">Browse collection</Typography><Typography component="h2" variant="h5">{activeDepartment}</Typography></Box><Button component={RouterLink} to={storePaths.shop(activeDepartment)} className="view-all-button">View all {activeDepartment}</Button></Stack>
      {departments.find((item) => item.name === activeDepartment)?.children?.length ? <Stack direction="row" spacing={2} className="category-round-row">{departments.find((item) => item.name === activeDepartment).children.map((category) => <CategoryItem key={category.id} category={category} />)}</Stack> : !loading && !error ? <Typography color="text.secondary">No categories are available yet.</Typography> : null}
    </Paper>}
    <Box className="home-product-shelves">
      {['Footwear', 'Watches', 'Best Sellers', 'New Arrivals', 'Exclusive Offers'].map((department) => {
        const products = featuredProducts[department]
        return products?.length > 0 && <Box component="section" key={department} className="home-product-shelf" aria-label={`${department} picks`}>
        <Stack direction="row" alignItems="center" justifyContent="space-between" className="home-shelf-heading">
          <Box><Typography className="eyebrow" variant="overline">{department === 'New Arrivals' ? 'Just added' : 'The DigiCart edit'}</Typography><Typography component="h2" variant="h5">{department === 'New Arrivals' ? department : `${department} picks`}</Typography></Box>
          <Button component={RouterLink} to={department === 'New Arrivals' ? storePaths.newArrivals : department === 'Best Sellers' ? storePaths.bestSellers : storePaths.shop(department)} className="view-all-button">{department === 'New Arrivals' || department === 'Best Sellers' ? 'View all' : 'Explore all'}</Button>
        </Stack>
        <Box className="product-grid">{products.map((product) => <ProductCard key={product.id} product={product} />)}</Box>
      </Box>})}
    </Box>
    {brandNames.length > 1 && <Box component="section" className="home-product-shelf" aria-label="Featured brands"><Typography className="eyebrow" variant="overline">The labels we carry</Typography><Typography component="h2" variant="h5" sx={{ mb: 2 }}>Shop by brand</Typography><Stack direction="row" flexWrap="wrap" gap={1}>{brandNames.map(brand => <Button key={brand} component={RouterLink} to={storePaths.brand(brand)} variant="outlined">{brand}</Button>)}</Stack></Box>}
    {!user && <Paper elevation={0} className="browse-signin"><Typography variant="h6">Your new everyday favourites are here</Typography><Typography color="text.secondary" sx={{ my: 1 }}>Sign in or create an account to get started with DigiCart.</Typography><Stack direction="row" spacing={1}><Button component={RouterLink} to={storePaths.login} variant="contained">Sign in</Button><Button component={RouterLink} to={storePaths.register} variant="outlined">Create account</Button></Stack></Paper>}
  </Container><StoreFooter /></Box>
}

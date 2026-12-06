import { useEffect, useMemo, useRef, useState } from 'react'
import { useNavigate, useParams } from 'react-router-dom'
import { Alert, Box, Button, CircularProgress, Container, Drawer, IconButton, MenuItem, Pagination, Paper, Stack, TextField, Typography } from '@mui/material'
import TuneRounded from '@mui/icons-material/TuneRounded'
import CloseRounded from '@mui/icons-material/CloseRounded'
import { catalogApi } from '../api/catalogApi.js'
import StoreHeader from '../components/layout/StoreHeader.jsx'
import StoreFooter from '../components/layout/StoreFooter.jsx'
import ProductCard from '../components/products/ProductCard.jsx'
import CatalogFilterContents from '../components/products/CatalogFilterContents.jsx'
import { storePaths } from '../app/storePaths.js'
import { usePageMetadata } from '../hooks/usePageMetadata.js'

const pageSize = 12
export default function CategoryPage() {
  const { categoryName = '' } = useParams()
  const selectedCategory = decodeURIComponent(categoryName)
  usePageMetadata(`${selectedCategory} for Men | DigiCart`, `Shop men's ${selectedCategory.toLowerCase()} at DigiCart. Compare styles, prices, sizes and availability.`)
  const navigate = useNavigate()
  const [categories, setCategories] = useState([])
  const [catalog, setCatalog] = useState({ items: [], page: 0, totalPages: 0, totalElements: 0 })
  const [sort, setSort] = useState('newest')
  const [minPrice, setMinPrice] = useState('')
  const [maxPrice, setMaxPrice] = useState('')
  const [appliedPrices, setAppliedPrices] = useState({ min: '', max: '' })
  const [inStock, setInStock] = useState(false)
  const [brand, setBrand] = useState('')
  const [offers, setOffers] = useState(false)
  const [minRating, setMinRating] = useState('')
  const [minDiscount, setMinDiscount] = useState('')
  const [optionName, setOptionName] = useState('')
  const [optionValue, setOptionValue] = useState('')
  const [attributeFacets, setAttributeFacets] = useState([])
  const [attributeKey, setAttributeKey] = useState('')
  const [attributeValue, setAttributeValue] = useState('')
  const [page, setPage] = useState(0)
  const [requestKey, setRequestKey] = useState(0)
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')
  const [mobileFiltersOpen, setMobileFiltersOpen] = useState(false)
  const initialPriceEffect = useRef(true)

  useEffect(() => { catalogApi.getCategories().then(setCategories).catch(() => {}) }, [])
  useEffect(() => { let alive=true; catalogApi.getAttributeFacets(selectedCategory).then(result=>{if(alive)setAttributeFacets(result||[])}).catch(()=>{if(alive)setAttributeFacets([])}); return ()=>{alive=false} }, [selectedCategory])
  useEffect(() => {
    if (initialPriceEffect.current) { initialPriceEffect.current = false; return undefined }
    const timer = window.setTimeout(() => {
      setAppliedPrices({ min: minPrice, max: maxPrice })
      setLoading(true); setError(''); setPage(0)
    }, 350)
    return () => window.clearTimeout(timer)
  }, [minPrice, maxPrice])
  useEffect(() => {
    let alive = true
    catalogApi.getProducts({ category: selectedCategory, page, size: pageSize, sort, minPrice: appliedPrices.min, maxPrice: appliedPrices.max, inStock, brand, offers, minRating, minDiscount, optionName, optionValue, attributeKey, attributeValue })
      .then(result => { if (alive) setCatalog(result) })
      .catch(err => { if (alive) setError(err.message || 'Could not load these products.') })
      .finally(() => { if (alive) setLoading(false) })
    return () => { alive = false }
  }, [selectedCategory, page, sort, appliedPrices, inStock, brand, offers, minRating, minDiscount, optionName, optionValue, attributeKey, attributeValue, requestKey])

  const allCategories = useMemo(() => categories.flatMap(root => [root, ...(root.children || [])]), [categories])
  const currentCategory = allCategories.find(item => item.name.toLowerCase() === selectedCategory.toLowerCase())
  const title = currentCategory?.name || selectedCategory
  const productOptions = useMemo(() => {
    const all = new Map()
    for (const product of catalog.items) for (const [key, values] of Object.entries(product.variantOptions || {})) {
      if (!all.has(key)) all.set(key, new Set())
      values.forEach(value => all.get(key).add(value))
    }
    return [...all].map(([key, values]) => [key, [...values].sort()])
  }, [catalog.items])

  function changeCategory(name) {
    setLoading(true); setError(''); setPage(0); setMobileFiltersOpen(false)
    setMinPrice(''); setMaxPrice(''); setAppliedPrices({ min: '', max: '' }); setBrand(''); setInStock(false); setOffers(false); setMinRating(''); setMinDiscount(''); setOptionName(''); setOptionValue(''); setAttributeKey('');setAttributeValue('');setSort('newest')
    navigate(storePaths.shop(name))
  }
  function updateFilter(setter, value) { setLoading(true); setError(''); setPage(0); setter(value) }
  function updatePrice(setter, value) {
    if (value !== '' && !/^\d{0,8}(\.\d{0,2})?$/.test(value)) return
    setter(value)
  }
  function chooseOption(name, value) { setOptionName(value ? name : ''); setOptionValue(value); setPage(0); setLoading(true); setError('') }
  function clearFilters() {
    setMinPrice(''); setMaxPrice(''); setAppliedPrices({ min: '', max: '' }); setInStock(false); setBrand(''); setOffers(false); setMinRating(''); setMinDiscount(''); setOptionName(''); setOptionValue(''); setAttributeKey('');setAttributeValue('');setSort('newest'); setPage(0)
  }

  function chooseAttribute(key,value){setAttributeKey(value?key:'');setAttributeValue(value);setPage(0);setLoading(true);setError('')}
  const filterProps = { categories, selectedCategory: title, onCategory: changeCategory, brand, onBrand: value => updateFilter(setBrand, value), minPrice, onMinPrice: value => updatePrice(setMinPrice, value), maxPrice, onMaxPrice: value => updatePrice(setMaxPrice, value), minRating, onRating: value => updateFilter(setMinRating, value), minDiscount, onDiscount: value => updateFilter(setMinDiscount, value), offers, onOffers: value => updateFilter(setOffers, value), inStock, onInStock: value => updateFilter(setInStock, value), productOptions, optionName, optionValue, onOption: chooseOption, attributeFacets, attributeKey, attributeValue, onAttribute: chooseAttribute }

  return <Box className="page-shell"><StoreHeader /><Container maxWidth="lg" className="category-page-content">
    <Stack direction="row" alignItems="baseline" justifyContent="space-between" className="category-page-heading">
      <Typography component="h1" className="category-page-title">{title}</Typography>
      <Button className="mobile-filter-trigger" variant="outlined" startIcon={<TuneRounded />} onClick={() => setMobileFiltersOpen(true)}>Filters</Button>
    </Stack>
    <Box className="catalog-results-layout">
      <Paper component="aside" aria-label="Product filters" elevation={0} className="catalog-sidebar">
        <Stack direction="row" alignItems="center" justifyContent="space-between" className="catalog-sidebar-heading"><Typography component="h2">Filters</Typography><Button size="small" onClick={clearFilters}>Clear all</Button></Stack>
        <CatalogFilterContents {...filterProps} />
      </Paper>
      <Box className="catalog-results">
        <Stack direction="row" alignItems="center" justifyContent="space-between" className="catalog-sort-row">
          <Typography color="text.secondary">{loading ? 'Loading products…' : `${catalog.totalElements} ${catalog.totalElements === 1 ? 'product' : 'products'}`}</Typography>
          <TextField select size="small" label="Sort by" value={sort} onChange={event => updateFilter(setSort, event.target.value)} className="catalog-sort-select">
            <MenuItem value="newest">Newest first</MenuItem><MenuItem value="name-asc">Name: A to Z</MenuItem><MenuItem value="price-asc">Price: low to high</MenuItem><MenuItem value="price-desc">Price: high to low</MenuItem>
          </TextField>
        </Stack>
        {error && <Alert severity="error" action={<Button color="inherit" onClick={() => { setLoading(true); setError(''); setRequestKey(current => current + 1) }}>Try again</Button>}>{error}</Alert>}
        {loading ? <Box className="catalog-loading"><CircularProgress aria-label="Loading products" /></Box> : catalog.items.length ? <><Box className="product-grid">{catalog.items.map(product => <ProductCard key={product.id} product={product} />)}</Box>{catalog.totalPages > 1 && <Box className="catalog-pagination"><Pagination count={catalog.totalPages} page={page + 1} onChange={(_, value) => { setLoading(true); setError(''); setPage(value - 1); window.scrollTo({ top: 0, behavior: 'smooth' }) }} color="primary" /></Box>}</> : !error && <Paper elevation={0} className="catalog-empty"><Typography component="h2" variant="h6">No products found</Typography><Typography color="text.secondary">Try changing or clearing your filters.</Typography><Button onClick={clearFilters}>Clear filters</Button></Paper>}
      </Box>
    </Box>
    <Drawer anchor="left" open={mobileFiltersOpen} onClose={() => setMobileFiltersOpen(false)} className="catalog-mobile-drawer"><Box className="catalog-mobile-drawer-content"><Stack direction="row" alignItems="center" justifyContent="space-between" className="catalog-sidebar-heading"><Typography component="h2">Filters</Typography><IconButton aria-label="Close filters" onClick={() => setMobileFiltersOpen(false)}><CloseRounded /></IconButton></Stack><CatalogFilterContents {...filterProps} /><Button variant="contained" onClick={() => setMobileFiltersOpen(false)}>Show {catalog.totalElements} products</Button></Box></Drawer>
  </Container><StoreFooter /></Box>
}

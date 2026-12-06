import { useEffect, useMemo, useRef, useState } from 'react'
import { Alert, Box, Button, CircularProgress, Container, Drawer, IconButton, MenuItem, Pagination, Paper, Stack, TextField, Typography } from '@mui/material'
import PhotoCameraOutlinedIcon from '@mui/icons-material/PhotoCameraOutlined'
import TuneRounded from '@mui/icons-material/TuneRounded'
import CloseRounded from '@mui/icons-material/CloseRounded'
import { useLocation, useNavigate, useSearchParams } from 'react-router-dom'
import { catalogApi } from '../api/catalogApi.js'
import StoreHeader from '../components/layout/StoreHeader.jsx'
import StoreFooter from '../components/layout/StoreFooter.jsx'
import ProductCard from '../components/products/ProductCard.jsx'
import CatalogFilterContents from '../components/products/CatalogFilterContents.jsx'
import { usePageMetadata } from '../hooks/usePageMetadata.js'

const pageSize = 12

function matchesAttribute(product, key, value, facets) {
  const facet = facets.find(item => item.key === key)
  if (facet?.variantDimension) return (product.variantOptions?.[facet.label] || []).some(candidate => candidate.toLowerCase() === value.toLowerCase())
  return String(product.attributes?.[key] || '').toLowerCase() === value.toLowerCase()
}

export default function SearchPage() {
  const [params] = useSearchParams()
  const location = useLocation()
  const navigate = useNavigate()
  const query = (params.get('q') || '').trim()
  const bestSellerMode = params.get('sort') === 'best-selling'
  const offersOnly = params.get('offers') === 'true'
  usePageMetadata(bestSellerMode ? 'Best Sellers | DigiCart' : offersOnly ? 'Exclusive Offers | DigiCart' : query ? `Search ${query} | DigiCart` : 'Search DigiCart', "Search DigiCart for men's footwear and watches.", { noIndex: true })
  const photoMode = params.get('mode') === 'photo'
  const photoFile = photoMode ? location.state?.photoFile || null : null
  const photoPreview = photoMode ? location.state?.photoPreview || '' : ''
  const photoInput = useRef(null)
  const [photoRetry, setPhotoRetry] = useState(0)
  const [photoValidationError, setPhotoValidationError] = useState('')
  const [photoRequest, setPhotoRequest] = useState({ file: null, attempt: 0, status: 'idle', data: null, error: '' })
  const photoResult = photoRequest.file === photoFile && photoRequest.attempt === photoRetry ? photoRequest.data : null
  const photoFailure = photoValidationError || (photoRequest.file === photoFile && photoRequest.attempt === photoRetry ? photoRequest.error : '')
  const photoBusy = Boolean(photoFile && (!photoResult && !photoFailure))
  const [result, setResult] = useState({ filterKey: null, items: [], page: 0, totalPages: 0, totalElements: 0 })
  const [pagination, setPagination] = useState({ query: '', page: 0 })
  const page = pagination.query === query ? pagination.page : 0
  const [sort, setSort] = useState(bestSellerMode ? 'best-selling' : 'newest')
  const [category, setCategory] = useState(params.get('category') || '')
  const [categories, setCategories] = useState([])
  const [minPrice, setMinPrice] = useState('')
  const [maxPrice, setMaxPrice] = useState('')
  const [appliedPrice, setAppliedPrice] = useState({ min: '', max: '' })
  const [inStock, setInStock] = useState(false)
  const [brand, setBrand] = useState(params.get('brand') || '')
  const [minRating, setMinRating] = useState('')
  const [minDiscount, setMinDiscount] = useState('')
  const [offers, setOffers] = useState(offersOnly)
  const [optionName, setOptionName] = useState('')
  const [optionValue, setOptionValue] = useState('')
  const [attributeFacets, setAttributeFacets] = useState([])
  const [attributeKey, setAttributeKey] = useState('')
  const [attributeValue, setAttributeValue] = useState('')
  const [mobileFiltersOpen, setMobileFiltersOpen] = useState(false)
  const filterKey = JSON.stringify([query, page, sort, category, appliedPrice.min, appliedPrice.max, inStock, brand, minRating, minDiscount, offers, optionName, optionValue, attributeKey, attributeValue, bestSellerMode])
  const [retry, setRetry] = useState(0)
  const [failure, setFailure] = useState({ filterKey: null, message: '' })
  const loading = result.filterKey !== filterKey && failure.filterKey !== filterKey
  const error = failure.filterKey === filterKey ? failure.message : ''

  useEffect(() => {
    catalogApi.getCategories().then(setCategories).catch(() => {})
  }, [])

  useEffect(() => {
    let active = true
    catalogApi.getAttributeFacets(category).then(values => { if (active) setAttributeFacets(values || []) }).catch(() => { if (active) setAttributeFacets([]) })
    return () => { active = false }
  }, [category])

  useEffect(() => {
    setSort(bestSellerMode ? 'best-selling' : 'newest')
    setCategory(params.get('category') || '')
    setOffers(offersOnly)
    setPagination({ query, page: 0 })
    setMobileFiltersOpen(false)
  }, [bestSellerMode, offersOnly, query])

  useEffect(() => {
    const timer = window.setTimeout(() => setAppliedPrice({ min: minPrice, max: maxPrice }), 300)
    return () => window.clearTimeout(timer)
  }, [minPrice, maxPrice])

  useEffect(() => {
    if (photoMode) return undefined
    let active = true
    const bestSellerCategory = categories.find(item => item.name.toLowerCase() === category.toLowerCase())
    const allowedCategoryNames = category ? [category, ...(bestSellerCategory?.children || []).map(item => item.name)] : []
    const useBestSellerList = sort === 'best-selling'
    const request = useBestSellerList
      ? catalogApi.getBestSellers(48).then(items => {
        let filtered = items.filter(product => {
          const searchable = `${product.name} ${product.brand || ''} ${product.categoryName} ${product.description}`.toLowerCase()
          const original = Number(product.originalPrice || 0)
          const discount = original > Number(product.price) ? (original - Number(product.price)) / original * 100 : 0
          return (!query || searchable.includes(query.toLowerCase()))
            && (!category || allowedCategoryNames.some(name => name.toLowerCase() === product.categoryName?.toLowerCase()))
            && (appliedPrice.min === '' || Number(product.price) >= Number(appliedPrice.min))
            && (appliedPrice.max === '' || Number(product.price) <= Number(appliedPrice.max))
            && (!inStock || product.stockAvailable)
            && (!brand || product.brand?.toLowerCase() === brand.toLowerCase())
            && (!minRating || (product.reviewCount > 0 && product.averageRating >= Number(minRating)))
            && (!minDiscount || discount >= Number(minDiscount))
            && (!offers || original > Number(product.price))
            && (!optionName || (product.variantOptions?.[optionName] || []).some(value => value.toLowerCase() === optionValue.toLowerCase()))
            && (!attributeKey || matchesAttribute(product, attributeKey, attributeValue, attributeFacets))
        })
        if (sort === 'price-asc') filtered = filtered.toSorted((a, b) => Number(a.price) - Number(b.price))
        if (sort === 'price-desc') filtered = filtered.toSorted((a, b) => Number(b.price) - Number(a.price))
        if (sort === 'name-asc') filtered = filtered.toSorted((a, b) => a.name.localeCompare(b.name))
        if (sort === 'newest') filtered = filtered.toSorted((a, b) => Number(b.id) - Number(a.id))
        return { items: filtered.slice(page * pageSize, (page + 1) * pageSize), page, size: pageSize, totalPages: Math.ceil(filtered.length / pageSize), totalElements: filtered.length }
      })
      : catalogApi.getProducts({ q: query, category, page, size: pageSize, sort, minPrice: appliedPrice.min, maxPrice: appliedPrice.max, inStock, brand, minRating, minDiscount, offers, optionName, optionValue, attributeKey, attributeValue })
    request
      .then((data) => { if (active) { setResult({ ...data, filterKey }); setFailure({ filterKey: null, message: '' }) } })
      .catch((err) => { if (active) setFailure({ filterKey, message: err.message || 'Search could not be completed.' }) })
    return () => { active = false }
  }, [query, page, sort, category, categories, appliedPrice, inStock, brand, minRating, minDiscount, offers, optionName, optionValue, attributeKey, attributeValue, attributeFacets, retry, photoMode, filterKey])

  useEffect(() => {
    if (!photoMode || !photoFile) {
      return undefined
    }
    let active = true
    catalogApi.searchByImage(photoFile)
      .then((data) => { if (active) setPhotoRequest({ file: photoFile, attempt: photoRetry, status: 'ready', data, error: '' }) })
      .catch((err) => { if (active) setPhotoRequest({ file: photoFile, attempt: photoRetry, status: 'error', data: null, error: err.message || 'Photo search could not be completed.' }) })
    return () => { active = false }
  }, [photoFile, photoMode, photoRetry])

  useEffect(() => {
    const preview = location.state?.photoPreview
    return () => { if (preview) URL.revokeObjectURL(preview) }
  }, [location.state?.photoPreview])

  function choosePhoto(event) {
    const file = event.target.files?.[0]
    if (file) {
      if (!['image/jpeg', 'image/png'].includes(file.type)) setPhotoValidationError('Choose a JPG or PNG product photo.')
      else if (file.size > 5 * 1024 * 1024) setPhotoValidationError('Choose an image smaller than 5 MB.')
      else {
        setPhotoValidationError('')
        navigate(window.location.pathname + '?mode=photo', { state: { photoFile: file, photoPreview: URL.createObjectURL(file) }, replace: true })
      }
    }
    event.target.value = ''
  }

  function updatePrice(setter, value) {
    if (value !== '' && !/^\d{0,8}(\.\d{0,2})?$/.test(value)) return
    setPagination({ query, page: 0 })
    setter(value)
  }

  function updateCatalogFilter(setter, value) {
    setPagination({ query, page: 0 })
    setFailure({ filterKey: null, message: '' })
    setter(value)
  }

  function chooseOption(name, value) {
    setPagination({ query, page: 0 })
    setFailure({ filterKey: null, message: '' })
    setOptionName(value ? name : '')
    setOptionValue(value)
  }

  function chooseAttribute(key, value) {
    setPagination({ query, page: 0 })
    setFailure({ filterKey: null, message: '' })
    setAttributeKey(value ? key : '')
    setAttributeValue(value)
  }

  function clearFilters() {
    setMinPrice(''); setMaxPrice(''); setAppliedPrice({ min: '', max: '' }); setInStock(false); setBrand(''); setMinRating(''); setMinDiscount(''); setOffers(false); setOptionName(''); setOptionValue(''); setAttributeKey(''); setAttributeValue(''); setCategory(''); setPagination({ query, page: 0 }); setFailure({ filterKey: null, message: '' })
  }

  const productOptions = useMemo(() => {
    const options = new Map()
    for (const product of result.items) for (const [name, values] of Object.entries(product.variantOptions || {})) {
      if (!options.has(name)) options.set(name, new Set())
      values.forEach(value => options.get(name).add(value))
    }
    return [...options].map(([name, values]) => [name, [...values].sort((a, b) => a.localeCompare(b))])
  }, [result.items])

  const filterProps = {
    categories, selectedCategory: category, onCategory: value => updateCatalogFilter(setCategory, value),
    brand, onBrand: value => updateCatalogFilter(setBrand, value),
    minPrice, onMinPrice: value => updatePrice(setMinPrice, value), maxPrice, onMaxPrice: value => updatePrice(setMaxPrice, value),
    minRating, onRating: value => updateCatalogFilter(setMinRating, value), minDiscount, onDiscount: value => updateCatalogFilter(setMinDiscount, value),
    offers, onOffers: value => updateCatalogFilter(setOffers, value), inStock, onInStock: value => updateCatalogFilter(setInStock, value),
    productOptions, optionName, optionValue, onOption: chooseOption, attributeFacets, attributeKey, attributeValue, onAttribute: chooseAttribute,
  }

  function resubmitPhoto(file) {
    if (!file) return
    setPhotoValidationError('')
    setPhotoRetry((attempt) => attempt + 1)
  }

  return (
    <Box className="page-shell">
      <StoreHeader />
      <Container maxWidth="lg" className="category-page-content">
        {photoMode ? (
          <Stack spacing={2.5}>
            <Stack direction={{ xs: 'column', sm: 'row' }} spacing={2} alignItems={{ xs: 'stretch', sm: 'center' }} justifyContent="space-between">
              <Box>
                <Typography component="h1" variant="h5">Search by photo</Typography>
                <Typography color="text.secondary">Find visually similar footwear and watches. A clear product photo works best.</Typography>
              </Box>
              <Button variant="outlined" startIcon={<PhotoCameraOutlinedIcon />} onClick={() => photoInput.current?.click()}>
                Choose another photo
              </Button>
              <input ref={photoInput} hidden type="file" accept="image/jpeg,image/png" onChange={choosePhoto} aria-label="Choose another product photo" />
            </Stack>
            {!photoFile && <Alert severity="info">Choose a JPG or PNG image (up to 5 MB) to find the closest product photos.</Alert>}
            {photoFile && <Stack direction={{ xs: 'column', sm: 'row' }} spacing={2} alignItems="center" className="photo-search-preview">
              {photoPreview && <Box component="img" src={photoPreview} alt="Photo you are searching with" sx={{ width: 112, height: 112, objectFit: 'cover', borderRadius: 2 }} />}
              <Typography variant="body2" color="text.secondary">Searching for the closest visual matches to your photo.</Typography>
            </Stack>}
            {photoFailure && <Alert severity="error" action={photoFile ? <Button color="inherit" onClick={() => resubmitPhoto(photoFile)}>Try again</Button> : undefined}>{photoFailure}</Alert>}
            {photoBusy ? <Box className="catalog-loading"><CircularProgress aria-label="Searching by photo" /></Box> : null}
            {!photoBusy && photoResult?.matches?.length > 0 && <>
              <Typography variant="body2" color="text.secondary">Closest photo matches</Typography>
              <Box className="product-grid">{photoResult.matches.map(({ product, similarityPercent }) => <Box key={product.id}>
                <Typography variant="caption" color="text.secondary" sx={{ display: 'block', mb: 0.75 }}>Visual match · {similarityPercent}%</Typography>
                <ProductCard product={product} />
              </Box>)}</Box>
            </>}
            {!photoBusy && photoResult && !photoResult.matches?.length && (photoResult.indexReady
              ? <Box className="catalog-empty"><Typography component="h2" variant="h6">No close photo matches</Typography><Typography color="text.secondary">Try a clearer photo or browse by category.</Typography></Box>
              : <Alert severity="info">Product photos are being prepared for visual search. Please try again shortly.</Alert>)}
          </Stack>
        ) : <>
        <Stack direction="row" alignItems="baseline" justifyContent="space-between" className="search-results-heading">
          <Typography component="h1" variant="h5">{query ? `Results for “${query}”` : bestSellerMode ? 'Best sellers' : offersOnly ? 'Exclusive offers' : params.get('sort') === 'newest' ? 'New arrivals' : 'Search DigiCart'}</Typography>
          {!loading && <Typography variant="body2" color="text.secondary">{result.totalElements} {result.totalElements === 1 ? 'product' : 'products'}</Typography>}
        </Stack>
        <Box className="catalog-results-layout">
          <Paper component="aside" aria-label="Product filters" elevation={0} className="catalog-sidebar">
            <Stack direction="row" alignItems="center" justifyContent="space-between" className="catalog-sidebar-heading"><Typography component="h2">Filters</Typography><Button size="small" onClick={clearFilters}>Clear all</Button></Stack>
            <CatalogFilterContents {...filterProps} />
          </Paper>
          <Box className="catalog-results">
            <Stack direction="row" alignItems="center" justifyContent="space-between" className="catalog-sort-row search-catalog-toolbar">
              <Typography color="text.secondary">{loading ? 'Loading products…' : `${result.totalElements} ${result.totalElements === 1 ? 'product' : 'products'}`}</Typography>
              <Button className="mobile-filter-trigger" variant="outlined" startIcon={<TuneRounded />} onClick={() => setMobileFiltersOpen(true)}>Filters</Button>
              <TextField select size="small" label="Sort by" value={sort} onChange={event => updateCatalogFilter(setSort, event.target.value)} className="catalog-sort-select">
                <MenuItem value="best-selling">Best selling</MenuItem><MenuItem value="newest">Newest first</MenuItem><MenuItem value="name-asc">Name: A to Z</MenuItem><MenuItem value="price-asc">Price: low to high</MenuItem><MenuItem value="price-desc">Price: high to low</MenuItem>
              </TextField>
            </Stack>
            {error && <Alert severity="error" action={<Button color="inherit" onClick={() => { setFailure({ filterKey: null, message: '' }); setRetry(current => current + 1) }}>Try again</Button>}>{error}</Alert>}
            {loading ? <Box className="catalog-loading"><CircularProgress aria-label="Searching products" /></Box> : result.items.length ? <>
              <Box className="product-grid">{result.items.map(product => <ProductCard key={product.id} product={product} />)}</Box>
              {result.totalPages > 1 && <Box className="catalog-pagination"><Pagination count={result.totalPages} page={page + 1} onChange={(_, value) => { setPagination({ query, page: value - 1 }); window.scrollTo({ top: 0, behavior: 'smooth' }) }} color="primary" /></Box>}
            </> : !error && <Box className="catalog-empty"><Typography component="h2" variant="h6">No matches found</Typography><Typography color="text.secondary">Try another product name, style or keyword.</Typography><Button onClick={clearFilters}>Clear filters</Button></Box>}
          </Box>
        </Box>
        <Drawer anchor="left" open={mobileFiltersOpen} onClose={() => setMobileFiltersOpen(false)} className="catalog-mobile-drawer"><Box className="catalog-mobile-drawer-content"><Stack direction="row" alignItems="center" justifyContent="space-between" className="catalog-sidebar-heading"><Typography component="h2">Filters</Typography><IconButton aria-label="Close filters" onClick={() => setMobileFiltersOpen(false)}><CloseRounded /></IconButton></Stack><CatalogFilterContents {...filterProps} /><Button variant="contained" onClick={() => setMobileFiltersOpen(false)}>Show {result.totalElements} products</Button></Box></Drawer>
        </>}
      </Container>
      <StoreFooter />
    </Box>
  )
}

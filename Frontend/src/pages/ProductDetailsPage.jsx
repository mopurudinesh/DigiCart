import { useEffect, useRef, useState } from 'react'
import { Alert, Box, Button, Chip, CircularProgress, Container, Divider, IconButton, Pagination, Paper, Rating, Stack, TextField, Typography } from '@mui/material'
import ArrowBackRounded from '@mui/icons-material/ArrowBackRounded'
import ArrowForwardRounded from '@mui/icons-material/ArrowForwardRounded'
import BrokenImageOutlinedIcon from '@mui/icons-material/BrokenImageOutlined'
import { Link as RouterLink, useNavigate, useParams } from 'react-router-dom'
import { useAuth } from '../auth/useAuth.js'
import ProductCartControl from '../components/products/ProductCartControl.jsx'
import WishlistButton from '../components/products/WishlistButton.jsx'
import ProductCard from '../components/products/ProductCard.jsx'
import { catalogApi } from '../api/catalogApi.js'
import { productApi } from '../api/productApi.js'
import StoreHeader from '../components/layout/StoreHeader.jsx'
import StoreFooter from '../components/layout/StoreFooter.jsx'
import { formatCurrency } from '../utils/currency.js'
import { storePaths } from '../app/storePaths.js'
import { usePageMetadata } from '../hooks/usePageMetadata.js'

const reviewPageSize = 10
const mediaOrigin = new URL(import.meta.env.VITE_API_BASE_URL ?? 'http://localhost:8080/api').origin
const mediaSrc = url => { try { return new URL(url, mediaOrigin).toString() } catch { return url } }
function videoEmbedUrl(value) {
  try {
    const url = new URL(value)
    if (url.hostname.endsWith('youtu.be')) return `https://www.youtube-nocookie.com/embed/${url.pathname.slice(1)}`
    if (url.hostname.includes('youtube.com')) {
      const id = url.searchParams.get('v') || url.pathname.match(/\/(?:embed|shorts)\/([^/]+)/)?.[1]
      return id ? `https://www.youtube-nocookie.com/embed/${id}` : null
    }
    if (url.hostname.includes('vimeo.com')) {
      const id = url.pathname.split('/').filter(Boolean).at(-1)
      return id && /^\d+$/.test(id) ? `https://player.vimeo.com/video/${id}` : null
    }
  } catch { return null }
  return null
}
const namedColors = { black: '#191919', white: '#fff', navy: '#24344d', blue: '#3265a5', red: '#a52b2b', green: '#3e7655', brown: '#80583d', tan: '#c49b70', beige: '#ded0b8', silver: '#c9cbd0', gold: '#c9a34f', rose: '#bd8175', grey: '#85898f', gray: '#85898f' }
function colorValue(value) {
  const key = value.trim().toLowerCase()
  if (namedColors[key]) return namedColors[key]
  const firstWord = key.split(/[ /-]/)[0]
  return namedColors[firstWord] || '#d8dce0'
}

function VariantOption({ name, values, selectedValue, selectedOptions, onSelect, product }) {
  const isColor = /colou?r/i.test(name)
  const isSize = /size/i.test(name)
  return <Box component="fieldset" className="variant-option-group">
    <Typography component="legend" className="variant-option-legend">{name}<span>{selectedValue ? ` · ${selectedValue}` : ''}</span></Typography>
    <Stack direction="row" flexWrap="wrap" gap={1}>
      {values.map(value => {
        const canCombine = product.variants.some(variant => variant.options?.[name] === value && Object.entries(selectedOptions).every(([key, current]) => key === name || !current || variant.options?.[key] === current))
        return <Button key={value} type="button" variant="outlined" aria-pressed={selectedValue === value} disabled={!canCombine} onClick={() => onSelect(name, value)} className={`variant-option-button${isColor ? ' variant-option-button--color' : ''}${isSize ? ' variant-option-button--size' : ''}`}>
          {isColor && <span className="variant-color-dot" style={{ backgroundColor: colorValue(value) }} aria-hidden="true" />}{value}
        </Button>
      })}
    </Stack>
  </Box>
}

export default function ProductDetailsPage() {
  const { productId = '' } = useParams()
  const navigate = useNavigate()
  const { user, loading: authLoading } = useAuth()
  const [product, setProduct] = useState(null)
  usePageMetadata(product ? `${product.name} | DigiCart` : 'Product | DigiCart', product?.description || "Shop quality men's footwear and watches at DigiCart.")
  const [reviews, setReviews] = useState({ items: [], totalElements: 0, totalPages: 0, averageRating: 0 })
  const [myReview, setMyReview] = useState(null)
  const [myReviewUserId, setMyReviewUserId] = useState(null)
  const [selectedImage, setSelectedImage] = useState(0)
  const [failedImages, setFailedImages] = useState({})
  const [selectedOptions, setSelectedOptions] = useState({})
  const [reviewPage, setReviewPage] = useState(0)
  const [refreshKey, setRefreshKey] = useState(0)
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')
  const [reviewText, setReviewText] = useState('')
  const [reviewMedia, setReviewMedia] = useState([])
  const [mediaUploading, setMediaUploading] = useState(false)
  const reviewMediaInput = useRef(null)
  const similarProductsRail = useRef(null)
  const [similarProducts, setSimilarProducts] = useState([])
  const [rating, setRating] = useState(5)
  const [submitting, setSubmitting] = useState(false)
  const [reviewError, setReviewError] = useState('')
  const [reviewSuccess, setReviewSuccess] = useState('')
  const currentMyReview = user && myReviewUserId === user.id ? myReview : null
  const selectedVariant = product?.variants?.find(variant => Object.entries(variant.options || {}).every(([name,value]) => selectedOptions[name] === value) && Object.entries(selectedOptions).every(([name,value]) => variant.options?.[name] === value))
  const displayProduct = product && selectedVariant ? { ...product, variantId: selectedVariant.id, price: selectedVariant.price ?? product.price, description: selectedVariant.description || product.description, stock: selectedVariant.stock, stockAvailable: selectedVariant.stock > 0 } : product
  const displayImageUrls = selectedVariant?.imageUrl ? [selectedVariant.imageUrl, ...(product?.imageUrls || []).filter(url => url !== selectedVariant.imageUrl)] : product?.imageUrls || []
  const optionNames = [...new Set((product?.variants || []).flatMap(variant => Object.keys(variant.options || {})))]
  function chooseOption(name,value) {
    setSelectedOptions(current=>({...current,[name]:value})); setSelectedImage(0)
  }

  useEffect(() => {
    let active = true
    productApi.getProduct(productId)
      .then((result) => { if (active) { setProduct(result); setSelectedImage(0); setFailedImages({}); setSelectedOptions({}) } })
      .catch((err) => { if (active) setError(err.message || 'Could not load this product.') })
      .finally(() => { if (active) setLoading(false) })
    return () => { active = false }
  }, [productId, refreshKey])

  useEffect(() => {
    let active = true
    if (!product?.categoryName) { setSimilarProducts([]); return () => { active = false } }
    catalogApi.getProducts({ category: product.categoryName, page: 0, size: 30, sort: 'newest' })
      .then(result => {
        if (!active) return
        const candidates = (result.items || []).filter(item => String(item.id) !== String(product.id))
        for (let index = candidates.length - 1; index > 0; index--) {
          const swapIndex = Math.floor(Math.random() * (index + 1))
          ;[candidates[index], candidates[swapIndex]] = [candidates[swapIndex], candidates[index]]
        }
        setSimilarProducts(candidates.slice(0, 10))
      })
      .catch(() => { if (active) setSimilarProducts([]) })
    return () => { active = false }
  }, [product?.id, product?.categoryName])

  useEffect(() => {
    let active = true
    productApi.getReviews(productId, { page: reviewPage, size: reviewPageSize })
      .then((result) => { if (active) setReviews(result) })
      .catch((err) => { if (active) setReviewError(err.message || 'Could not load customer reviews.') })
    return () => { active = false }
  }, [productId, reviewPage, refreshKey])

  useEffect(() => {
    let active = true
    if (!user) return () => { active = false }
    productApi.getMyReview(productId)
      .then((result) => { if (active) { setMyReview(result || null); setMyReviewUserId(user.id); setReviewText(result?.reviewText || ''); setRating(result?.rating || 5); setReviewMedia(result?.mediaUrls || []) } })
      .catch(() => { if (active) { setMyReview(null); setMyReviewUserId(user.id); setReviewText(''); setRating(5); setReviewMedia([]) } })
    return () => { active = false }
  }, [productId, user])

  async function submitReview(event) {
    event.preventDefault()
    if (!user) { navigate(storePaths.login, { state: { from: storePaths.product(productId) } }); return }
    setSubmitting(true); setReviewError(''); setReviewSuccess('')
    const values = { rating, reviewText: reviewText.trim(), mediaUrls: reviewMedia.map(item => typeof item === 'string' ? item : item.url) }
    try {
      const saved = currentMyReview
        ? await productApi.updateReview(productId, values)
        : await productApi.createReview(productId, values)
      setMyReview(saved); setMyReviewUserId(user.id); setReviewText(saved.reviewText); setRating(saved.rating); setReviewMedia(saved.mediaUrls || [])
      setReviewSuccess('Your review has been saved.')
      setReviewPage(0); setRefreshKey((key) => key + 1)
    } catch (err) {
      if (err.status === 401) navigate(storePaths.login, { state: { from: storePaths.product(productId) } })
      else setReviewError(err.message || 'Could not save your review.')
    } finally { setSubmitting(false) }
  }

  async function uploadReviewFiles(event) {
    const files = Array.from(event.target.files || [])
    event.target.value = ''
    if (!files.length) return
    const currentUrls = reviewMedia.map(item => typeof item === 'string' ? item : item.url)
    const videoCount = currentUrls.filter(url => /\.(mp4|webm|mov)(\?|$)/i.test(url)).length
      + files.filter(file => file.type.startsWith('video/')).length
    if (currentUrls.length + files.length > 4) { setReviewError('Attach up to four photos or videos to a review.'); return }
    if (videoCount > 1) { setReviewError('Attach one video at most to a review.'); return }
    setMediaUploading(true); setReviewError('')
    try {
      const uploaded = await productApi.uploadReviewMedia(files)
      setReviewMedia(current => [...current, ...uploaded.urls])
    } catch (err) { setReviewError(err.message || 'Could not upload review media.') }
    finally { setMediaUploading(false) }
  }

  function removeReviewMedia(url) { setReviewMedia(current => current.filter(item => (typeof item === 'string' ? item : item.url) !== url)) }

  return <Box className="page-shell"><StoreHeader /><Container maxWidth="lg" className="product-details-page">
    <Button onClick={() => navigate(-1)} startIcon={<ArrowBackRounded />} className="back-to-store">Back to products</Button>
    {loading ? <Box className="catalog-loading"><CircularProgress aria-label="Loading product details" /></Box>
      : error || !product ? <Alert severity="error" action={<Button color="inherit" onClick={() => { setLoading(true); setError(''); setRefreshKey((key) => key + 1) }}>Try again</Button>}>{error || 'This product could not be found.'}</Alert>
      : <>
        <Box className="product-detail-layout">
          <Box className="product-gallery">{displayImageUrls.length ? <Box className="product-gallery-layout">
            <Stack direction="column" spacing={1} className="product-image-thumbnails">{displayImageUrls.map((image, index) => <button key={image} type="button" className={`product-thumbnail${selectedImage === index ? ' selected' : ''}`} onClick={() => setSelectedImage(index)} aria-label={`Show product image ${index + 1}`}>{failedImages[image] ? <BrokenImageOutlinedIcon /> : <img src={image} alt="" onError={() => setFailedImages(current => ({ ...current, [image]: true }))} />}</button>)}</Stack>
            {failedImages[displayImageUrls[Math.min(selectedImage, displayImageUrls.length - 1)]] ? <Paper elevation={0} className="product-detail-placeholder"><BrokenImageOutlinedIcon /><Typography>Image unavailable</Typography></Paper> : <img className="product-detail-image" src={displayImageUrls[Math.min(selectedImage,displayImageUrls.length-1)]} alt={`${product.name}${selectedVariant?.label ? `, ${selectedVariant.label}` : ''}`} onError={() => setFailedImages(current => ({ ...current, [displayImageUrls[Math.min(selectedImage, displayImageUrls.length - 1)]]: true }))} />}
          </Box> : <Paper elevation={0} className="product-detail-placeholder"><BrokenImageOutlinedIcon /><Typography>Product image coming soon</Typography></Paper>}{product.videoUrl && <Box className="product-video-panel"><Typography component="h2" variant="subtitle1" fontWeight={700}>Product video</Typography>{videoEmbedUrl(product.videoUrl) ? <iframe src={videoEmbedUrl(product.videoUrl)} title={`${product.name} product video`} allow="accelerometer; autoplay; clipboard-write; encrypted-media; gyroscope; picture-in-picture; web-share" allowFullScreen /> : <video controls preload="metadata" src={product.videoUrl} aria-label={`${product.name} product video`}>Your browser does not support product video playback.</video>}</Box>}</Box>
          <Box className="product-detail-info"><Typography variant="overline" className="eyebrow">{product.brand || product.categoryName}</Typography><Stack direction="row" justifyContent="space-between" alignItems="flex-start" spacing={1} className="product-detail-heading"><Typography component="h1" className="product-detail-title">{product.name}</Typography><WishlistButton product={product} size="medium" inline /></Stack>
            <Stack direction="row" spacing={1} alignItems="center" className="detail-rating-summary"><Rating value={product.averageRating} precision={.1} readOnly /><Typography fontWeight={650}>{product.reviewCount ? product.averageRating.toFixed(1) : 'No ratings yet'}</Typography><Button href="#product-reviews" className="review-jump-link">{product.reviewCount} {product.reviewCount === 1 ? 'review' : 'reviews'}</Button></Stack>
            <Divider className="product-info-divider" />
            {optionNames.map(name=><VariantOption key={name} name={name} values={[...new Set(product.variants.map(variant=>variant.options?.[name]).filter(Boolean))]} selectedValue={selectedOptions[name]} selectedOptions={selectedOptions} onSelect={chooseOption} product={product} />)}
            {selectedVariant?.stock===0 && <Chip size="small" variant="outlined" color="default" label={`${selectedVariant.label} · Out of stock`} className="selected-variant-chip" />}
            <Stack direction="row" alignItems="baseline" spacing={1.2}><Typography component="p" variant="h4" className="product-detail-price">{formatCurrency(Number(displayProduct.price))}</Typography>{Number(product.originalPrice) > Number(displayProduct.price) && <><Typography component="del" color="text.secondary">{formatCurrency(Number(product.originalPrice))}</Typography><Chip size="small" color="warning" label={`${Math.round((1 - Number(displayProduct.price) / Number(product.originalPrice)) * 100)}% off`} /></>}</Stack><Typography className="product-detail-description" color="text.secondary">{displayProduct.description}</Typography>
            {!displayProduct.stockAvailable && <Typography className="product-detail-stock unavailable">Currently out of stock</Typography>}
            <ProductCartControl product={displayProduct} selectBeforeAdd variantReady={!optionNames.length || Boolean(selectedVariant)} />
            <Paper elevation={0} className="product-details-note"><Typography variant="body2">Prices and availability are confirmed by the store. Cart totals include the platform fee and GST.</Typography></Paper>
            {(Object.keys(product.attributes||{}).length>0||Object.keys(selectedVariant?.options||{}).length>0)&&<Paper elevation={0} className="product-specifications"><Typography component="h2" variant="h6">Product details</Typography><Stack divider={<Divider flexItem />} spacing={0}>{[...Object.entries(product.attributes||{}),...Object.entries(selectedVariant?.options||{})].map(([label,value])=><Stack key={label} direction="row" justifyContent="space-between" spacing={2} sx={{py:1}}><Typography color="text.secondary">{label}</Typography><Typography textAlign="right" fontWeight={600}>{value}</Typography></Stack>)}</Stack></Paper>}
          </Box>
        </Box>
        <Divider sx={{ my: { xs: 4, md: 6 } }} />
        <Box id="product-reviews" component="section" className="product-reviews-section">
          <Box className="reviews-heading"><Box><Typography variant="overline" className="eyebrow">Customer feedback</Typography><Typography component="h2" className="reviews-title">Ratings &amp; reviews</Typography></Box><Stack direction="row" spacing={1} alignItems="center"><Rating value={reviews.averageRating} precision={.1} readOnly /><Typography fontWeight={700}>{reviews.totalElements ? reviews.averageRating.toFixed(1) : '—'}</Typography><Typography color="text.secondary">{reviews.totalElements} reviews</Typography></Stack></Box>
          {reviewError && <Alert severity="error" sx={{ mb: 2 }}>{reviewError}</Alert>}
          {reviewSuccess && <Alert severity="success" sx={{ mb: 2 }}>{reviewSuccess}</Alert>}
          {reviews.items.length ? <Stack spacing={1.5} className="customer-review-list">{reviews.items.map((review) => <Paper key={review.id} component="article" elevation={0} className="customer-review-card"><Stack direction="row" justifyContent="space-between" alignItems="flex-start" spacing={2}><Box><Stack direction="row" spacing={1} alignItems="center" flexWrap="wrap"><Typography fontWeight={700}>{review.reviewerName}{review.mine ? ' · Your review' : ''}</Typography>{review.verifiedPurchase && <Chip size="small" color="success" variant="outlined" label="Verified purchase" />}</Stack><Rating value={review.rating} readOnly size="small" /></Box><Typography variant="caption" color="text.secondary">{new Date(review.createdAt).toLocaleDateString()}</Typography></Stack><Typography className="customer-review-text">{review.reviewText}</Typography>{review.mediaUrls?.length > 0 && <Box className="review-media-grid">{review.mediaUrls.map(url => /\.(mp4|webm|mov)(\?|$)/i.test(url) ? <video key={url} controls preload="metadata" src={mediaSrc(url)} aria-label="Customer review video" /> : <img key={url} src={mediaSrc(url)} alt="Customer review" loading="lazy" />)}</Box>}</Paper>)}</Stack>
            : <Paper elevation={0} className="reviews-empty"><Typography component="h3" variant="h6">No reviews yet</Typography><Typography color="text.secondary">Be the first customer to share your experience with this product.</Typography></Paper>}
          {reviews.totalPages > 1 && <Box className="catalog-pagination"><Pagination count={reviews.totalPages} page={reviewPage + 1} onChange={(_, value) => { setReviewPage(value - 1); window.scrollTo({ top: 500, behavior: 'smooth' }) }} color="primary" /></Box>}
          <Paper elevation={0} className="review-form-card"><Typography component="h3" variant="h6">{myReview ? 'Edit your review' : 'Write a review'}</Typography>
            {authLoading ? <CircularProgress size={22} aria-label="Checking sign-in" /> : user ? <Stack component="form" spacing={1.5} onSubmit={submitReview} className="review-form"><Box><Typography variant="body2" sx={{ mb: .5 }}>Your rating</Typography><Rating value={rating} onChange={(_, value) => { if (value) setRating(value) }} /></Box><TextField label="Your experience" value={reviewText} onChange={(event) => setReviewText(event.target.value)} inputProps={{ maxLength: 2000 }} multiline minRows={4} helperText={`${reviewText.length}/2000 characters · Please write at least 5 characters.`} required /><input ref={reviewMediaInput} hidden type="file" accept="image/jpeg,image/png,image/webp,image/gif,video/mp4,video/webm,video/quicktime" multiple onChange={uploadReviewFiles} /><Stack direction="row" alignItems="center" spacing={1} flexWrap="wrap"><Button type="button" variant="outlined" size="small" onClick={() => reviewMediaInput.current?.click()} disabled={mediaUploading || reviewMedia.length >= 4}>{mediaUploading ? 'Uploading media…' : 'Add photos or video'}</Button><Typography variant="caption" color="text.secondary">Up to 4 files · photos 8 MB, video 25 MB</Typography></Stack>{reviewMedia.length > 0 && <Box className="review-media-grid review-media-editor">{reviewMedia.map(item => { const url = typeof item === 'string' ? item : item.url; const src = mediaSrc(url); return <Box key={url} className="review-media-preview">{/\.(mp4|webm|mov)(\?|$)/i.test(url) ? <video controls preload="metadata" src={src} aria-label="Review video preview" /> : <img src={src} alt="Review upload preview" />}{!submitting && <IconButton size="small" aria-label="Remove attached media" onClick={() => removeReviewMedia(url)}>×</IconButton>}</Box>})}</Box>}{reviewError && <Alert severity="error">{reviewError}</Alert>}<Button type="submit" variant="contained" disabled={submitting || mediaUploading || reviewText.trim().length < 5}>{submitting ? 'Saving…' : currentMyReview ? 'Update review' : 'Submit review'}</Button></Stack>
              : <><Typography color="text.secondary" sx={{ my: 1 }}>Sign in to rate and review this product.</Typography><Button component={RouterLink} to={storePaths.login} state={{ from: storePaths.product(productId) }} variant="outlined">Sign in to review</Button></>}
          </Paper>
          <Typography variant="caption" color="text.secondary" className="review-verification-note">“Verified purchase” marks a reviewer whose successful DigiCart order included this product.</Typography>
        </Box>
        {similarProducts.length > 0 && <Box component="section" className="similar-products-section"><Stack direction="row" alignItems="center" justifyContent="space-between" className="similar-products-heading"><Box><Typography variant="overline" className="eyebrow">You may also like</Typography><Typography component="h2" variant="h5">Similar products</Typography></Box><Stack direction="row" spacing={.75}><IconButton aria-label="Scroll similar products left" onClick={() => similarProductsRail.current?.scrollBy({ left: -500, behavior: 'smooth' })}><ArrowBackRounded /></IconButton><IconButton aria-label="Scroll similar products right" onClick={() => similarProductsRail.current?.scrollBy({ left: 500, behavior: 'smooth' })}><ArrowForwardRounded /></IconButton></Stack></Stack><Box className="similar-products-rail" ref={similarProductsRail}>{similarProducts.map(item => <Box className="similar-product-card" key={item.id}><ProductCard product={item} /></Box>)}</Box></Box>}
      </>}
  </Container><StoreFooter /></Box>
}

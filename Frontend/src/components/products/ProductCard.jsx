import { useState } from 'react'
import { Box, Card, CardContent, CardMedia, Chip, Link, Rating, Stack, Typography } from '@mui/material'
import ShoppingBagOutlinedIcon from '@mui/icons-material/ShoppingBagOutlined'
import { Link as RouterLink } from 'react-router-dom'
import { formatCurrency } from '../../utils/currency.js'
import ProductCartControl from './ProductCartControl.jsx'
import WishlistButton from './WishlistButton.jsx'
import { storePaths } from '../../app/storePaths.js'

export default function ProductCard({ product }) {
  const [imageFailed, setImageFailed] = useState(false)
  const imageUrl = product.imageUrls?.[0]
  const detailPath = storePaths.product(product.id)

  return (
    <Card component="article" className="product-card" elevation={0}>
      <Box className="product-card-media">
        {imageUrl && !imageFailed ? (
          <Link component={RouterLink} to={detailPath} underline="none" aria-label={`View ${product.name} details`} className="product-image-link">
            <CardMedia component="img" image={imageUrl} alt={product.name} className="product-image" onError={() => setImageFailed(true)} />
          </Link>
        ) : (
          <Box component={RouterLink} to={detailPath} className="product-image-placeholder" role="img" aria-label={`${product.name} image unavailable`}>
            <ShoppingBagOutlinedIcon aria-hidden="true" /><Typography variant="caption">Image coming soon</Typography>
          </Box>
        )}
        <WishlistButton product={product} size="small" />
      </Box>
      <CardContent className="product-content">
        <Stack direction="row" justifyContent="space-between" alignItems="center" spacing={1}>
        <Typography variant="caption" color="text.secondary" className="product-category">{product.brand || product.categoryName}</Typography>
          {!product.stockAvailable && <Chip
            size="small"
            label="Out of stock"
            color="default"
            variant="outlined"
          />}
        </Stack>
        <Link component={RouterLink} to={detailPath} underline="hover" color="inherit" className="product-name-link"><Typography component="h2" variant="h6" className="product-name">{product.name}</Typography></Link>
        <Typography variant="body2" color="text.secondary" className="product-description">{product.description}</Typography>
        {product.reviewCount > 0 && <Stack direction="row" spacing={.75} alignItems="center" className="product-rating-summary"><Rating value={product.averageRating} precision={.1} size="small" readOnly /><Typography variant="caption">{product.averageRating.toFixed(1)} ({product.reviewCount})</Typography></Stack>}
        <Stack direction="row" alignItems="baseline" spacing={1} className="product-price-line"><Typography component="p" variant="h6" className="product-price">{formatCurrency(Number(product.price))}</Typography>{Number(product.originalPrice) > Number(product.price) && <><Typography component="del" variant="body2" color="text.secondary">{formatCurrency(Number(product.originalPrice))}</Typography><Chip size="small" color="warning" label={`${Math.round((1 - Number(product.price) / Number(product.originalPrice)) * 100)}% off`} /></>}</Stack>
        <ProductCartControl product={product} />
      </CardContent>
    </Card>
  )
}

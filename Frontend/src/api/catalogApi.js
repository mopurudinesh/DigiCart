import { apiClient } from './client.js'

export const catalogApi = {
  getCategories: (options = {}) => apiClient.request('/categories', options),
  getBestSellers: (limit = 8, options = {}) => apiClient.request(`/products/best-sellers?limit=${limit}`, options),
  getProducts: ({ category, page = 0, size = 12, sort = 'newest', minPrice, maxPrice, inStock = false, q, brand, offers = false, minRating, minDiscount, optionName, optionValue, attributeKey, attributeValue } = {}, options = {}) => {
    const params = new URLSearchParams({ page: String(page), size: String(size), sort })
    if (category) params.set('category', category)
    if (minPrice !== '' && minPrice != null) params.set('minPrice', String(minPrice))
    if (maxPrice !== '' && maxPrice != null) params.set('maxPrice', String(maxPrice))
    if (inStock) params.set('inStock', 'true')
    if (brand) params.set('brand', brand)
    if (offers) params.set('offers', 'true')
    if (minRating) params.set('minRating', String(minRating))
    if (minDiscount) params.set('minDiscount', String(minDiscount))
    if (optionName && optionValue) { params.set('optionName', optionName); params.set('optionValue', optionValue) }
    if (attributeKey && attributeValue) { params.set('attributeKey', attributeKey); params.set('attributeValue', attributeValue) }
    if (q) params.set('q', q)
    return apiClient.request(`/products?${params.toString()}`, options)
  },
  getAttributeFacets: (category, options = {}) => {
    const params = new URLSearchParams()
    if (category) params.set('category', category)
    return apiClient.request(`/products/facets?${params.toString()}`, options)
  },
  searchByImage: (file, options = {}) => {
    const body = new FormData()
    body.append('image', file)
    return apiClient.request('/products/image-search', { ...options, method: 'POST', body })
  },
}

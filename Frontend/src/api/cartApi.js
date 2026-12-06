import { apiClient } from './client.js'

export const cartApi = {
  getCart: (options = {}) => apiClient.request('/cart', options),
  getCount: (options = {}) => apiClient.request('/cart/count', options),
  add: (productId, variantId = null, quantity = 1, options = {}) => apiClient.request('/cart/add', { ...options, method: 'POST', body: { productId, variantId, quantity } }),
  update: (productId, variantIdOrQuantity, maybeQuantity, options = {}) => {
    const variantId = maybeQuantity === undefined ? null : variantIdOrQuantity
    const quantity = maybeQuantity === undefined ? variantIdOrQuantity : maybeQuantity
    return apiClient.request('/cart/update', { ...options, method: 'PUT', body: { productId, variantId, quantity } })
  },
  remove: (productId, variantId = null, options = {}) => apiClient.request(`/cart/remove?productId=${encodeURIComponent(productId)}${variantId ? `&variantId=${encodeURIComponent(variantId)}` : ''}`, { ...options, method: 'DELETE' }),
}

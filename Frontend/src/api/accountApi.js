import { apiClient } from './client.js'

export const accountApi = {
  addresses: () => apiClient.request('/account/addresses'),
  addAddress: (body) => apiClient.request('/account/addresses', { method: 'POST', body }),
  updateAddress: (id, body) => apiClient.request(`/account/addresses/${encodeURIComponent(id)}`, { method: 'PUT', body }),
  setDefaultAddress: (id) => apiClient.request(`/account/addresses/${encodeURIComponent(id)}/default`, { method: 'PUT' }),
  deleteAddress: (id) => apiClient.request(`/account/addresses/${encodeURIComponent(id)}`, { method: 'DELETE' }),
  wishlist: () => apiClient.request('/account/wishlist'),
  addWishlistItem: (productId) => apiClient.request(`/account/wishlist/${encodeURIComponent(productId)}`, { method: 'POST' }),
  removeWishlistItem: (productId) => apiClient.request(`/account/wishlist/${encodeURIComponent(productId)}`, { method: 'DELETE' }),
}

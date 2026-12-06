import { apiClient } from './client.js'

export const productApi = {
  getProduct: (productId, options = {}) => apiClient.request(`/products/${encodeURIComponent(productId)}`, options),
  getReviews: (productId, { page = 0, size = 10 } = {}, options = {}) =>
    apiClient.request(`/products/${encodeURIComponent(productId)}/reviews?page=${page}&size=${size}`, options),
  getMyReview: (productId, options = {}) => apiClient.request(`/products/${encodeURIComponent(productId)}/reviews/mine`, options),
  createReview: (productId, values, options = {}) => apiClient.request(`/products/${encodeURIComponent(productId)}/reviews`, { ...options, method: 'POST', body: values }),
  updateReview: (productId, values, options = {}) => apiClient.request(`/products/${encodeURIComponent(productId)}/reviews/mine`, { ...options, method: 'PUT', body: values }),
  uploadReviewMedia: (files, options = {}) => {
    const body = new FormData()
    files.forEach(file => body.append('files', file))
    return apiClient.request('/media/reviews', { ...options, method: 'POST', body })
  },
}

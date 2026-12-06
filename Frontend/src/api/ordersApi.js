import { apiClient } from './client.js'

export const ordersApi = {
  list: ({ page = 0, size = 10 } = {}) => apiClient.request(`/orders?page=${page}&size=${size}`),
  get: (orderId) => apiClient.request(`/orders/${encodeURIComponent(orderId)}`),
}

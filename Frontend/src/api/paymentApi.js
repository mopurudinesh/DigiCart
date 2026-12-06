import { apiClient } from './client.js'

export const paymentApi = {
  createCheckout: (idempotencyKey, addressId, couponCode) => apiClient.request(`/payment/create?addressId=${encodeURIComponent(addressId)}${couponCode ? `&couponCode=${encodeURIComponent(couponCode)}` : ''}`, {
    method: 'POST', headers: { 'Idempotency-Key': idempotencyKey },
  }),
  quoteCoupon: (code) => apiClient.request('/payment/coupon/quote', { method: 'POST', body: { code } }),
  verify: (values) => apiClient.request('/payment/verify', { method: 'POST', body: values }),
  pending: () => apiClient.request('/payment/pending'),
  returnedFromCheckout: () => apiClient.request('/payment/return', { method: 'POST' }),
  reconcile: (orderId) => apiClient.request(`/payment/${encodeURIComponent(orderId)}/reconcile`, { method: 'POST' }),
  cancel: (orderId) => apiClient.request(`/payment/${encodeURIComponent(orderId)}/cancel`, { method: 'POST' }),
}

const base = '/DigiCart'

export const storePaths = {
  home: `${base}/home`,
  shop: (category) => `${base}/shop/${encodeURIComponent(category)}`,
  searchPage: `${base}/search`,
  search: (query = '') => `${base}/search${query ? `?q=${encodeURIComponent(query)}` : ''}`,
  newArrivals: `${base}/search?sort=newest`,
  bestSellers: `${base}/search?sort=best-selling`,
  offers: `${base}/search?offers=true`,
  brand: (brand) => `${base}/search?brand=${encodeURIComponent(brand)}`,
  product: (productId) => `${base}/product/${encodeURIComponent(productId)}`,
  login: `${base}/login`,
  register: `${base}/register`,
  verifyEmail: `${base}/verify-email`,
  forgotPassword: `${base}/forgot-password`,
  account: `${base}/account`,
  wishlist: `${base}/wishlist`,
  addresses: `${base}/addresses`,
  cart: `${base}/cart`,
  checkoutSuccess: `${base}/checkout/success`,
  orders: `${base}/orders`,
  order: (orderId) => `${base}/orders/${encodeURIComponent(orderId)}`,
}

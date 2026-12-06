import { Suspense } from 'react'
import { createBrowserRouter, Navigate, useLocation, useParams } from 'react-router-dom'
import { ProtectedRoute } from '../auth/RouteGuards.jsx'
import { AdminRoute } from '../auth/AdminRoute.jsx'
import { AccountPage, AdminDashboardPage, AdminLoginPage, CartPage, CategoryPage,
  AddressBookPage, CheckoutSuccessPage, ForgotPasswordPage, HomePage, LoginPage, NotFoundPage, OrderDetailsPage,
  OrdersPage, ProductDetailsPage, RegisterPage, RouteLoading, SearchPage, VerifyEmailPage, WishlistPage } from './routePages.jsx'
import { storePaths } from './storePaths.js'

const show = (page) => <Suspense fallback={<RouteLoading />}>{page}</Suspense>

function LegacyPathRedirect({ to }) {
  const location = useLocation()
  return <Navigate to={`${to}${location.search}${location.hash}`} replace />
}

function LegacyCategoryRedirect() {
  const { categoryName = '' } = useParams()
  return <Navigate to={storePaths.shop(categoryName)} replace />
}

function LegacyProductRedirect() {
  const { productId = '' } = useParams()
  return <Navigate to={storePaths.product(productId)} replace />
}

function LegacyOrderRedirect() {
  const { orderId = '' } = useParams()
  return <Navigate to={storePaths.order(orderId)} replace />
}

function LegacySearchRedirect() {
  const location = useLocation()
  return <Navigate to={`${storePaths.searchPage}${location.search}`} replace />
}

export const router = createBrowserRouter([
  { path: '/', element: <Navigate to={storePaths.home} replace /> },
  { path: '/DigiCart', element: <Navigate to={storePaths.home} replace /> },
  { path: '/DigiCart/home', element: show(<HomePage />) },
  { path: '/DigiCart/shop/:categoryName', element: show(<CategoryPage />) },
  { path: '/DigiCart/search', element: show(<SearchPage />) },
  { path: '/DigiCart/product/:productId', element: show(<ProductDetailsPage />) },
  { path: '/DigiCart/login', element: show(<LoginPage />) },
  { path: '/DigiCart/register', element: show(<RegisterPage />) },
  { path: '/DigiCart/verify-email', element: show(<VerifyEmailPage />) },
  { path: '/DigiCart/forgot-password', element: show(<ForgotPasswordPage />) },
  { element: <ProtectedRoute />, children: [
    { path: '/DigiCart/account', element: show(<AccountPage />) },
    { path: '/DigiCart/wishlist', element: show(<WishlistPage />) },
    { path: '/DigiCart/addresses', element: show(<AddressBookPage />) },
    { path: '/DigiCart/cart', element: show(<CartPage />) },
    { path: '/DigiCart/checkout/success', element: show(<CheckoutSuccessPage />) },
    { path: '/DigiCart/orders', element: show(<OrdersPage />) },
    { path: '/DigiCart/orders/:orderId', element: show(<OrderDetailsPage />) },
  ] },

  // Keep the established, independently protected admin area outside the shop namespace.
  { path: '/admin', element: <Navigate to="/admin/login" replace /> },
  { path: '/admin/login', element: show(<AdminLoginPage />) },
  { element: <AdminRoute />, children: [{ path: '/admin/dashboard', element: show(<AdminDashboardPage />) }] },

  // Old customer URLs remain bookmark-safe and always land on the new namespace.
  { path: '/home', element: <LegacyPathRedirect to={storePaths.home} /> },
  { path: '/shop/:categoryName', element: <LegacyCategoryRedirect /> },
  { path: '/search', element: <LegacySearchRedirect /> },
  { path: '/product/:productId', element: <LegacyProductRedirect /> },
  { path: '/login', element: <LegacyPathRedirect to={storePaths.login} /> },
  { path: '/register', element: <LegacyPathRedirect to={storePaths.register} /> },
  { path: '/verify-email', element: <LegacyPathRedirect to={storePaths.verifyEmail} /> },
  { path: '/forgot-password', element: <LegacyPathRedirect to={storePaths.forgotPassword} /> },
  { path: '/account', element: <LegacyPathRedirect to={storePaths.account} /> },
  { path: '/cart', element: <LegacyPathRedirect to={storePaths.cart} /> },
  { path: '/checkout/success', element: <LegacyPathRedirect to={storePaths.checkoutSuccess} /> },
  { path: '/orders', element: <LegacyPathRedirect to={storePaths.orders} /> },
  { path: '/orders/:orderId', element: <LegacyOrderRedirect /> },
  { path: '*', element: show(<NotFoundPage />) },
])

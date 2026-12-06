import { lazy } from 'react'

export const HomePage = lazy(() => import('../pages/HomePage.jsx'))
export const CategoryPage = lazy(() => import('../pages/CategoryPage.jsx'))
export const SearchPage = lazy(() => import('../pages/SearchPage.jsx'))
export const CartPage = lazy(() => import('../pages/CartPage.jsx'))
export const ProductDetailsPage = lazy(() => import('../pages/ProductDetailsPage.jsx'))
export const LoginPage = lazy(() => import('../pages/AuthPages.jsx').then(page => ({ default: page.LoginPage })))
export const RegisterPage = lazy(() => import('../pages/AuthPages.jsx').then(page => ({ default: page.RegisterPage })))
export const VerifyEmailPage = lazy(() => import('../pages/AuthPages.jsx').then(page => ({ default: page.VerifyEmailPage })))
export const ForgotPasswordPage = lazy(() => import('../pages/AuthPages.jsx').then(page => ({ default: page.ForgotPasswordPage })))
export const AccountPage = lazy(() => import('../pages/AccountPage.jsx'))
export const WishlistPage = lazy(() => import('../pages/WishlistPage.jsx'))
export const AddressBookPage = lazy(() => import('../pages/AddressBookPage.jsx'))
export const CheckoutSuccessPage = lazy(() => import('../pages/CheckoutSuccessPage.jsx'))
export const OrdersPage = lazy(() => import('../pages/OrdersPage.jsx'))
export const OrderDetailsPage = lazy(() => import('../pages/OrderDetailsPage.jsx'))
export const AdminLoginPage = lazy(() => import('../pages/AdminLoginPage.jsx'))
export const AdminDashboardPage = lazy(() => import('../pages/AdminDashboardPage.jsx'))
export const NotFoundPage = lazy(() => import('../pages/NotFoundPage.jsx'))

export function RouteLoading() {
  return <div className="route-loading" role="status">Loading DigiCart…</div>
}

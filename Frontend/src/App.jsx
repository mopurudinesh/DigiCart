import { RouterProvider } from 'react-router-dom'
import { router } from './app/router.jsx'
import { AuthProvider } from './auth/AuthContext.jsx'
import { CartProvider } from './cart/CartProvider.jsx'
import { WishlistProvider } from './account/WishlistProvider.jsx'

export default function App() {
  return <AuthProvider><CartProvider><WishlistProvider><RouterProvider router={router} /></WishlistProvider></CartProvider></AuthProvider>
}

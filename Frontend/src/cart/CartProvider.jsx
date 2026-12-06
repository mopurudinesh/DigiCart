import { useCallback, useEffect, useMemo, useRef, useState } from 'react'
import { cartApi } from '../api/cartApi.js'
import { useAuth } from '../auth/useAuth.js'
import { CartContext } from './context.js'

const emptyCart = { items: [], subtotal: '0.00', shippingAmount: '0.00', platformFee: '0.00', gstAmount: '0.00', itemCount: 0, grandTotal: '0.00' }

export function CartProvider({ children }) {
  const { user, loading: authLoading, refresh: refreshAuth } = useAuth()
  const [cart, setCart] = useState(emptyCart)
  const [count, setCount] = useState(0)
  const [loadedUserId, setLoadedUserId] = useState(null)
  const [loading, setLoading] = useState(false)
  const [error, setError] = useState('')
  const mutationQueue = useRef(Promise.resolve())

  const refresh = useCallback(async () => {
    if (!user) return emptyCart
    setLoading(true); setError('')
    try {
      const next = await cartApi.getCart()
      setCart(next); setCount(next.itemCount); return next
    } catch (err) {
      setError(err.message || 'Could not load your cart.')
      if (err.status === 401) await refreshAuth()
      throw err
    }
    finally { setLoadedUserId(user.id); setLoading(false) }
  }, [user, refreshAuth])

  useEffect(() => {
    if (authLoading || !user) return
    const timer = window.setTimeout(() => refresh().catch(() => {}), 0)
    return () => window.clearTimeout(timer)
  }, [authLoading, user, refresh])

  const updateFromResponse = useCallback((next) => { setCart(next); setCount(next.itemCount); setLoadedUserId(user?.id ?? null); setError(''); return next }, [user])
  const enqueueMutation = useCallback((operation) => {
    const result = mutationQueue.current.then(operation, operation)
    mutationQueue.current = result.catch(() => {})
    return result.then(updateFromResponse).catch(async (err) => {
      if (err.status === 401) await refreshAuth()
      throw err
    })
  }, [updateFromResponse, refreshAuth])
  const addItem = useCallback((productId, variantId = null, quantity = 1) => enqueueMutation(() => cartApi.add(productId, variantId, quantity)), [enqueueMutation])
  const updateItem = useCallback((productId, variantIdOrQuantity, maybeQuantity) => {
    const variantId = maybeQuantity === undefined ? null : variantIdOrQuantity
    const quantity = maybeQuantity === undefined ? variantIdOrQuantity : maybeQuantity
    return enqueueMutation(() => variantId == null ? cartApi.update(productId,quantity) : cartApi.update(productId,variantId,quantity))
  }, [enqueueMutation])
  const removeItem = useCallback((productId, variantId = null) => enqueueMutation(() => cartApi.remove(productId, variantId)), [enqueueMutation])
  const cartReady = Boolean(user) && loadedUserId === user.id
  const visibleCart = cartReady ? cart : emptyCart
  const visibleCount = cartReady ? count : 0
  const visibleLoading = Boolean(user) && (loading || !cartReady)
  const visibleError = cartReady ? error : ''
  const value = useMemo(() => ({ cart: visibleCart, count: visibleCount, loading: visibleLoading, error: visibleError, refresh, addItem, updateItem, removeItem }),
    [visibleCart, visibleCount, visibleLoading, visibleError, refresh, addItem, updateItem, removeItem])

  return <CartContext.Provider value={value}>{children}</CartContext.Provider>
}

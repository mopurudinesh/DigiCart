import { useCallback, useEffect, useMemo, useState } from 'react'
import { useAuth } from '../auth/useAuth.js'
import { accountApi } from '../api/accountApi.js'
import { WishlistContext } from './wishlistContext.js'

export function WishlistProvider({ children }) {
  const { user, loading: authLoading } = useAuth()
  const [ids, setIds] = useState([])
  const [loadedUserId, setLoadedUserId] = useState(null)
  const [loading, setLoading] = useState(false)

  const refresh = useCallback(async () => {
    if (!user) { setIds([]); setLoadedUserId(null); return [] }
    setLoading(true)
    try {
      const products = await accountApi.wishlist()
      const next = products.map(product => product.id)
      setIds(next)
      setLoadedUserId(user.id)
      return next
    } finally { setLoading(false) }
  }, [user])

  useEffect(() => {
    if (authLoading) return undefined
    let active = true
    if (!user) return undefined
    const timer = window.setTimeout(() => {
      accountApi.wishlist().then(products => {
        if (active) { setIds(products.map(product => product.id)); setLoadedUserId(user.id) }
      }).catch(() => {
        if (active) { setIds([]); setLoadedUserId(user.id) }
      }).finally(() => { if (active) setLoading(false) })
      if (active) setLoading(true)
    }, 0)
    return () => { active = false; window.clearTimeout(timer) }
  }, [authLoading, user])

  const add = useCallback(async productId => {
    await accountApi.addWishlistItem(productId)
    setIds(current => current.includes(productId) ? current : [productId, ...current])
  }, [])
  const remove = useCallback(async productId => {
    await accountApi.removeWishlistItem(productId)
    setIds(current => current.filter(id => id !== productId))
  }, [])
  const currentIds = useMemo(() => user && loadedUserId === user.id ? ids : [], [user, loadedUserId, ids])
  const value = useMemo(() => ({ ids: currentIds, loading: Boolean(user) && (loading || loadedUserId !== user.id), has: id => currentIds.includes(id), add, remove, refresh }),
    [currentIds, loading, loadedUserId, user, add, remove, refresh])
  return <WishlistContext.Provider value={value}>{children}</WishlistContext.Provider>
}

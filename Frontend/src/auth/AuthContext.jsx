import { useCallback, useEffect, useMemo, useState } from 'react'
import { apiClient, ApiError } from '../api/client.js'
import { AuthContext } from './context.js'

export function AuthProvider({ children }) {
  const [user, setUser] = useState(null)
  const [loading, setLoading] = useState(true)
  const refresh = useCallback(async () => {
    try { await apiClient.ensureCsrf(); setUser(await apiClient.request('/users/me')) }
    catch (error) { if (error instanceof ApiError && error.status === 401) setUser(null); else setUser(null) }
    finally { setLoading(false) }
  }, [])
  useEffect(() => {
    let active = true
    async function initialize() {
      try { await apiClient.ensureCsrf(); const current = await apiClient.request('/users/me'); if (active) setUser(current) }
      catch { if (active) setUser(null) }
      finally { if (active) setLoading(false) }
    }
    initialize()
    return () => { active = false }
  }, [])
  const login = useCallback(async (values) => {
    await apiClient.ensureCsrf()
    const next = await apiClient.request('/auth/login', { method: 'POST', body: values })
    setUser(next); await apiClient.ensureCsrf(); return next
  }, [])
  const loginAdmin = useCallback(async (values) => {
    await apiClient.ensureCsrf()
    const next = await apiClient.request('/auth/admin/login', { method: 'POST', body: values })
    setUser(next); await apiClient.ensureCsrf(); return next
  }, [])
  const register = useCallback(async (values) => {
    await apiClient.ensureCsrf()
    return apiClient.request('/users/register', { method: 'POST', body: values })
  }, [])
  const logout = useCallback(async () => {
    await apiClient.ensureCsrf()
    await apiClient.request('/auth/logout', { method: 'POST' })
    setUser(null)
    await apiClient.ensureCsrf()
  }, [])
  const value = useMemo(() => ({ user, loading, login, loginAdmin, register, logout, refresh }), [user, loading, login, loginAdmin, register, logout, refresh])
  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>
}

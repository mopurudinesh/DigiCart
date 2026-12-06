import { useEffect, useState } from 'react'
import { Alert, Box, Button, CircularProgress, Container, Paper, Stack, TextField, Typography } from '@mui/material'
import AddRounded from '@mui/icons-material/AddRounded'
import ArrowBackRounded from '@mui/icons-material/ArrowBackRounded'
import DeleteOutlineRounded from '@mui/icons-material/DeleteOutlineRounded'
import HomeOutlined from '@mui/icons-material/HomeOutlined'
import { Link as RouterLink } from 'react-router-dom'
import { accountApi } from '../api/accountApi.js'
import { usePageMetadata } from '../hooks/usePageMetadata.js'
import { storePaths } from '../app/storePaths.js'
import StoreHeader from '../components/layout/StoreHeader.jsx'
import StoreFooter from '../components/layout/StoreFooter.jsx'

const blankAddress = { label: 'Home', recipientName: '', phoneNumber: '', addressLine1: '', addressLine2: '', city: '', state: '', postalCode: '', country: 'India' }

export default function AddressBookPage() {
  usePageMetadata('Saved addresses | DigiCart', 'Manage your saved DigiCart delivery addresses.', { noIndex: true })
  const [addresses, setAddresses] = useState([])
  const [form, setForm] = useState(null)
  const [loading, setLoading] = useState(true)
  const [saving, setSaving] = useState(false)
  const [busyId, setBusyId] = useState(null)
  const [error, setError] = useState('')
  const [notice, setNotice] = useState('')

  async function load() {
    setLoading(true); setError('')
    try { setAddresses(await accountApi.addresses()) }
    catch (err) { setError(err.message || 'Saved addresses could not be loaded.') }
    finally { setLoading(false) }
  }
  useEffect(() => { let active = true; accountApi.addresses().then(items => { if (active) setAddresses(items) }).catch(err => { if (active) setError(err.message || 'Saved addresses could not be loaded.') }).finally(() => { if (active) setLoading(false) }); return () => { active = false } }, [])

  function update(field, value) { setForm(current => ({ ...current, [field]: value })) }
  async function submit(event) {
    event.preventDefault(); setSaving(true); setError(''); setNotice('')
    try {
      const saved = form.id ? await accountApi.updateAddress(form.id, form) : await accountApi.addAddress(form)
      setAddresses(current => form.id ? current.map(item => item.id === saved.id ? saved : item) : [saved, ...current])
      setForm(null); setNotice(form.id ? 'Address updated.' : 'Address saved.')
    } catch (err) { setError(err.message || 'Address could not be saved.') }
    finally { setSaving(false) }
  }
  async function setDefault(address) {
    setBusyId(address.id); setError(''); setNotice('')
    try { const saved = await accountApi.setDefaultAddress(address.id); setAddresses(current => current.map(item => ({ ...item, defaultAddress: item.id === saved.id }))); setNotice('Default address updated.') }
    catch (err) { setError(err.message || 'Default address could not be changed.') }
    finally { setBusyId(null) }
  }
  async function remove(address) {
    setBusyId(address.id); setError(''); setNotice('')
    try { await accountApi.deleteAddress(address.id); setAddresses(current => current.filter(item => item.id !== address.id)); setNotice('Address removed.') }
    catch (err) { setError(err.message || 'Address could not be removed.') }
    finally { setBusyId(null) }
  }

  return <Box className="page-shell"><StoreHeader /><Container maxWidth="md" className="account-subpage-content">
    <Button component={RouterLink} to={storePaths.account} startIcon={<ArrowBackRounded />}>My account</Button>
    <Box className="account-subpage-heading"><Typography className="account-eyebrow">YOUR DIGICART</Typography><Typography component="h1" variant="h4">Saved addresses</Typography><Typography color="text.secondary">Keep your delivery details ready for checkout.</Typography></Box>
    {error && <Alert severity="error" sx={{ mb: 2 }} action={!form ? <Button color="inherit" onClick={load}>Retry</Button> : undefined}>{error}</Alert>}
    {notice && <Alert severity="success" sx={{ mb: 2 }} onClose={() => setNotice('')}>{notice}</Alert>}
    <Stack spacing={1.5} className="address-list">
      {loading && <Box className="catalog-loading"><CircularProgress aria-label="Loading saved addresses" /></Box>}
      {!loading && addresses.map(address => <Paper key={address.id} elevation={0} className="address-card">
        <Stack direction={{ xs: 'column', sm: 'row' }} justifyContent="space-between" gap={1.5}>
          <Box><Stack direction="row" spacing={1} alignItems="center"><HomeOutlined color="primary" /><Typography fontWeight={750}>{address.label}</Typography>{address.defaultAddress && <span className="address-default-badge">DEFAULT</span>}</Stack>
            <Typography fontWeight={650} sx={{ mt: 1 }}>{address.recipientName} · {address.phoneNumber}</Typography>
            <Typography color="text.secondary">{address.addressLine1}{address.addressLine2 ? `, ${address.addressLine2}` : ''}</Typography>
            <Typography color="text.secondary">{address.city}, {address.state} {address.postalCode}, {address.country}</Typography></Box>
          <Stack direction="row" alignItems="flex-start" spacing={.5}>
            {!address.defaultAddress && <Button size="small" disabled={busyId === address.id} onClick={() => setDefault(address)}>Set default</Button>}
            <Button size="small" color="inherit" onClick={() => { setForm({ ...address }); setError('') }}>Edit</Button>
            <Button size="small" color="error" disabled={busyId === address.id} onClick={() => remove(address)} startIcon={<DeleteOutlineRounded />}>Delete</Button>
          </Stack>
        </Stack>
      </Paper>)}
    </Stack>
    {!form && <Button variant="outlined" startIcon={<AddRounded />} onClick={() => { setForm({ ...blankAddress }); setError('') }} sx={{ mt: 2 }}>Add address</Button>}
    {form && <Paper component="form" elevation={0} className="address-form" onSubmit={submit}>
      <Stack direction="row" alignItems="center" justifyContent="space-between"><Box><Typography className="account-eyebrow">ADDRESS BOOK</Typography><Typography component="h2" variant="h5">{form.id ? 'Edit address' : 'Add a new address'}</Typography></Box><Button color="inherit" onClick={() => setForm(null)}>Cancel</Button></Stack>
      <Box className="address-form-grid">
        <TextField label="Address label" value={form.label} onChange={event => update('label', event.target.value)} inputProps={{ maxLength: 40 }} required />
        <TextField label="Recipient name" value={form.recipientName} onChange={event => update('recipientName', event.target.value)} autoComplete="name" inputProps={{ maxLength: 120 }} required />
        <TextField label="Phone number" type="tel" value={form.phoneNumber} onChange={event => update('phoneNumber', event.target.value)} autoComplete="tel" inputProps={{ maxLength: 20 }} required />
        <TextField label="Address line 1" value={form.addressLine1} onChange={event => update('addressLine1', event.target.value)} autoComplete="address-line1" inputProps={{ maxLength: 180 }} required />
        <TextField label="Address line 2 (optional)" value={form.addressLine2 || ''} onChange={event => update('addressLine2', event.target.value)} autoComplete="address-line2" inputProps={{ maxLength: 180 }} />
        <TextField label="City" value={form.city} onChange={event => update('city', event.target.value)} autoComplete="address-level2" inputProps={{ maxLength: 100 }} required />
        <TextField label="State" value={form.state} onChange={event => update('state', event.target.value)} autoComplete="address-level1" inputProps={{ maxLength: 100 }} required />
        <TextField label="PIN / postal code" value={form.postalCode} onChange={event => update('postalCode', event.target.value)} autoComplete="postal-code" inputProps={{ maxLength: 20 }} required />
        <TextField label="Country" value={form.country} onChange={event => update('country', event.target.value)} autoComplete="country-name" inputProps={{ maxLength: 80 }} required />
      </Box>
      <Button type="submit" variant="contained" disabled={saving}>{saving ? 'Saving…' : form.id ? 'Save changes' : 'Save address'}</Button>
    </Paper>}
  </Container><StoreFooter /></Box>
}

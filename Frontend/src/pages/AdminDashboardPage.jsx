import { useCallback, useEffect, useState } from 'react'
import { Alert, AppBar, Avatar, Box, Button, Card, CardContent, Chip, CircularProgress, Container, Dialog, DialogActions, DialogContent, DialogTitle, Divider, Drawer, FormControl, IconButton, InputLabel, MenuItem, Paper, Select, Snackbar, Stack, Table, TableBody, TableCell, TableHead, TableRow, TextField, Toolbar, Tooltip, Typography } from '@mui/material'
import DashboardOutlined from '@mui/icons-material/DashboardOutlined'
import Inventory2Outlined from '@mui/icons-material/Inventory2Outlined'
import PeopleAltOutlined from '@mui/icons-material/PeopleAltOutlined'
import QueryStatsOutlined from '@mui/icons-material/QueryStatsOutlined'
import StorefrontOutlined from '@mui/icons-material/StorefrontOutlined'
import CategoryOutlined from '@mui/icons-material/CategoryOutlined'
import SellOutlined from '@mui/icons-material/SellOutlined'
import PaymentsOutlined from '@mui/icons-material/PaymentsOutlined'
import ReceiptLongOutlined from '@mui/icons-material/ReceiptLongOutlined'
import RateReviewOutlined from '@mui/icons-material/RateReviewOutlined'
import SettingsOutlined from '@mui/icons-material/SettingsOutlined'
import AddRounded from '@mui/icons-material/AddRounded'
import EditOutlined from '@mui/icons-material/EditOutlined'
import DeleteOutlineRounded from '@mui/icons-material/DeleteOutlineRounded'
import LogoutRounded from '@mui/icons-material/LogoutRounded'
import RefreshRounded from '@mui/icons-material/RefreshRounded'
import MenuRounded from '@mui/icons-material/MenuRounded'
import { useNavigate } from 'react-router-dom'
import { useAuth } from '../auth/useAuth.js'
import { apiClient } from '../api/client.js'
import { formatCurrency } from '../utils/currency.js'
import BrandLogo from '../components/brand/BrandLogo.jsx'

const drawerWidth = 244
const reportDefaults = (() => {
  const today = new Date()
  return { date: today.toLocaleDateString('en-CA', { timeZone: 'Asia/Kolkata' }), year: today.getFullYear(), month: today.getMonth() + 1 }
})()
const sections = [
  { id: 'overview', title: 'Overview', icon: <DashboardOutlined /> },
  { id: 'products', title: 'Products', group: 'CATALOG', icon: <Inventory2Outlined /> },
  { id: 'categories', title: 'Categories', group: 'CATALOG', icon: <CategoryOutlined /> },
  { id: 'brands', title: 'Brands', group: 'CATALOG', icon: <StorefrontOutlined /> },
  { id: 'inventory', title: 'Inventory', group: 'OPERATIONS', icon: <Inventory2Outlined /> },
  { id: 'orders', title: 'Orders', group: 'OPERATIONS', icon: <ReceiptLongOutlined /> },
  { id: 'payments', title: 'Payments', group: 'OPERATIONS', icon: <PaymentsOutlined /> },
  { id: 'discounts', title: 'Discounts', group: 'OPERATIONS', icon: <SellOutlined /> },
  { id: 'reviews', title: 'Reviews', group: 'OPERATIONS', icon: <RateReviewOutlined /> },
  { id: 'customers', title: 'Customers', group: 'RELATIONSHIPS', icon: <PeopleAltOutlined /> },
  { id: 'reports', title: 'Business reports', group: 'ANALYTICS', icon: <QueryStatsOutlined /> },
  { id: 'settings', title: 'Settings', group: 'SYSTEM', icon: <SettingsOutlined /> },
]
const blankProduct = { name: '', sku: '', brand: '', description: '', price: '', originalPrice: '', stock: '', categoryId: '', imageUrls: '', videoUrl: '', attributes: {}, customSpecifications: [], dimensions: [], existingVariants: [], variants: [] }
const blankCategory = { name: '', description: '', imageUrl: '', parentId: '', displayOrder: '0', active: true, attributes: [] }
const blankBrand = { name: '', description: '', logoUrl: '', active: true }

function adminLoadError(error, fallback) {
  if (error?.status === 404) {
    const path = error.path ? ` (${error.path})` : ''
    return `The admin API route was not found${path}. Restart the DigiCart backend and confirm it is using port 8080, then refresh.`
  }
  return error?.message || fallback
}

function specificationKey(label) {
  return String(label || '').trim().toLowerCase().replace(/[^a-z0-9]+/g, '_').replace(/^_+|_+$/g, '').slice(0, 60)
}

function specificationLabel(key) {
  return String(key || '').split('_').filter(Boolean).map(part => part.charAt(0).toUpperCase() + part.slice(1)).join(' ')
}

export default function AdminDashboardPage() {
  const { user, logout } = useAuth()
  const navigate = useNavigate()
  const [section, setSection] = useState('overview')
  const [products, setProducts] = useState([])
  const [categories, setCategories] = useState([])
  const [brands, setBrands] = useState([])
  const [coupons, setCoupons] = useState([])
  const [customers, setCustomers] = useState([])
  const [customerSearch,setCustomerSearch]=useState('')
  const [customerOrders,setCustomerOrders]=useState({items:[],page:0,size:10,totalElements:0,totalPages:0})
  const [reviewsPage, setReviewsPage] = useState({ items: [], page: 0, size: 20, totalElements: 0, totalPages: 0 })
  const [reviewsPageNumber, setReviewsPageNumber] = useState(0)
  const [ordersPage, setOrdersPage] = useState({ items: [], page: 0, size: 20, totalElements: 0, totalPages: 0 })
  const [ordersPageNumber, setOrdersPageNumber] = useState(0)
  const [orderSearch, setOrderSearch] = useState('')
  const [orderPaymentFilter, setOrderPaymentFilter] = useState('')
  const [orderFulfillmentFilter, setOrderFulfillmentFilter] = useState('')
  const [selectedOrder, setSelectedOrder] = useState(null)
  const [orderNote, setOrderNote] = useState('')
  const [paymentsPage, setPaymentsPage] = useState({ items: [], page: 0, size: 20, totalElements: 0, totalPages: 0 })
  const [storeSettings,setStoreSettings]=useState(null)
  const [paymentsPageNumber, setPaymentsPageNumber] = useState(0)
  const [paymentSearch, setPaymentSearch] = useState('')
  const [paymentStatusFilter, setPaymentStatusFilter] = useState('')
  const [report, setReport] = useState(null)
  const [dashboard, setDashboard] = useState(null)
  const [dashboardStartDate, setDashboardStartDate] = useState(() => shiftIsoDate(reportDefaults.date, -29))
  const [dashboardEndDate, setDashboardEndDate] = useState(reportDefaults.date)
  const [appliedDashboardRange, setAppliedDashboardRange] = useState(() => ({startDate:shiftIsoDate(reportDefaults.date,-29),endDate:reportDefaults.date}))
  const [reportType, setReportType] = useState('overall')
  const [reportDate, setReportDate] = useState(reportDefaults.date)
  const [reportYear, setReportYear] = useState(reportDefaults.year)
  const [reportMonth, setReportMonth] = useState(reportDefaults.month)
  const [loading, setLoading] = useState(false)
  const [error, setError] = useState('')
  const [toast, setToast] = useState('')
  const [productDialog, setProductDialog] = useState(false)
  const [productForm, setProductForm] = useState(blankProduct)
  const [saving, setSaving] = useState(false)
  const [deactivateTarget, setDeactivateTarget] = useState(null)
  const [categoryDialog, setCategoryDialog] = useState(false)
  const [categoryForm, setCategoryForm] = useState(blankCategory)
  const [categoryDeleteTarget, setCategoryDeleteTarget] = useState(null)
  const [brandDialog, setBrandDialog] = useState(false)
  const [brandForm, setBrandForm] = useState(blankBrand)
  const [brandDeleteTarget, setBrandDeleteTarget] = useState(null)
  const [catalogSaving, setCatalogSaving] = useState(false)
  const [customerId, setCustomerId] = useState('')
  const [customer, setCustomer] = useState(null)
  const [customerDialog, setCustomerDialog] = useState(false)
  const [customerForm, setCustomerForm] = useState(null)
  const [variantTarget, setVariantTarget] = useState(null)
  const [inventoryHistory, setInventoryHistory] = useState({items:[],page:0,size:50,totalElements:0,totalPages:0})
  const [inventorySearch, setInventorySearch] = useState('')
  const [inventoryTarget, setInventoryTarget] = useState(null)
  const [inventoryForm, setInventoryForm] = useState({variantId:'',quantityDelta:'',reason:''})
  const [mobileNavOpen, setMobileNavOpen] = useState(false)
  const [sidebarCollapsed, setSidebarCollapsed] = useState(false)
  const [productSearch, setProductSearch] = useState('')
  const [productPageNumber,setProductPageNumber]=useState(0)
  const [productPageData,setProductPageData]=useState({size:20,totalElements:0,totalPages:0})
  const [productCategoryFilter,setProductCategoryFilter]=useState('')
  const [productBrandFilter,setProductBrandFilter]=useState('')
  const [productActiveFilter,setProductActiveFilter]=useState('')
  const sidebarSize = sidebarCollapsed ? 76 : drawerWidth

  const loadProducts = useCallback(async () => {
    const query=new URLSearchParams({page:String(productPageNumber),size:'20',search:productSearch,brand:productBrandFilter})
    if(productCategoryFilter)query.set('categoryId',productCategoryFilter)
    if(productActiveFilter)query.set('active',productActiveFilter)
    const result = await apiClient.adminRequest(`/products?${query}`)
    setProducts(result.items || [])
    setProductPageData(result)
  }, [productActiveFilter,productBrandFilter,productCategoryFilter,productPageNumber,productSearch])
  const loadReport = useCallback(async () => {
    let path = '/business/overall'
    if (reportType === 'daily') path = `/business/daily?date=${encodeURIComponent(reportDate)}`
    if (reportType === 'monthly') path = `/business/monthly?year=${reportYear}&month=${reportMonth}`
    if (reportType === 'yearly') path = `/business/yearly?year=${reportYear}`
    setReport(await apiClient.adminRequest(path))
  }, [reportDate, reportMonth, reportType, reportYear])
  const loadDashboard = useCallback(async () => {
    const query=new URLSearchParams(appliedDashboardRange)
    setDashboard(await apiClient.adminRequest(`/dashboard?${query.toString()}`))
  }, [appliedDashboardRange])
  function applyDashboardRange() {
    if(!dashboardStartDate||!dashboardEndDate||dashboardStartDate>dashboardEndDate) {
      setError('Choose a valid start and end date.'); return
    }
    setError('')
    setAppliedDashboardRange({startDate:dashboardStartDate,endDate:dashboardEndDate})
  }
  const loadOrders = useCallback(async () => {
    const query = new URLSearchParams({ page: String(ordersPageNumber), size: '20', search: orderSearch,
      paymentStatus: orderPaymentFilter, fulfillmentStatus: orderFulfillmentFilter })
    setOrdersPage(await apiClient.adminRequest(`/orders?${query.toString()}`))
  }, [orderFulfillmentFilter, orderPaymentFilter, orderSearch, ordersPageNumber])
  const loadPayments = useCallback(async () => {
    const query = new URLSearchParams({ page: String(paymentsPageNumber), size: '20', search: paymentSearch, status: paymentStatusFilter })
    setPaymentsPage(await apiClient.adminRequest(`/payments?${query.toString()}`))
  }, [paymentSearch, paymentStatusFilter, paymentsPageNumber])

  const refresh = useCallback(async () => {
    setLoading(true); setError('')
    try {
      if (['products','categories','brands','inventory','discounts'].includes(section)) {
        const [categoryRows,brandRows]=await Promise.all([apiClient.adminRequest('/categories'),apiClient.adminRequest('/brands'),loadProducts()])
        setCategories(categoryRows); setBrands(brandRows)
        if(section==='discounts')setCoupons(await apiClient.adminRequest('/coupons'))
        if(section==='inventory') { const [history,settings]=await Promise.all([apiClient.adminRequest(`/inventory/adjustments?page=0&size=50&search=${encodeURIComponent(inventorySearch)}`),apiClient.adminRequest('/settings/store')]);setInventoryHistory(history);setStoreSettings(settings) }
      }
      else if (section === 'customers') { const query=new URLSearchParams({page:'0',size:'50',search:customerSearch});const result = await apiClient.adminRequest(`/users?${query}`); setCustomers(result.items || []) }
      else if (section === 'reviews') setReviewsPage(await apiClient.adminRequest(`/reviews?page=${reviewsPageNumber}&size=20`))
      else if (section === 'orders') await loadOrders()
      else if (section === 'payments') await loadPayments()
      else if (section === 'reports') await loadReport()
      else if (section === 'overview') await loadDashboard()
      else if (section === 'settings') setStoreSettings(await apiClient.adminRequest('/settings/store'))
    } catch (err) { setError(adminLoadError(err, 'Could not load admin data.')) }
    finally { setLoading(false) }
  }, [customerSearch, inventorySearch, loadDashboard, loadOrders, loadPayments, loadProducts, loadReport, reviewsPageNumber, section])
  useEffect(() => { const timer=window.setTimeout(()=>refresh(),0); return ()=>window.clearTimeout(timer) }, [refresh])

  async function signOut() { try { await logout() } finally { navigate('/admin/login', { replace: true }) } }
  async function saveProduct(event) {
    event.preventDefault(); setSaving(true); setError('')
    const editing=Boolean(productForm.id)
    const attributes = { ...(productForm.attributes || {}) }
    for (const item of productForm.customSpecifications || []) {
      const key = specificationKey(item.label)
      const value = String(item.value || '').trim()
      if (key && value) attributes[key] = value
    }
    const payload = { name: productForm.name.trim(), sku: productForm.sku.trim() || null, brand: productForm.brand || null, description: productForm.description.trim(), price: Number(productForm.price), originalPrice: productForm.originalPrice ? Number(productForm.originalPrice) : null, categoryId: Number(productForm.categoryId), imageUrls: productForm.imageUrls.split(/\r?\n/).map(value => value.trim()).filter(Boolean), videoUrl: productForm.videoUrl?.trim() || null, attributes }
    if (!editing) payload.stock=Number(productForm.stock || 0)
    if (productForm.variants.length) payload.variants=productForm.variants.map(variant => ({ options: variant.options, sku: variant.sku?.trim()||null, stock: Number(variant.stock || 0), price: variant.price ? Number(variant.price) : null, description: variant.description || null, imageUrl: variant.imageUrl || null }))
    try { await apiClient.adminRequest(editing?`/products/${productForm.id}`:'/products/add', { method: editing?'PUT':'POST', body: payload }); setProductDialog(false); setProductForm(blankProduct); setToast(editing?'Product changes saved.':'Product added to the catalog.'); await refresh() }
    catch (err) { setError(err.message || 'Could not add the product.') }
    finally { setSaving(false) }
  }
  function editProduct(product) {
    const category=categories.find(item=>String(item.id)===String(product.categoryId))
    const categoryKeys=new Set((category?.attributes||[]).filter(field=>!field.variantDimension).map(field=>field.key))
    const productAttributes=product.attributes||{}
    const categoryAttributes=Object.fromEntries(Object.entries(productAttributes).filter(([key])=>categoryKeys.has(key)))
    const customSpecifications=Object.entries(productAttributes).filter(([key])=>!categoryKeys.has(key)).map(([key,value])=>({label:specificationLabel(key),value}))
    const inferredDimensions=new Map()
    for(const variant of product.variants||[]) for(const [name,value] of Object.entries(variant.options||{})) {
      if(!inferredDimensions.has(name))inferredDimensions.set(name,[])
      if(value&&!inferredDimensions.get(name).includes(value))inferredDimensions.get(name).push(value)
    }
    const dimensions=inferredDimensions.size?[...inferredDimensions].map(([name,values])=>({name,valuesText:values.join(', ')})):(category?.attributes||[]).filter(field=>field.variantDimension).map(field=>({name:field.label,valuesText:(field.options||[]).join(', ')}))
    setProductForm({id:product.id,name:product.name,sku:product.sku||'',brand:product.brand||'',description:product.description||'',price:String(product.price),originalPrice:product.originalPrice==null?'':String(product.originalPrice),stock:String(product.stock),categoryId:String(product.categoryId),imageUrls:(product.imageUrls||[]).join('\n'),videoUrl:product.videoUrl||'',attributes:categoryAttributes,customSpecifications,dimensions,existingVariants:product.variants||[],variants:[]})
    setProductDialog(true)
  }
  async function saveCategory(event) {
    event.preventDefault(); setCatalogSaving(true); setError('')
    const editing=Boolean(categoryForm.id)
    const payload={name:categoryForm.name.trim(),description:categoryForm.description.trim()||null,imageUrl:categoryForm.imageUrl.trim()||null,parentId:categoryForm.parentId?Number(categoryForm.parentId):null,displayOrder:Number(categoryForm.displayOrder||0),active:categoryForm.active,attributes:(categoryForm.attributes||[]).map((item,index)=>({key:(item.key||item.label||'').trim().toLowerCase().replace(/[^a-z0-9]+/g,'_').replace(/^_|_$/g,''),label:item.label.trim(),type:item.type,required:Boolean(item.required),filterable:Boolean(item.filterable),unit:item.unit||null,options:['SELECT','MULTI_SELECT'].includes(item.type)?String(item.optionsText||'').split(',').map(value=>value.trim()).filter(Boolean):[],variantDimension:Boolean(item.variantDimension),displayOrder:index}))}
    try { await apiClient.adminRequest(editing?`/categories/${categoryForm.id}`:'/categories',{method:editing?'PUT':'POST',body:payload});setCategoryDialog(false);setCategoryForm(blankCategory);setToast(editing?'Category saved.':'Category created.');await refresh() }
    catch(err){setError(err.message||'Could not save this category.')} finally{setCatalogSaving(false)}
  }
  async function deleteCategory() {
    if(!categoryDeleteTarget)return
    setCatalogSaving(true); setError('')
    try { await apiClient.adminRequest(`/categories/${categoryDeleteTarget.id}/permanent`,{method:'DELETE'});setCategoryDeleteTarget(null);setToast('Category deleted.');await refresh() }
    catch(err){setError(err.message||'Could not delete this category.')}
    finally{setCatalogSaving(false)}
  }
  async function saveBrand(event) {
    event.preventDefault();setCatalogSaving(true);setError('')
    const editing=Boolean(brandForm.id)
    const payload={name:brandForm.name.trim(),description:brandForm.description.trim()||null,logoUrl:brandForm.logoUrl.trim()||null,active:brandForm.active}
    try { await apiClient.adminRequest(editing?`/brands/${brandForm.id}`:'/brands',{method:editing?'PUT':'POST',body:payload});setBrandDialog(false);setBrandForm(blankBrand);setToast(editing?'Brand saved.':'Brand created.');await refresh() }
    catch(err){setError(err.message||'Could not save this brand.')} finally{setCatalogSaving(false)}
  }
  async function setBrandStatus(brand) {
    try { await apiClient.adminRequest(`/brands/${brand.id}/status`,{method:'PATCH',body:{active:!brand.active}});setToast(brand.active?'Brand disabled.':'Brand enabled.');await refresh() }
    catch(err){setError(err.message||'Could not update this brand.')}
  }
  async function deleteBrand() {
    if(!brandDeleteTarget)return
    setCatalogSaving(true);setError('')
    try { await apiClient.adminRequest(`/brands/${brandDeleteTarget.id}`,{method:'DELETE'});setBrandDeleteTarget(null);setToast('Brand deleted.');await refresh() }
    catch(err){setError(err.message||'Could not delete this brand.')}
    finally{setCatalogSaving(false)}
  }
  async function saveInventoryAdjustment(event) {
    event.preventDefault()
    const payload={productId:inventoryTarget.id,variantId:inventoryForm.variantId?Number(inventoryForm.variantId):null,quantityDelta:Number(inventoryForm.quantityDelta),reason:inventoryForm.reason.trim()}
    try { await apiClient.adminRequest('/inventory/adjustments',{method:'POST',body:payload});setInventoryTarget(null);setToast('Stock adjustment recorded.');await refresh() }
    catch(err){setError(err.message||'Could not adjust inventory.')}
  }
  async function deactivateProduct() {
    if (!deactivateTarget) return
    try { await apiClient.adminRequest(`/products/delete/${deactivateTarget.id}`, { method: 'DELETE' }); setToast('Product deactivated; order history was preserved.'); setDeactivateTarget(null); await refresh() }
    catch (err) { setError(err.message || 'Could not deactivate this product.') }
  }
  async function findCustomer(event) {
    event.preventDefault(); setError('')
    try { await openCustomer(customerId) }
    catch (err) { setError(err.message || 'Customer was not found.') }
  }
  async function openCustomer(id) {
    const result=await apiClient.adminRequest(`/user/getbyid/${encodeURIComponent(id)}`)
    if(result.role!=='CUSTOMER')throw new Error('This account is not a customer.')
    setCustomer(result);setCustomerForm({firstName:result.firstName,lastName:result.lastName,email:result.email,enabled:result.enabled})
    setCustomerOrders(await apiClient.adminRequest(`/users/${result.id}/orders?page=0&size=10`));setCustomerId(String(result.id));setCustomerDialog(true)
  }
  async function saveCustomer(event) {
    event.preventDefault()
    try { const updated = await apiClient.adminRequest(`/user/modify/${customer.id}`, { method: 'PUT', body: customerForm }); setCustomer(updated); setCustomerDialog(false); setToast('Customer profile updated.'); await refresh() }
    catch (err) { setError(err.message || 'Could not update this customer.') }
  }
  async function setReviewVisibility(review, visible) {
    try {
      const updated = await apiClient.adminRequest(`/reviews/${review.id}`, { method: 'PATCH', body: { visible } })
      setReviewsPage(current => ({ ...current, items: current.items.map(item => item.id === updated.id ? updated : item) }))
      setToast(visible ? 'Review restored to the storefront.' : 'Review hidden from the storefront.')
    } catch (err) { setError(err.message || 'Could not update this review.') }
  }
  async function updateOrderFulfillment(order, status) {
    try {
      const updated = await apiClient.adminRequest(`/orders/${order.orderId}/fulfillment`, {
        method: 'PATCH', body: { status, note: orderNote.trim() || null },
      })
      setSelectedOrder(updated); setOrderNote(''); setToast(`Order #${order.orderId} marked ${status.toLowerCase()}.`)
      await loadOrders()
    } catch (err) { setError(err.message || 'Could not update order fulfillment.') }
  }
  async function saveCoupon(request) {
    try { await apiClient.adminRequest('/coupons',{method:'POST',body:request});setToast('Coupon created.');await refresh();return true }
    catch(err){setError(err.message||'Could not create the coupon.');return false}
  }
  async function toggleCoupon(coupon) {
    try { await apiClient.adminRequest(`/coupons/${coupon.id}/status`,{method:'PATCH',body:{active:!coupon.active}});setToast(coupon.active?'Coupon disabled.':'Coupon enabled.');await refresh() }
    catch(err){setError(err.message||'Could not update this coupon.')}
  }
  async function saveStoreSettings(form) {
    try { const result=await apiClient.adminRequest('/settings/store',{method:'PUT',body:form});setStoreSettings(result);setToast('Store preferences saved.');return true }
    catch(err){setError(err.message||'Could not save store preferences.');return false}
  }
  async function openOrder(order) {
    try { setSelectedOrder(await apiClient.adminRequest(`/orders/${order.orderId}`)) }
    catch (err) { setError(err.message || 'Could not load this order.') }
  }
  async function requestOrderRefund(order) {
    if (!window.confirm(`Request a full refund of ${formatCurrency(Number(order.totalAmount || 0))} for order #${order.orderId}? This will contact Razorpay and cannot be undone.`)) return
    try {
      const result = await apiClient.adminRequest(`/orders/${order.orderId}/refund`, { method: 'POST' })
      setToast(result.message || `Refund status: ${result.status}.`)
      await openOrder(order); await loadOrders()
    } catch (err) { setError(err.message || 'Could not request this refund.') }
  }
  async function cancelPendingOrder(order) {
    if(!window.confirm(`Check and close pending checkout #${order.orderId}? If Razorpay already captured payment, DigiCart will keep the order paid instead of cancelling it.`))return
    try { const result=await apiClient.adminRequest(`/orders/${order.orderId}/cancel-pending`,{method:'POST'});setSelectedOrder(result);setToast(`Checkout #${order.orderId}: ${result.paymentStatus}.`);await loadOrders() }
    catch(err){setError(err.message||'Could not reconcile or close this checkout.')}
  }

  const navigationItems = sections.map((item, index) => <Box key={item.id}>
    {item.group && sections[index - 1]?.group !== item.group && <Typography className="admin-sidebar-label admin-sidebar-group-label">{item.group}</Typography>}
    <Tooltip title={sidebarCollapsed ? item.title : ''} placement="right" disableHoverListener={!sidebarCollapsed}><Button aria-current={section === item.id ? 'page' : undefined} onClick={() => { setSection(item.id); setError(''); setMobileNavOpen(false) }} startIcon={item.icon} className={`admin-nav-item${section === item.id ? ' selected' : ''}`}><span className="admin-nav-label">{item.title}</span></Button></Tooltip>
  </Box>)
  const filteredProducts = products

  return <Box className={`admin-app-shell${sidebarCollapsed ? ' admin-sidebar-collapsed' : ''}`}><AppBar position="fixed" elevation={0} className="admin-topbar" sx={{ zIndex: theme => theme.zIndex.drawer + 1 }}><Toolbar className="admin-toolbar"><IconButton aria-label="Open admin navigation" onClick={()=>setMobileNavOpen(true)} className="admin-mobile-menu"><MenuRounded /></IconButton><IconButton aria-label={sidebarCollapsed ? 'Expand sidebar' : 'Collapse sidebar'} onClick={() => setSidebarCollapsed(value => !value)} className="admin-sidebar-toggle"><MenuRounded /></IconButton><Box className="admin-brand"><BrandLogo className="admin-brand-image" /><Chip size="small" label="ADMIN" /></Box><Box sx={{ flexGrow: 1 }} /><Button href="/" target="_blank" rel="noreferrer" startIcon={<StorefrontOutlined />} className="admin-store-link">View storefront</Button><Divider orientation="vertical" flexItem sx={{ mx: 1.5 }} /><Avatar className="admin-avatar">{user?.firstName?.[0]}</Avatar><Box className="admin-identity"><Typography variant="body2" fontWeight={700}>{user?.firstName} {user?.lastName}</Typography><Typography variant="caption" color="text.secondary">Administrator</Typography></Box><IconButton aria-label="Sign out of admin" onClick={signOut}><LogoutRounded /></IconButton></Toolbar></AppBar>
    <Drawer variant="permanent" className={`admin-sidebar${sidebarCollapsed ? ' collapsed' : ''}`} PaperProps={{ className: 'admin-sidebar-paper' }}><Toolbar /><Typography className="admin-sidebar-label">WORKSPACE</Typography><Stack spacing={.4} className="admin-sidebar-navigation">{navigationItems}</Stack><Box sx={{ flexGrow: 1 }} /><Typography className="admin-sidebar-foot">Private administrator area</Typography></Drawer>
    <Drawer variant="temporary" open={mobileNavOpen} onClose={()=>setMobileNavOpen(false)} className="admin-mobile-drawer" PaperProps={{ className: 'admin-sidebar-paper' }}><Toolbar /><Typography className="admin-sidebar-label">WORKSPACE</Typography><Stack spacing={.4} className="admin-sidebar-navigation">{navigationItems}</Stack><Box sx={{ flexGrow: 1 }} /><Typography className="admin-sidebar-foot">Private administrator area</Typography></Drawer>
    <Box component="main" className="admin-main" sx={{ ml: `${sidebarSize}px` }}><Container maxWidth="xl" className="admin-content"><Stack direction="row" justifyContent="space-between" alignItems="flex-end" className="admin-page-heading"><Box><Typography className="eyebrow">DIGICART MANAGEMENT</Typography><Typography component="h1" className="admin-page-title">{sections.find(item => item.id === section)?.title}</Typography><Typography color="text.secondary">{sectionSubtitle(section)}</Typography></Box><Button onClick={refresh} startIcon={<RefreshRounded />} disabled={loading}>Refresh</Button></Stack>
      {error && <Alert severity="error" sx={{ mb: 2 }} onClose={() => setError('')}>{error}</Alert>}
      {loading ? <Box className="admin-loading"><CircularProgress /></Box> : <>
        {section === 'overview' && <DashboardOverview data={dashboard} startDate={dashboardStartDate} endDate={dashboardEndDate} onStartDate={setDashboardStartDate} onEndDate={setDashboardEndDate} onApplyRange={applyDashboardRange} onManageProducts={()=>setSection('products')} />}
        {section === 'reports' && <ReportPanel report={report} type={reportType} setType={setReportType} date={reportDate} setDate={setReportDate} year={reportYear} setYear={setReportYear} month={reportMonth} setMonth={setReportMonth} />}
        {section === 'products' && <Paper className="admin-section-card"><Stack direction={{ xs: 'column', sm: 'row' }} justifyContent="space-between" alignItems={{ xs: 'stretch', sm: 'center' }} spacing={1.5} sx={{ mb: 2 }}><Box><Typography variant="h6">Product catalog</Typography><Typography variant="body2" color="text.secondary">{productPageData.totalElements||0} products · search and filter the catalog.</Typography></Box><Button startIcon={<AddRounded />} variant="contained" onClick={() => { setProductForm(blankProduct); setProductDialog(true) }}>Add product</Button></Stack><Stack direction={{xs:'column',lg:'row'}} spacing={1} sx={{mb:2}}><TextField size="small" fullWidth label="Search products" value={productSearch} onChange={event => {setProductSearch(event.target.value);setProductPageNumber(0)}}/><FormControl size="small" sx={{minWidth:{xs:'100%',lg:170}}}><InputLabel>Category</InputLabel><Select label="Category" value={productCategoryFilter} onChange={event=>{setProductCategoryFilter(event.target.value);setProductPageNumber(0)}}><MenuItem value="">All categories</MenuItem>{categories.map(category=><MenuItem key={category.id} value={String(category.id)}>{category.name}</MenuItem>)}</Select></FormControl><FormControl size="small" sx={{minWidth:{xs:'100%',lg:150}}}><InputLabel>Brand</InputLabel><Select label="Brand" value={productBrandFilter} onChange={event=>{setProductBrandFilter(event.target.value);setProductPageNumber(0)}}><MenuItem value="">All brands</MenuItem>{brands.map(brand=><MenuItem key={brand.id} value={brand.name}>{brand.name}</MenuItem>)}</Select></FormControl><FormControl size="small" sx={{minWidth:{xs:'100%',lg:150}}}><InputLabel>Status</InputLabel><Select label="Status" value={productActiveFilter} onChange={event=>{setProductActiveFilter(event.target.value);setProductPageNumber(0)}}><MenuItem value="">All status</MenuItem><MenuItem value="true">Active</MenuItem><MenuItem value="false">Inactive</MenuItem></Select></FormControl></Stack><ProductTable products={filteredProducts} onEdit={editProduct} onDeactivate={setDeactivateTarget} onVariants={setVariantTarget} /><Stack direction="row" justifyContent="space-between" alignItems="center" sx={{mt:1.5}}><Typography variant="caption" color="text.secondary">Page {productPageNumber+1} of {Math.max(productPageData.totalPages||0,1)}</Typography><Stack direction="row" spacing={1}><Button size="small" disabled={!productPageNumber} onClick={()=>setProductPageNumber(value=>Math.max(0,value-1))}>Previous</Button><Button size="small" disabled={productPageNumber+1>=(productPageData.totalPages||0)} onClick={()=>setProductPageNumber(value=>value+1)}>Next</Button></Stack></Stack></Paper>}
        {section === 'categories' && <CategoryAdminPanel categories={categories} onAdd={()=>{setCategoryForm(blankCategory);setCategoryDialog(true)}} onEdit={category=>{setCategoryForm({...category,attributes:(category.attributes||[]).map(attribute=>({...attribute,optionsText:(attribute.options||[]).join(', ')})),parentId:category.parentId?String(category.parentId):'',displayOrder:String(category.displayOrder)});setCategoryDialog(true)}} onDelete={setCategoryDeleteTarget} />}
        {section === 'brands' && <BrandAdminPanel brands={brands} onAdd={()=>{setBrandForm(blankBrand);setBrandDialog(true)}} onEdit={brand=>{setBrandForm({...brand});setBrandDialog(true)}} onToggle={setBrandStatus} onDelete={setBrandDeleteTarget} />}
        {section === 'inventory' && <InventoryAdminPanelV2 products={products} history={inventoryHistory} search={inventorySearch} threshold={storeSettings?.lowStockThreshold||5} onSearch={setInventorySearch} onAdjust={product=>{setInventoryTarget(product);setInventoryForm({variantId:'',quantityDelta:'',reason:''})}} onVariants={setVariantTarget} />}
        {section === 'orders' && <OrderAdminPanel data={ordersPage} onSearch={value=>{setOrdersPageNumber(0);setOrderSearch(value)}} search={orderSearch} page={ordersPageNumber} onPageChange={setOrdersPageNumber} paymentFilter={orderPaymentFilter} onPaymentFilter={value=>{setOrdersPageNumber(0);setOrderPaymentFilter(value)}} fulfillmentFilter={orderFulfillmentFilter} onFulfillmentFilter={value=>{setOrdersPageNumber(0);setOrderFulfillmentFilter(value)}} onOpen={openOrder} />}
        {section === 'payments' && <PaymentAdminPanel data={paymentsPage} search={paymentSearch} onSearch={value=>{setPaymentsPageNumber(0);setPaymentSearch(value)}} status={paymentStatusFilter} onStatus={value=>{setPaymentsPageNumber(0);setPaymentStatusFilter(value)}} page={paymentsPageNumber} onPageChange={setPaymentsPageNumber} />}
        {section === 'discounts' && <DiscountAdminPanel products={products} coupons={coupons} onCreate={saveCoupon} onToggleCoupon={toggleCoupon} />}
        {section === 'reviews' && <AdminReviewsPanel data={reviewsPage} onPageChange={setReviewsPageNumber} onToggle={setReviewVisibility} />}
        {section === 'customers' && <Stack spacing={2}><Paper className="admin-section-card"><Typography variant="h6">Customer accounts</Typography><Typography variant="body2" color="text.secondary" sx={{mb:1.5}}>Search by name, email or customer ID.</Typography><Stack component="form" direction={{xs:'column',lg:'row'}} alignItems={{xs:'stretch',lg:'center'}} spacing={1.5} onSubmit={event=>{event.preventDefault();refresh()}}><TextField size="small" label="Search customers" value={customerSearch} onChange={event=>setCustomerSearch(event.target.value)} fullWidth sx={{flex:1,minWidth:{lg:260}}}/><Button type="submit" variant="contained" sx={{minWidth:{lg:120},flexShrink:0}}>Search</Button><TextField size="small" label="Customer ID" value={customerId} onChange={event=>setCustomerId(event.target.value)} type="number" sx={{width:{lg:180},flexShrink:0}}/><Button onClick={findCustomer} variant="outlined" disabled={!customerId} sx={{minWidth:{lg:110},flexShrink:0,whiteSpace:'nowrap'}}>Open ID</Button></Stack></Paper><Paper className="admin-section-card"><Typography variant="h6" sx={{mb:1.5}}>Matching customers</Typography><CustomerTable users={customers} onSelect={selected=>openCustomer(selected.id).catch(err=>setError(err.message||'Could not open this customer.'))}/></Paper></Stack>}
        {section === 'settings' && <AdminSettingsPanel user={user} settings={storeSettings} onSave={saveStoreSettings} onSignOut={signOut} />}
      </>}
    </Container></Box>
    <ProductDialog open={productDialog} form={productForm} setForm={setProductForm} categories={categories} brands={brands} saving={saving} onClose={() => setProductDialog(false)} onSubmit={saveProduct} />
    <CategoryDialog open={categoryDialog} form={categoryForm} setForm={setCategoryForm} categories={categories} saving={catalogSaving} onClose={()=>setCategoryDialog(false)} onSubmit={saveCategory} />
    <BrandDialog open={brandDialog} form={brandForm} setForm={setBrandForm} saving={catalogSaving} onClose={()=>setBrandDialog(false)} onSubmit={saveBrand} />
    <Dialog open={Boolean(brandDeleteTarget)} onClose={()=>!catalogSaving&&setBrandDeleteTarget(null)}><DialogTitle>Delete brand permanently?</DialogTitle><DialogContent><Typography>Delete “{brandDeleteTarget?.name}”? This is only allowed when no products are assigned to this brand.</Typography></DialogContent><DialogActions><Button onClick={()=>setBrandDeleteTarget(null)} disabled={catalogSaving}>Cancel</Button><Button color="error" onClick={deleteBrand} disabled={catalogSaving}>{catalogSaving?'Deleting…':'Delete brand'}</Button></DialogActions></Dialog>
    <VariantManagementDialog product={variantTarget} onClose={() => setVariantTarget(null)} onSaved={async () => { setVariantTarget(null); setToast('Product options updated.'); await refresh() }} onError={message => setError(message)} />
    <InventoryAdjustmentDialog product={inventoryTarget} form={inventoryForm} setForm={setInventoryForm} onClose={()=>setInventoryTarget(null)} onSubmit={saveInventoryAdjustment} />
    <Dialog open={Boolean(deactivateTarget)} onClose={() => setDeactivateTarget(null)}><DialogTitle>Deactivate this product?</DialogTitle><DialogContent><Typography>“{deactivateTarget?.name}” will disappear from the storefront and be removed from open carts. Existing order history will remain intact.</Typography></DialogContent><DialogActions><Button onClick={() => setDeactivateTarget(null)}>Cancel</Button><Button color="error" onClick={deactivateProduct}>Deactivate product</Button></DialogActions></Dialog>
    <Dialog open={Boolean(categoryDeleteTarget)} onClose={()=>!catalogSaving&&setCategoryDeleteTarget(null)}><DialogTitle>Delete category permanently?</DialogTitle><DialogContent><Typography>Delete “{categoryDeleteTarget?.name}”? A category can only be deleted when it has no products or subcategories. You can disable it from Edit instead if you want to keep it for existing records.</Typography></DialogContent><DialogActions><Button onClick={()=>setCategoryDeleteTarget(null)} disabled={catalogSaving}>Cancel</Button><Button color="error" onClick={deleteCategory} disabled={catalogSaving}>{catalogSaving?'Deleting…':'Delete category'}</Button></DialogActions></Dialog>
    <CustomerDialog open={customerDialog} customer={customer} form={customerForm} setForm={setCustomerForm} orders={customerOrders} onClose={() => setCustomerDialog(false)} onSubmit={saveCustomer} />
    <OrderDetailDialog order={selectedOrder} note={orderNote} setNote={setOrderNote} onClose={()=>setSelectedOrder(null)} onAdvance={status=>updateOrderFulfillment(selectedOrder,status)} onRefund={()=>requestOrderRefund(selectedOrder)} onCancelPending={()=>cancelPendingOrder(selectedOrder)} />
    <Snackbar open={Boolean(toast)} autoHideDuration={3500} onClose={() => setToast('')} message={toast} />
  </Box>
}

function sectionSubtitle(section) {
  return ({
    overview: 'Store performance and live inventory signals.', products: 'Manage catalog listings, customer-visible details, and variants.',
    categories: 'Browse the active footwear and watch category tree.', brands: 'Brands currently attached to products in the catalog.',
    inventory: 'Review current stock and open variant stock controls.', orders: 'Latest orders returned by the admin dashboard feed.',
    payments: 'Payment state and order totals from the backend.', discounts: 'Products with a real original-price markdown.',
    reviews: 'Customer feedback and moderation access.', customers: 'Customer records and account status.',
    reports: 'Run date-filtered business reports from paid order data.', settings: 'Administrator account and session actions.',
  })[section] || 'Manage your store operations from one place.'
}

function AdminReviewsPanel({ data, onPageChange, onToggle }) {
  const [search, setSearch] = useState('')
  const reviews = (data?.items || []).filter(review =>
    `${review.productName} ${review.customerName} ${review.reviewText}`.toLowerCase().includes(search.trim().toLowerCase()))
  return <Paper className="admin-section-card">
    <Stack direction={{ xs: 'column', sm: 'row' }} justifyContent="space-between" alignItems={{ xs: 'stretch', sm: 'center' }} spacing={1.5} sx={{ mb: 2 }}>
      <Box><Typography variant="h6">Review moderation</Typography><Typography variant="body2" color="text.secondary">Search customer feedback and control whether a review appears in the storefront.</Typography></Box>
      <TextField size="small" label="Search reviews" value={search} onChange={event => setSearch(event.target.value)} />
    </Stack>
    <Box className="admin-table-scroll"><Table size="small"><TableHead><TableRow><TableCell>Product</TableCell><TableCell>Customer</TableCell><TableCell align="center">Rating</TableCell><TableCell>Review</TableCell><TableCell align="center">Status</TableCell><TableCell align="center">Action</TableCell></TableRow></TableHead>
      <TableBody>{reviews.map(review => <TableRow key={review.id}>
        <TableCell><Typography fontWeight={650}>{review.productName}</Typography><Typography variant="caption" color="text.secondary">Review #{review.id}</Typography></TableCell>
        <TableCell>{review.customerName || 'Customer'}</TableCell><TableCell align="center">{review.rating} / 5</TableCell>
        <TableCell sx={{ maxWidth: 360 }}><Typography variant="body2" className="admin-review-copy">{review.reviewText}</Typography></TableCell>
        <TableCell align="center"><Chip size="small" color={review.visible ? 'success' : 'default'} label={review.visible ? 'Visible' : 'Hidden'} /></TableCell>
        <TableCell align="center"><Button size="small" color={review.visible ? 'error' : 'primary'} onClick={() => onToggle(review, !review.visible)}>{review.visible ? 'Hide' : 'Restore'}</Button></TableCell>
      </TableRow>)}
      {reviews.length === 0 && <TableRow><TableCell colSpan={6} align="center">{data?.totalElements ? 'No reviews on this page match your search.' : 'No customer reviews yet.'}</TableCell></TableRow>}</TableBody>
    </Table></Box>
    <Stack direction="row" alignItems="center" justifyContent="space-between" sx={{ mt: 1.5 }}>
      <Typography variant="caption" color="text.secondary">{data?.totalElements || 0} reviews · page {(data?.page || 0) + 1} of {Math.max(data?.totalPages || 0, 1)}</Typography>
      <Stack direction="row" spacing={1}><Button size="small" disabled={!data?.page} onClick={() => onPageChange(page => Math.max(0, page - 1))}>Previous</Button><Button size="small" disabled={(data?.page || 0) + 1 >= (data?.totalPages || 0)} onClick={() => onPageChange(page => page + 1)}>Next</Button></Stack>
    </Stack>
  </Paper>
}

function CategoryAdminPanel({ categories, onAdd, onEdit, onDelete }) {
  const [search,setSearch]=useState('')
  const rows=categories.filter(category=>`${category.name} ${category.parentName||''}`.toLowerCase().includes(search.trim().toLowerCase()))
  return <Paper className="admin-section-card">
    <Stack direction={{xs:'column',sm:'row'}} justifyContent="space-between" alignItems={{xs:'stretch',sm:'center'}} spacing={1.5} sx={{mb:2}}>
      <Typography variant="h6">Categories <Chip size="small" label={categories.length} sx={{ml:1}} /></Typography>
      <Button variant="contained" startIcon={<AddRounded/>} onClick={onAdd}>Add category</Button>
    </Stack>
    <TextField size="small" label="Search categories" value={search} onChange={event=>setSearch(event.target.value)} sx={{mb:2,minWidth:{sm:280}}}/>
    <Box className="admin-table-scroll"><Table size="small" className="admin-category-table">
      <colgroup><col style={{width:'34%'}}/><col style={{width:'22%'}}/><col style={{width:'13%'}}/><col style={{width:'14%'}}/><col style={{width:'17%'}}/></colgroup>
      <TableHead><TableRow><TableCell>Category</TableCell><TableCell>Parent</TableCell><TableCell align="center">Products</TableCell><TableCell align="center">Status</TableCell><TableCell align="center">Actions</TableCell></TableRow></TableHead>
      <TableBody>{rows.map(category=><TableRow key={category.id}>
        <TableCell><Stack direction="row" spacing={1.2} alignItems="center">{category.imageUrl?<img src={category.imageUrl} alt="" className="admin-small-image"/>:<span className="admin-small-image-placeholder"/>}<Box><Typography fontWeight={650}>{category.name}</Typography><Typography variant="caption" color="text.secondary">ID {category.id}</Typography></Box></Stack></TableCell>
        <TableCell data-label="Parent">{category.parentName||'—'}</TableCell><TableCell data-label="Products" align="center">{category.productCount}</TableCell><TableCell data-label="Status" align="center"><Chip size="small" color={category.active?'success':'default'} label={category.active?'Active':'Disabled'}/></TableCell>
        <TableCell data-label="Actions" align="center"><Stack direction="row" spacing={0.25} justifyContent="center" className="admin-category-actions">
          <Tooltip title="Edit category"><IconButton size="small" aria-label={`Edit ${category.name}`} onClick={()=>onEdit(category)}><EditOutlined fontSize="small"/></IconButton></Tooltip>
          <Tooltip title="Delete category"><IconButton size="small" color="error" aria-label={`Delete ${category.name}`} onClick={()=>onDelete(category)}><DeleteOutlineRounded fontSize="small"/></IconButton></Tooltip>
        </Stack></TableCell>
      </TableRow>)}{rows.length===0&&<TableRow><TableCell colSpan={5} align="center">{categories.length?'No categories match your search.':'No categories yet.'}</TableCell></TableRow>}</TableBody>
    </Table></Box>
  </Paper>
}

function BrandAdminPanel({ brands, onAdd, onEdit, onToggle, onDelete }) {
  const [search,setSearch]=useState('')
  const rows=brands.filter(brand=>brand.name.toLowerCase().includes(search.trim().toLowerCase()))
  return <Paper className="admin-section-card"><Stack direction={{xs:'column',sm:'row'}} justifyContent="space-between" alignItems={{xs:'stretch',sm:'center'}} spacing={1.5} sx={{mb:2}}><Typography variant="h6">Brands <Chip size="small" label={brands.length} sx={{ml:1}}/></Typography><Button variant="contained" startIcon={<AddRounded/>} onClick={onAdd}>Add brand</Button></Stack><TextField size="small" label="Search brands" value={search} onChange={event=>setSearch(event.target.value)} sx={{mb:2,minWidth:{sm:280}}}/><Box className="admin-table-scroll"><Table size="small" className="admin-brand-table"><colgroup><col style={{width:'24%'}}/><col style={{width:'25%'}}/><col style={{width:'15%'}}/><col style={{width:'12%'}}/><col style={{width:'24%'}}/></colgroup><TableHead><TableRow><TableCell>Brand</TableCell><TableCell>Description</TableCell><TableCell align="center">Active products</TableCell><TableCell align="center">Status</TableCell><TableCell align="center">Actions</TableCell></TableRow></TableHead><TableBody>{rows.map(brand=><TableRow key={brand.id}><TableCell><Stack direction="row" spacing={1.2} alignItems="center">{brand.logoUrl?<img src={brand.logoUrl} alt="" className="admin-small-image"/>:<span className="admin-small-image-placeholder"/>}<Typography fontWeight={650}>{brand.name}</Typography></Stack></TableCell><TableCell>{brand.description||'—'}</TableCell><TableCell align="center">{brand.productCount}</TableCell><TableCell align="center"><Chip size="small" color={brand.active?'success':'default'} label={brand.active?'Active':'Disabled'}/></TableCell><TableCell align="center"><Stack direction="row" spacing={0.25} sx={{width:'100%',justifyContent:'center',alignItems:'center',whiteSpace:'nowrap'}}><Button size="small" startIcon={<EditOutlined/>} onClick={()=>onEdit(brand)}>Edit</Button><Button size="small" color={brand.active?'error':'success'} onClick={()=>onToggle(brand)}>{brand.active?'Disable':'Enable'}</Button><Tooltip title="Delete brand"><IconButton size="small" color="error" aria-label={`Delete ${brand.name}`} onClick={()=>onDelete(brand)}><DeleteOutlineRounded fontSize="small"/></IconButton></Tooltip></Stack></TableCell></TableRow>)}{rows.length===0&&<TableRow><TableCell colSpan={5} align="center">{brands.length?'No brands match your search.':'No brands yet.'}</TableCell></TableRow>}</TableBody></Table></Box></Paper>
}

function InventoryAdminPanelV2({ products, history, search, threshold, onSearch, onAdjust, onVariants }) {
  const [draft,setDraft]=useState(search)
  const lowStock=products.filter(item=>item.stock<=threshold)
  return <Stack spacing={2}>
    <Paper className="admin-section-card"><Stack direction={{xs:'column',sm:'row'}} justifyContent="space-between" alignItems={{sm:'center'}} spacing={1} sx={{mb:2}}><Box><Typography variant="h6">Inventory</Typography><Typography variant="body2" color="text.secondary">Adjust available units with a reason. Every change is recorded.</Typography></Box><Chip color={lowStock.length?'warning':'success'} size="small" label={`${lowStock.length} low stock`} /></Stack><Box className="admin-table-scroll"><Table size="small" className="admin-inventory-table"><colgroup><col style={{width:'34%'}}/><col style={{width:'10%'}}/><col style={{width:'10%'}}/><col style={{width:'12%'}}/><col style={{width:'16%'}}/><col style={{width:'18%'}}/></colgroup><TableHead><TableRow><TableCell>Product</TableCell><TableCell>SKU</TableCell><TableCell align="center">Options</TableCell><TableCell align="center">Total stock</TableCell><TableCell align="center">Status</TableCell><TableCell align="center">Action</TableCell></TableRow></TableHead><TableBody>{products.map(product=><TableRow key={product.id}><TableCell><Typography fontWeight={650}>{product.name}</Typography><Typography variant="caption" color="text.secondary">{product.categoryName}</Typography></TableCell><TableCell>{product.sku||'—'}</TableCell><TableCell align="center">{product.variants?.length||0}</TableCell><TableCell align="center">{product.stock}</TableCell><TableCell align="center"><Chip size="small" color={!product.stock?'error':product.stock<=threshold?'warning':'success'} label={!product.stock?'Out of stock':product.stock<=threshold?'Low stock':'In stock'} /></TableCell><TableCell align="center"><Stack direction="row" spacing={0.25} sx={{width:'100%',justifyContent:'center'}}><Button size="small" onClick={()=>onAdjust(product)}>Adjust stock</Button>{product.variants?.length>0&&<Button size="small" onClick={()=>onVariants(product)}>Options</Button>}</Stack></TableCell></TableRow>)}</TableBody></Table></Box>{products.length>=50&&<Typography variant="caption" color="text.secondary">Showing the first 50 products.</Typography>}</Paper>
    <Paper className="admin-section-card"><Stack direction={{xs:'column',sm:'row'}} justifyContent="space-between" alignItems={{sm:'center'}} spacing={1} sx={{mb:2}}><Box><Typography variant="h6">Adjustment history</Typography><Typography variant="body2" color="text.secondary">Stock changes, reasons, and the administrator who made them.</Typography></Box><Stack component="form" direction="row" spacing={1} onSubmit={event=>{event.preventDefault();onSearch(draft)}}><TextField size="small" label="Search product" value={draft} onChange={event=>setDraft(event.target.value)} inputProps={{maxLength:100}}/><Button type="submit" variant="outlined">Search</Button></Stack></Stack><Box className="admin-table-scroll"><Table size="small"><TableHead><TableRow><TableCell>Date</TableCell><TableCell>Product / option</TableCell><TableCell align="center">Change</TableCell><TableCell align="center">Stock</TableCell><TableCell>Reason</TableCell><TableCell>Admin</TableCell></TableRow></TableHead><TableBody>{(history?.items||[]).map(row=><TableRow key={row.id}><TableCell>{row.createdAt?new Date(row.createdAt).toLocaleString():'—'}</TableCell><TableCell>{row.productName}{row.variantLabel&&<Typography display="block" variant="caption" color="text.secondary">{row.variantLabel}</Typography>}</TableCell><TableCell align="center"><Chip size="small" color={row.quantityDelta>0?'success':'warning'} label={(row.quantityDelta>0?'+':'')+row.quantityDelta}/></TableCell><TableCell align="center">{row.previousStock+' → '+row.resultingStock}</TableCell><TableCell>{row.reason}</TableCell><TableCell>{row.adminName}</TableCell></TableRow>)}{!history?.items?.length&&<TableRow><TableCell colSpan={6} align="center">No stock adjustments recorded.</TableCell></TableRow>}</TableBody></Table></Box><Typography variant="caption" color="text.secondary">Showing {history?.items?.length||0} of {history?.totalElements||0} recent adjustments.</Typography></Paper>
  </Stack>
}

function InventoryAdjustmentDialog({product,form,setForm,onClose,onSubmit}) {
  if(!product)return null
  const variants=(product.variants||[]).filter(item=>item.active)
  const needsVariant=(product.variants||[]).length>0
  const set=(key,value)=>setForm(current=>({...current,[key]:value}))
  return <Dialog open={Boolean(product)} onClose={onClose} fullWidth maxWidth="sm"><DialogTitle>Adjust stock · {product.name}</DialogTitle><Box component="form" onSubmit={onSubmit}><DialogContent><Stack spacing={1.5} sx={{pt:1}}>{needsVariant?<FormControl required fullWidth><InputLabel>Product option</InputLabel><Select label="Product option" value={form.variantId} onChange={event=>set('variantId',event.target.value)}><MenuItem value="" disabled>Choose size / colour</MenuItem>{variants.map(variant=><MenuItem key={variant.id} value={String(variant.id)}>{variant.label} · {variant.stock} available</MenuItem>)}</Select></FormControl>:<Typography variant="body2" color="text.secondary">Current stock: {product.stock}</Typography>}<TextField label="Quantity change" type="number" value={form.quantityDelta} onChange={event=>set('quantityDelta',event.target.value)} helperText="Positive adds stock; negative removes it." inputProps={{min:-1000000,max:1000000,step:1}} required/><TextField label="Reason" value={form.reason} onChange={event=>set('reason',event.target.value)} placeholder="Restock, damaged item, cycle count…" inputProps={{maxLength:240}} required/></Stack></DialogContent><DialogActions><Button onClick={onClose}>Cancel</Button><Button type="submit" variant="contained" disabled={!form.quantityDelta||Number(form.quantityDelta)===0||(needsVariant&&!form.variantId)}>Record adjustment</Button></DialogActions></Box></Dialog>
}

function OrderAdminPanel({ data, onSearch, search, page, onPageChange, paymentFilter, onPaymentFilter, fulfillmentFilter, onFulfillmentFilter, onOpen }) {
  const [draft, setDraft] = useState(search)
  return <Paper className="admin-section-card">
    <Stack direction={{xs:'column',md:'row'}} alignItems={{md:'center'}} justifyContent="space-between" spacing={1.5} sx={{mb:2}}>
      <Box><Typography variant="h6">Orders</Typography><Typography variant="body2" color="text.secondary">{data.totalElements || 0} orders · open an order to view its items and delivery details.</Typography></Box>
      <Stack direction={{xs:'column',sm:'row'}} spacing={1}>
        <TextField size="small" label="Search orders or customers" value={draft} onChange={event=>setDraft(event.target.value)} onKeyDown={event=>{if(event.key==='Enter')onSearch(draft)}} />
        <FormControl size="small" sx={{minWidth:150}}><InputLabel>Payment</InputLabel><Select label="Payment" value={paymentFilter} onChange={event=>onPaymentFilter(event.target.value)}><MenuItem value="">All payments</MenuItem>{['SUCCESS','PENDING','FAILED','CANCELLED','EXPIRED'].map(value=><MenuItem key={value} value={value}>{value}</MenuItem>)}</Select></FormControl>
        <FormControl size="small" sx={{minWidth:170}}><InputLabel>Fulfillment</InputLabel><Select label="Fulfillment" value={fulfillmentFilter} onChange={event=>onFulfillmentFilter(event.target.value)}><MenuItem value="">All fulfillment</MenuItem>{['UNFULFILLED','PROCESSING','SHIPPED','DELIVERED'].map(value=><MenuItem key={value} value={value}>{value}</MenuItem>)}</Select></FormControl>
        <Button variant="contained" onClick={()=>onSearch(draft)}>Search</Button>
      </Stack>
    </Stack>
    <Box className="admin-table-scroll"><Table size="small"><TableHead><TableRow><TableCell>Order</TableCell><TableCell>Customer</TableCell><TableCell align="center">Payment</TableCell><TableCell align="center">Fulfillment</TableCell><TableCell>Date</TableCell><TableCell align="center">Total</TableCell><TableCell align="center">Details</TableCell></TableRow></TableHead><TableBody>
      {(data.items||[]).map(order=><TableRow key={order.orderId} hover><TableCell>#{order.orderId}</TableCell><TableCell><Typography fontWeight={650}>{order.customerName||'Customer'}</Typography><Typography variant="caption" color="text.secondary">{order.customerEmail}</Typography></TableCell><TableCell align="center"><Chip size="small" color={order.paymentStatus==='SUCCESS'?'success':order.paymentStatus==='PENDING'?'warning':'default'} label={order.paymentStatus==='SUCCESS'?'Paid':order.paymentStatus==='PENDING'?'Payment pending':order.paymentStatus}/></TableCell><TableCell align="center">{order.fulfillmentStatus}</TableCell><TableCell>{order.placedAt?new Date(order.placedAt).toLocaleString():'—'}</TableCell><TableCell align="center">{formatCurrency(Number(order.totalAmount||0))}</TableCell><TableCell align="center"><Button size="small" onClick={()=>onOpen(order)}>View</Button></TableCell></TableRow>)}
      {!(data.items||[]).length&&<TableRow><TableCell colSpan={7} align="center">No orders match these filters.</TableCell></TableRow>}
    </TableBody></Table></Box>
    <Stack direction="row" alignItems="center" justifyContent="space-between" sx={{mt:1.5}}><Typography variant="caption" color="text.secondary">Page {page+1} of {Math.max(data.totalPages||0,1)}</Typography><Stack direction="row" spacing={1}><Button size="small" disabled={!page} onClick={()=>onPageChange(value=>Math.max(0,value-1))}>Previous</Button><Button size="small" disabled={page+1>=(data.totalPages||0)} onClick={()=>onPageChange(value=>value+1)}>Next</Button></Stack></Stack>
  </Paper>
}

function OrderDetailDialog({ order, note, setNote, onClose, onAdvance, onRefund, onCancelPending }) {
  const nextStatus = { UNFULFILLED:'PROCESSING', PROCESSING:'SHIPPED', SHIPPED:'DELIVERED' }[order?.fulfillmentStatus]
  const address = order ? [order.addressLine1,order.addressLine2,order.city,order.state,order.postalCode,order.country].filter(Boolean).join(', ') : ''
  return <Dialog open={Boolean(order)} onClose={onClose} fullWidth maxWidth="md"><DialogTitle>Order #{order?.orderId}</DialogTitle>{order&&<><DialogContent><Stack spacing={2} sx={{pt:1}}>
    <Stack direction={{xs:'column',sm:'row'}} spacing={1} justifyContent="space-between"><Box><Typography fontWeight={700}>{order.customerName}</Typography><Typography variant="body2" color="text.secondary">{order.customerEmail} · {order.customerPhone||'No phone on file'}</Typography></Box><Stack direction="row" spacing={1}><Chip label={order.paymentStatus==='SUCCESS'?'Paid':order.paymentStatus}/><Chip color={order.fulfillmentStatus==='DELIVERED'?'success':'default'} label={order.fulfillmentStatus}/></Stack></Stack>
    <Paper variant="outlined" sx={{p:1.5}}><Typography fontWeight={700}>Deliver to</Typography><Typography variant="body2">{order.deliveryRecipientName||order.customerName} · {order.deliveryPhone||order.customerPhone||'No phone'}</Typography><Typography variant="body2" color="text.secondary">{address||'No delivery address snapshot available.'}</Typography></Paper>
    <Box><Typography fontWeight={700} sx={{mb:1}}>Items</Typography><Stack spacing={1}>{(order.items||[]).map(item=><Stack key={item.id} direction="row" spacing={1.5} alignItems="center" sx={{p:1,border:'1px solid',borderColor:'divider',borderRadius:2}}>{item.imageUrl&&<img src={item.imageUrl} alt="" style={{width:56,height:56,objectFit:'cover',borderRadius:8}}/>}<Box sx={{flex:1}}><Typography fontWeight={650}>{item.productName}</Typography><Typography variant="caption" color="text.secondary">{item.variantLabel||'Standard'} · Qty {item.quantity}</Typography></Box><Typography>{formatCurrency(Number(item.lineTotal||0))}</Typography></Stack>)}</Stack></Box>
    <Paper variant="outlined" sx={{p:1.5}}><Typography fontWeight={700} sx={{mb:1}}>Fulfillment history</Typography>{order.fulfillmentHistory?.length?<Stack spacing={1}>{order.fulfillmentHistory.map(event=><Box key={event.id}><Typography variant="body2"><strong>{event.toStatus}</strong> · {event.actorName} · {event.createdAt?new Date(event.createdAt).toLocaleString():'—'}</Typography>{event.note&&<Typography variant="caption" color="text.secondary">{event.note}</Typography>}</Box>)}</Stack>:<Typography variant="body2" color="text.secondary">No fulfillment updates yet.</Typography>}</Paper>
    <Stack direction="row" justifyContent="space-between"><Typography variant="body2">Subtotal {formatCurrency(Number(order.subtotal||0))} · Platform fee {formatCurrency(Number(order.platformFee||0))} · GST {formatCurrency(Number(order.gstAmount||0))}</Typography><Typography fontWeight={750}>Total {formatCurrency(Number(order.totalAmount||0))}</Typography></Stack>
    {order.refundStatus!=='NONE'&&<Alert severity={order.refundStatus==='PROCESSED'?'success':'info'}>Refund {order.refundStatus.toLowerCase().replaceAll('_',' ')}{order.refundStatus==='RECONCILIATION_REQUIRED'?'. Retry uses the same provider request key.':'.'}</Alert>}
    {order.paymentStatus==='SUCCESS'&&['NONE','RECONCILIATION_REQUIRED'].includes(order.refundStatus)&&<Button color="error" variant="outlined" onClick={onRefund}>{order.refundStatus==='NONE'?'Request full refund':'Retry refund status'}</Button>}
    {nextStatus&&order.paymentStatus==='SUCCESS'&&<Stack direction={{xs:'column',sm:'row'}} spacing={1}><TextField size="small" label="Internal note (optional)" value={note} onChange={event=>setNote(event.target.value)} inputProps={{maxLength:500}} fullWidth/><Button variant="contained" onClick={()=>onAdvance(nextStatus)}>Mark {nextStatus.toLowerCase()}</Button></Stack>}
    {order.paymentStatus!=='SUCCESS'&&<Alert severity="info">Fulfillment actions become available after the payment is confirmed.</Alert>}
    {order.paymentStatus==='PENDING'&&<Button color="warning" variant="outlined" onClick={onCancelPending}>Check payment and close checkout</Button>}
  </Stack></DialogContent><DialogActions><Button onClick={onClose}>Close</Button></DialogActions></>}</Dialog>
}

function PaymentAdminPanel({ data, search, onSearch, status, onStatus, page, onPageChange }) {
  const [draft,setDraft]=useState(search)
  return <Paper className="admin-section-card"><Stack direction={{xs:'column',sm:'row'}} alignItems={{sm:'center'}} justifyContent="space-between" spacing={1.5} sx={{mb:2}}><Box><Typography variant="h6">Payment activity</Typography><Typography variant="body2" color="text.secondary">{data.totalElements||0} attempts · provider references only, with no payment credentials shown.</Typography></Box><Stack direction={{xs:'column',sm:'row'}} spacing={1}><TextField size="small" label="Order, customer or provider ID" value={draft} onChange={event=>setDraft(event.target.value)} onKeyDown={event=>{if(event.key==='Enter')onSearch(draft)}}/><FormControl size="small" sx={{minWidth:160}}><InputLabel>Status</InputLabel><Select label="Status" value={status} onChange={event=>onStatus(event.target.value)}><MenuItem value="">All statuses</MenuItem>{['SUCCESS','PENDING','FAILED','CANCELLED','RECONCILIATION_REQUIRED'].map(value=><MenuItem key={value} value={value}>{value}</MenuItem>)}</Select></FormControl><Button variant="contained" onClick={()=>onSearch(draft)}>Search</Button></Stack></Stack><Box className="admin-table-scroll"><Table size="small"><TableHead><TableRow><TableCell>Order / attempt</TableCell><TableCell>Customer</TableCell><TableCell>Provider</TableCell><TableCell align="center">Status</TableCell><TableCell>Provider order</TableCell><TableCell>Provider payment</TableCell><TableCell>Date</TableCell><TableCell align="center">Amount</TableCell></TableRow></TableHead><TableBody>{(data.items||[]).map(row=><TableRow key={row.attemptId}><TableCell>#{row.orderId} / {row.attemptId}</TableCell><TableCell><Typography fontWeight={650}>{row.customerName}</Typography><Typography variant="caption" color="text.secondary">{row.customerEmail}</Typography></TableCell><TableCell>{row.provider}</TableCell><TableCell align="center"><Chip size="small" color={row.paymentStatus==='SUCCESS'?'success':row.paymentStatus==='PENDING'?'warning':row.paymentStatus==='RECONCILIATION_REQUIRED'?'error':'default'} label={row.paymentStatus}/></TableCell><TableCell>{row.providerOrderReference||'—'}</TableCell><TableCell>{row.providerPaymentReference||'—'}</TableCell><TableCell>{row.createdAt?new Date(row.createdAt).toLocaleString():'—'}</TableCell><TableCell align="center">{formatCurrency(Number(row.amount||0))} {row.currency}</TableCell></TableRow>)}{!(data.items||[]).length&&<TableRow><TableCell colSpan={8} align="center">No payment attempts match these filters.</TableCell></TableRow>}</TableBody></Table></Box><Stack direction="row" alignItems="center" justifyContent="space-between" sx={{mt:1.5}}><Typography variant="caption" color="text.secondary">Page {page+1} of {Math.max(data.totalPages||0,1)}</Typography><Stack direction="row" spacing={1}><Button size="small" disabled={!page} onClick={()=>onPageChange(value=>Math.max(0,value-1))}>Previous</Button><Button size="small" disabled={page+1>=(data.totalPages||0)} onClick={()=>onPageChange(value=>value+1)}>Next</Button></Stack></Stack></Paper>
}

function DiscountAdminPanel({ products,coupons,onCreate,onToggleCoupon }) {
  const [open,setOpen]=useState(false)
  const [form,setForm]=useState({code:'',discountType:'PERCENT',discountValue:'10',minSubtotal:'0',maxDiscount:'',startsAt:'',endsAt:'',usageLimit:'',perCustomerLimit:'1',active:true})
  const offers=products.filter(product=>Number(product.originalPrice)>Number(product.price))
  async function submit(event){event.preventDefault();const payload={code:form.code.trim().toUpperCase(),discountType:form.discountType,discountValue:Number(form.discountValue),minSubtotal:Number(form.minSubtotal||0),maxDiscount:form.maxDiscount?Number(form.maxDiscount):null,startsAt:form.startsAt||null,endsAt:form.endsAt||null,usageLimit:form.usageLimit?Number(form.usageLimit):null,perCustomerLimit:Number(form.perCustomerLimit||1),active:form.active};if(await onCreate(payload))setOpen(false)}
  const set=(key,value)=>setForm(current=>({...current,[key]:value}))
  return <Stack spacing={2}><Paper className="admin-section-card"><Stack direction="row" justifyContent="space-between" alignItems="center" sx={{mb:2}}><Box><Typography variant="h6">Coupon promotions</Typography><Typography variant="body2" color="text.secondary">Discount rules are checked against live cart totals and revalidated at checkout.</Typography></Box><Button variant="contained" onClick={()=>setOpen(true)}>Create coupon</Button></Stack><Box className="admin-table-scroll"><Table size="small"><TableHead><TableRow><TableCell>Code</TableCell><TableCell align="center">Discount</TableCell><TableCell align="center">Minimum spend</TableCell><TableCell align="center">Usage</TableCell><TableCell>Schedule</TableCell><TableCell align="center">Status</TableCell><TableCell align="center">Action</TableCell></TableRow></TableHead><TableBody>{coupons.map(coupon=><TableRow key={coupon.id}><TableCell><Typography fontWeight={750}>{coupon.code}</Typography></TableCell><TableCell align="center">{coupon.discountType==='PERCENT'?`${coupon.discountValue}%${coupon.maxDiscount?` · max ${formatCurrency(Number(coupon.maxDiscount))}`:''}`:formatCurrency(Number(coupon.discountValue))}</TableCell><TableCell align="center">{formatCurrency(Number(coupon.minSubtotal))}</TableCell><TableCell align="center">{coupon.usedCount}{coupon.usageLimit?` / ${coupon.usageLimit}`:' uses'} · {coupon.perCustomerLimit} per customer</TableCell><TableCell>{coupon.startsAt?new Date(coupon.startsAt).toLocaleDateString():'Now'} – {coupon.endsAt?new Date(coupon.endsAt).toLocaleDateString():'No end'}</TableCell><TableCell align="center"><Chip size="small" color={coupon.active?'success':'default'} label={coupon.active?'Active':'Disabled'}/></TableCell><TableCell align="center"><Button size="small" onClick={()=>onToggleCoupon(coupon)}>{coupon.active?'Disable':'Enable'}</Button></TableCell></TableRow>)}{!coupons.length&&<TableRow><TableCell colSpan={7} align="center">No coupons created yet.</TableCell></TableRow>}</TableBody></Table></Box></Paper>
    <Paper className="admin-section-card"><Stack direction="row" justifyContent="space-between" alignItems="center" sx={{mb:2}}><Box><Typography variant="h6">Product markdowns</Typography><Typography variant="body2" color="text.secondary">Automatic discounts based on each product's original and current price.</Typography></Box><Chip size="small" color="warning" label={`${offers.length} offers`}/></Stack><Box className="admin-table-scroll"><Table size="small"><TableHead><TableRow><TableCell>Product</TableCell><TableCell>Brand</TableCell><TableCell align="center">Original price</TableCell><TableCell align="center">Selling price</TableCell><TableCell align="center">Discount</TableCell></TableRow></TableHead><TableBody>{offers.map(product=><TableRow key={product.id}><TableCell>{product.name}</TableCell><TableCell>{product.brand||'—'}</TableCell><TableCell align="center"><Typography component="del" color="text.secondary">{formatCurrency(Number(product.originalPrice))}</Typography></TableCell><TableCell align="center">{formatCurrency(Number(product.price))}</TableCell><TableCell align="center">{Math.round((1-Number(product.price)/Number(product.originalPrice))*100)}%</TableCell></TableRow>)}{offers.length===0&&<TableRow><TableCell colSpan={5} align="center">No product markdowns are configured.</TableCell></TableRow>}</TableBody></Table></Box></Paper>
    <Dialog open={open} onClose={()=>setOpen(false)} fullWidth maxWidth="sm"><Box component="form" onSubmit={submit}><DialogTitle>Create coupon</DialogTitle><DialogContent><Stack spacing={1.5} sx={{pt:1}}><TextField required label="Code" value={form.code} onChange={event=>set('code',event.target.value.toUpperCase())} inputProps={{maxLength:40,pattern:'[A-Z0-9_-]{3,40}'}}/><Stack direction="row" spacing={1}><FormControl fullWidth><InputLabel>Discount type</InputLabel><Select label="Discount type" value={form.discountType} onChange={event=>set('discountType',event.target.value)}><MenuItem value="PERCENT">Percentage</MenuItem><MenuItem value="FIXED">Fixed amount</MenuItem></Select></FormControl><TextField required type="number" label={form.discountType==='PERCENT'?'Percent':'Amount in ₹'} value={form.discountValue} onChange={event=>set('discountValue',event.target.value)} inputProps={{min:.01,max:form.discountType==='PERCENT'?100:undefined,step:.01}}/></Stack><Stack direction="row" spacing={1}><TextField fullWidth type="number" label="Minimum subtotal ₹" value={form.minSubtotal} onChange={event=>set('minSubtotal',event.target.value)} inputProps={{min:0,step:.01}}/><TextField fullWidth type="number" label="Maximum discount ₹ (optional)" value={form.maxDiscount} onChange={event=>set('maxDiscount',event.target.value)} inputProps={{min:.01,step:.01}}/></Stack><Stack direction="row" spacing={1}><TextField fullWidth type="datetime-local" label="Starts at" value={form.startsAt} onChange={event=>set('startsAt',event.target.value)} InputLabelProps={{shrink:true}}/><TextField fullWidth type="datetime-local" label="Ends at" value={form.endsAt} onChange={event=>set('endsAt',event.target.value)} InputLabelProps={{shrink:true}}/></Stack><Stack direction="row" spacing={1}><TextField fullWidth type="number" label="Total uses (blank = unlimited)" value={form.usageLimit} onChange={event=>set('usageLimit',event.target.value)} inputProps={{min:1,step:1}}/><TextField fullWidth type="number" label="Uses per customer" value={form.perCustomerLimit} onChange={event=>set('perCustomerLimit',event.target.value)} inputProps={{min:1,step:1}}/></Stack></Stack></DialogContent><DialogActions><Button onClick={()=>setOpen(false)}>Cancel</Button><Button type="submit" variant="contained">Save coupon</Button></DialogActions></Box></Dialog>
  </Stack>
}

function AdminSettingsPanel({ user, settings, onSave, onSignOut }) {
  const [draftState,setDraftState]=useState({source:null,form:null})
  const form=draftState.source===settings&&draftState.form?draftState.form:{displayName:settings?.displayName||'',supportEmail:settings?.supportEmail||'',lowStockThreshold:String(settings?.lowStockThreshold||5)}
  const set=(key,value)=>setDraftState({source:settings,form:{...form,[key]:value}})
  async function submit(event){event.preventDefault();if(await onSave({...form,lowStockThreshold:Number(form.lowStockThreshold)}))setDraftState({source:null,form:null})}
  return <Stack spacing={2}><Paper className="admin-section-card"><Typography variant="h6">Store preferences</Typography><Typography variant="body2" color="text.secondary" sx={{mb:2}}>These settings are stored in DigiCart and applied to the admin inventory alerts.</Typography><Box component="form" onSubmit={submit}><Stack spacing={1.5} sx={{maxWidth:560}}><TextField required label="Store display name" value={form.displayName} onChange={event=>set('displayName',event.target.value)} inputProps={{maxLength:80}}/><TextField required type="email" label="Support email" value={form.supportEmail} onChange={event=>set('supportEmail',event.target.value)} inputProps={{maxLength:254}}/><TextField required type="number" label="Low stock alert at or below" value={form.lowStockThreshold} onChange={event=>set('lowStockThreshold',event.target.value)} inputProps={{min:1,max:1000,step:1}}/><Button type="submit" variant="contained" sx={{alignSelf:'flex-start'}}>Save preferences</Button></Stack></Box></Paper><Paper className="admin-section-card"><Typography variant="h6">Administrator account</Typography><Typography variant="body2" color="text.secondary" sx={{mb:2}}>Signed in as the protected administrator account.</Typography><Box className="admin-profile-settings"><Box><Typography variant="caption" color="text.secondary">Name</Typography><Typography fontWeight={650}>{user?.firstName} {user?.lastName}</Typography></Box><Box><Typography variant="caption" color="text.secondary">Email</Typography><Typography fontWeight={650}>{user?.email}</Typography></Box><Box><Typography variant="caption" color="text.secondary">Access role</Typography><Typography fontWeight={650}>{user?.role}</Typography></Box></Box><Button variant="outlined" color="inherit" startIcon={<LogoutRounded />} onClick={onSignOut} sx={{mt:2}}>Sign out</Button></Paper></Stack>
}

function ReportPanel({ report, type, setType, date, setDate, year, setYear, month, setMonth }) {
  const [reportError, setReportError] = useState('')
  const [busy, setBusy] = useState(false)
  const [loadedReport, setLoadedReport] = useState(null)
  const data = loadedReport ?? report
  function exportCsv() {
    if(!data)return
    const rows=[['Period','Timezone','Gross revenue INR','Successful orders','Units sold','Category','Category units','Product revenue INR'],
      ...(data.categories?.length?data.categories.map(row=>[data.period,data.timezone,data.grossRevenue,data.successfulOrderCount,data.quantitySold,row.categoryName,row.quantitySold,row.productRevenue]):[[data.period,data.timezone,data.grossRevenue,data.successfulOrderCount,data.quantitySold,'','','']])]
    const csv=rows.map(row=>row.map(value=>`"${String(value??'').replaceAll('"','""')}"`).join(',')).join('\r\n')
    const url=URL.createObjectURL(new Blob([csv],{type:'text/csv;charset=utf-8'}));const link=document.createElement('a');link.href=url;link.download=`digicart-sales-${String(data.period||'report').replaceAll(/[^a-zA-Z0-9-]/g,'-')}.csv`;link.click();URL.revokeObjectURL(url)
  }
  async function apply() {
    setBusy(true); setReportError('')
    let path = '/business/overall'
    if (type === 'daily') path = `/business/daily?date=${date}`
    if (type === 'monthly') path = `/business/monthly?year=${year}&month=${month}`
    if (type === 'yearly') path = `/business/yearly?year=${year}`
    try { setLoadedReport(await apiClient.adminRequest(path)) } catch (err) { setReportError(err.message || 'Could not load this report.') } finally { setBusy(false) }
  }
  return <Stack spacing={2}>
    <Paper className="admin-section-card"><Stack direction={{ xs: 'column', md: 'row' }} spacing={1.5} alignItems={{ md: 'center' }}><FormControl size="small" sx={{ minWidth: 190 }}><InputLabel>Report period</InputLabel><Select label="Report period" value={type} onChange={event => setType(event.target.value)}><MenuItem value="overall">Overall</MenuItem><MenuItem value="daily">Daily</MenuItem><MenuItem value="monthly">Monthly</MenuItem><MenuItem value="yearly">Yearly</MenuItem></Select></FormControl>{type === 'daily' && <TextField size="small" type="date" label="Business date" value={date} onChange={event => setDate(event.target.value)} InputLabelProps={{ shrink: true }} />}{['monthly','yearly'].includes(type) && <TextField size="small" type="number" label="Year" value={year} onChange={event => setYear(Number(event.target.value))} inputProps={{ min: 1970, max: 9998 }} />}{type === 'monthly' && <FormControl size="small" sx={{ minWidth: 145 }}><InputLabel>Month</InputLabel><Select label="Month" value={month} onChange={event => setMonth(Number(event.target.value))}>{Array.from({ length: 12 }, (_, index) => <MenuItem key={index + 1} value={index + 1}>{new Date(2000, index, 1).toLocaleString('en', { month: 'long' })}</MenuItem>)}</Select></FormControl>}<Button variant="contained" onClick={apply} disabled={busy}>{busy ? 'Loading…' : 'Run report'}</Button></Stack>{reportError && <Alert severity="error" sx={{ mt: 2 }}>{reportError}</Alert>}</Paper>
    <Box className="admin-metric-grid">{[["Gross revenue",formatCurrency(Number(data?.grossRevenue || 0))],["Successful orders",data?.successfulOrderCount ?? 0],["Units sold",data?.quantitySold ?? 0]].map(([label,value]) => <Card key={label} elevation={0} className="admin-metric-card"><CardContent><Typography color="text.secondary" variant="body2">{label}</Typography><Typography className="admin-metric-value">{value}</Typography><Typography variant="caption" color="text.secondary">{data?.period || 'Selected period'} · {data?.timezone || 'Asia/Kolkata'}</Typography></CardContent></Card>)}</Box>
    <Paper className="admin-section-card"><Stack direction={{xs:'column',sm:'row'}} alignItems={{xs:'stretch',sm:'center'}} spacing={1} sx={{mb:1,width:'100%'}}><Box sx={{flex:1,minWidth:0}}><Typography variant="h6">Sales by product category</Typography><Typography variant="body2" color="text.secondary">Gross order revenue includes charged fees; category revenue is based on historical product lines.</Typography></Box><Button variant="outlined" disabled={!data} onClick={exportCsv} sx={{ml:{sm:'auto'},alignSelf:{xs:'flex-start',sm:'auto'},flexShrink:0}}>Export CSV</Button></Stack>{!data?.categories?.length ? <Box className="admin-report-empty"><Typography>No sales in this period</Typography></Box> : <Table size="small"><TableHead><TableRow><TableCell>Category</TableCell><TableCell align="center">Units sold</TableCell><TableCell align="center">Product revenue</TableCell></TableRow></TableHead><TableBody>{data.categories.map(row => <TableRow key={row.categoryName}><TableCell>{row.categoryName}</TableCell><TableCell align="center">{row.quantitySold}</TableCell><TableCell align="center">{formatCurrency(Number(row.productRevenue))}</TableCell></TableRow>)}</TableBody></Table>}</Paper>
  </Stack>
}

function DashboardOverview({ data, startDate, endDate, onStartDate, onEndDate, onApplyRange, onManageProducts }) {
  const current = data?.current
  const previous = data?.previous
  const days = data?.periodDays || 0
  const customerRate = current?.customerCount ? current.returningCustomerCount / current.customerCount * 100 : 0
  const salesByDate = new Map((data?.salesTrend || []).map(item => [item.date, item]))
  const bucketDays=Math.max(1,Math.ceil(days/60))
  const points = current?.startDate ? Array.from({length:Math.ceil(days/bucketDays)},(_,index)=>{
    const offset=index*bucketDays
    const date=shiftIsoDate(current.startDate,offset)
    let revenue=0
    for(let day=offset;day<Math.min(days,offset+bucketDays);day++) revenue+=Number(salesByDate.get(shiftIsoDate(current.startDate,day))?.revenue||0)
    return {date,revenue}
  }) : []
  const categoryMax = Math.max(1, ...(data?.categories || []).map(item => Number(item.productRevenue || 0)))
  return <Stack spacing={2.2} className="admin-dashboard-overview">
    <Paper className="admin-dashboard-welcome"><Box><Typography variant="overline" className="eyebrow">STORE PULSE · {data?.timezone || 'Asia/Kolkata'}</Typography><Typography component="h2" variant="h5" fontWeight={750}>Your store at a glance</Typography><Typography variant="body2" color="text.secondary">Paid orders, sales, and inventory for the dates you choose.</Typography></Box><Stack direction={{xs:'column',sm:'row'}} alignItems={{sm:'flex-end'}} spacing={1.25} className="admin-period-switch"><TextField size="small" type="date" label="Start date" value={startDate} onChange={event=>onStartDate(event.target.value)} InputLabelProps={{shrink:true}} inputProps={{max:endDate||undefined}}/><TextField size="small" type="date" label="End date" value={endDate} onChange={event=>onEndDate(event.target.value)} InputLabelProps={{shrink:true}} inputProps={{min:startDate||undefined,max:reportDefaults.date}}/><Button variant="contained" onClick={onApplyRange} disabled={!startDate||!endDate||startDate>endDate}>Apply dates</Button></Stack></Paper>
    <Box className="admin-kpi-grid">
      <KpiCard label="Revenue collected" value={formatCurrency(Number(current?.revenue || 0))} current={current?.revenue} previous={previous?.revenue} days={days} note="Paid orders · includes fees and GST" />
      <KpiCard label="Paid orders" value={Number(current?.orderCount || 0).toLocaleString()} current={current?.orderCount} previous={previous?.orderCount} days={days} note="Successful payments only" />
      <KpiCard label="Average order value" value={formatCurrency(Number(current?.averageOrderValue || 0))} current={current?.averageOrderValue} previous={previous?.averageOrderValue} days={days} note="Collected revenue ÷ paid orders" />
      <KpiCard label="Items sold" value={Number(current?.quantitySold || 0).toLocaleString()} current={current?.quantitySold} previous={previous?.quantitySold} days={days} note={`${Number(current?.customerCount || 0).toLocaleString()} unique buyers`} />
    </Box>
    <Box className="admin-analytics-grid">
      <Paper className="admin-section-card admin-chart-card"><Stack direction="row" justifyContent="space-between" alignItems="flex-start" spacing={2}><Box><Typography variant="h6">Revenue over time</Typography><Typography variant="body2" color="text.secondary">Daily successful order totals · {current?.startDate} to {current?.endDate}</Typography></Box><Chip size="small" label={`${days} days`} variant="outlined" /></Stack>{Number(current?.orderCount)>0?<RevenueChart points={points}/>:<EmptyInsight>No paid orders in this range yet. Your daily revenue trend will appear here after the next purchase.</EmptyInsight>}</Paper>
      <Paper className="admin-section-card admin-insight-card"><Typography variant="h6">Customer loyalty</Typography><Typography variant="body2" color="text.secondary">Buyers in this period with a previous successful order</Typography><Box className="admin-loyalty-value"><Typography component="strong">{customerRate.toFixed(1)}%</Typography><Chip size="small" color="success" variant="outlined" label={`${Number(current?.returningCustomerCount || 0)} returning`} /></Box><Box className="admin-loyalty-track"><span style={{width:`${Math.min(100,customerRate)}%`}} /></Box><Divider sx={{my:2}} /><Stack direction="row" justifyContent="space-between"><Typography variant="body2" color="text.secondary">Unique buyers</Typography><Typography fontWeight={700}>{Number(current?.customerCount || 0).toLocaleString()}</Typography></Stack><Typography variant="caption" color="text.secondary" sx={{display:'block',mt:1}}>Repeat-buyer share is based on DigiCart order history. Traffic and conversion analytics are not collected yet.</Typography></Paper>
    </Box>
    <Box className="admin-analytics-grid admin-lower-grid">
      <Paper className="admin-section-card"><Stack direction="row" justifyContent="space-between" alignItems="flex-start" spacing={1}><Box><Typography variant="h6">Top products</Typography><Typography variant="body2" color="text.secondary">Ranked by units sold in this period</Typography></Box><Button size="small" onClick={onManageProducts}>Manage catalog</Button></Stack>{data?.topProducts?.length ? <Box className="admin-ranking-list">{data.topProducts.map((product,index)=><Box key={product.productId} className="admin-ranking-row"><span className="admin-ranking-number">{String(index+1).padStart(2,'0')}</span><Box className="admin-ranking-name"><Typography fontWeight={650} noWrap>{product.productName}</Typography><Typography variant="caption" color="text.secondary">{product.categoryName} · {product.quantitySold} sold</Typography></Box><Typography fontWeight={700}>{formatCurrency(Number(product.revenue || 0))}</Typography></Box>)}</Box> : <EmptyInsight>No paid product sales in this period</EmptyInsight>}</Paper>
      <Paper className="admin-section-card"><Typography variant="h6">Sales by category</Typography><Typography variant="body2" color="text.secondary">Product line revenue, excluding platform fee and GST</Typography>{data?.categories?.length ? <Stack spacing={1.7} className="admin-category-bars">{data.categories.slice().sort((a,b)=>Number(b.productRevenue)-Number(a.productRevenue)).map(category=><Box key={category.categoryName}><Stack direction="row" justifyContent="space-between" spacing={2} sx={{mb:.55}}><Typography variant="body2" fontWeight={650}>{category.categoryName}</Typography><Typography variant="body2">{formatCurrency(Number(category.productRevenue || 0))}</Typography></Stack><Box className="admin-category-track"><span style={{width:`${Math.max(3,Number(category.productRevenue)/categoryMax*100)}%`}} /></Box></Box>)}</Stack> : <EmptyInsight>No category sales in this period</EmptyInsight>}</Paper>
    </Box>
    <Paper className="admin-section-card admin-recent-orders-card"><Stack direction="row" justifyContent="space-between" alignItems="flex-start" spacing={1}><Box><Typography variant="h6">Recent orders</Typography><Typography variant="body2" color="text.secondary">Latest payment and order activity</Typography></Box><Chip size="small" variant="outlined" label={`${data?.recentOrders?.length || 0} shown`} /></Stack>{data?.recentOrders?.length ? <Box className="admin-recent-orders-list">{data.recentOrders.map(order=><Box className="admin-recent-order-row" key={order.orderId}><Box className="admin-order-number"><Typography fontWeight={700}>#{order.orderId}</Typography><Typography variant="caption" color="text.secondary">{order.customerName?.trim() || 'Customer'}</Typography></Box><Chip size="small" color={order.status==='SUCCESS'?'success':order.status==='PENDING'?'warning':order.status==='FAILED'?'error':'default'} label={order.status==='SUCCESS'?'Paid':order.status==='PENDING'?'Payment pending':order.status.toLowerCase()} /><Typography className="admin-order-time" variant="caption" color="text.secondary">{order.placedAt}</Typography><Typography fontWeight={700}>{formatCurrency(Number(order.totalAmount || 0))}</Typography></Box>)}</Box> : <EmptyInsight>No orders have been placed yet</EmptyInsight>}<Typography variant="caption" color="text.secondary" sx={{display:'block',mt:1.5}}>This reflects payment status. Delivery tracking will appear when DigiCart has fulfillment status data.</Typography></Paper>
    <Paper className="admin-section-card admin-inventory-card"><Stack direction={{xs:'column',md:'row'}} justifyContent="space-between" alignItems={{xs:'stretch',md:'center'}} spacing={2}><Box><Typography variant="h6">Inventory watch</Typography><Typography variant="body2" color="text.secondary">Active catalog stock needing attention ({data?.inventory?.lowStockThreshold||5} units or fewer)</Typography></Box><Stack direction="row" spacing={1} className="admin-stock-metrics"><Chip variant="outlined" label={`${data?.inventory?.activeProductCount || 0} active products`} /><Chip color={data?.inventory?.lowStockCount?'warning':'success'} label={`${data?.inventory?.lowStockCount || 0} low stock`} /><Chip color={data?.inventory?.outOfStockCount?'error':'default'} variant="outlined" label={`${data?.inventory?.outOfStockCount || 0} out of stock`} /></Stack></Stack>{data?.inventory?.lowStockProducts?.length ? <Box className="admin-low-stock-list">{data.inventory.lowStockProducts.map(item=><Box key={item.productId} className="admin-low-stock-row"><Box><Typography fontWeight={650}>{item.productName}</Typography><Typography variant="caption" color="text.secondary">{item.categoryName} · ID {item.productId}</Typography></Box><Chip size="small" color={item.stock===0?'error':'warning'} label={item.stock===0?'Out of stock':`${item.stock} left`} /></Box>)}</Box> : <Alert severity="success" sx={{mt:2}}>No active products are at or below {data?.inventory?.lowStockThreshold||5} units.</Alert>}</Paper>
    <Typography className="admin-dashboard-footnote" variant="caption" color="text.secondary">Revenue and order metrics include successful payments only. Period comparison uses the immediately preceding equal-length period.</Typography>
  </Stack>
}

function KpiCard({ label, value, current, previous, days, note }) {
  const now = Number(current || 0)
  const before = Number(previous || 0)
  const change = before === 0 ? now > 0 ? null : 0 : ((now - before) / before) * 100
  const positive = change === null ? now > 0 : change >= 0
  const changeLabel = change === null ? 'New' : `${change > 0 ? '+' : ''}${change.toFixed(1)}%`
  return <Card elevation={0} className="admin-kpi-card"><CardContent><Stack direction="row" alignItems="center" justifyContent="space-between"><Typography variant="body2" color="text.secondary">{label}</Typography><Chip size="small" className={`admin-kpi-change ${positive?'positive':'negative'}`} label={changeLabel} /></Stack><Typography className="admin-kpi-value">{value}</Typography><Typography variant="caption" color="text.secondary">{note}</Typography><Typography variant="caption" display="block" color="text.secondary" sx={{mt:.7}}>vs previous {days}-day period</Typography></CardContent></Card>
}

function RevenueChart({ points }) {
  const width=820, height=250, pad={top:18,right:16,bottom:35,left:58}
  const values=points.map(point=>point.revenue)
  const max=Math.max(1,...values)
  const chartWidth=width-pad.left-pad.right, chartHeight=height-pad.top-pad.bottom
  const coords=values.map((value,index)=>({x:pad.left+(points.length<2?chartWidth/2:index/(points.length-1)*chartWidth),y:pad.top+chartHeight-(value/max)*chartHeight,value}))
  const line=coords.map((point,index)=>`${index?'L':'M'} ${point.x} ${point.y}`).join(' ')
  const area=`${line} L ${pad.left+chartWidth} ${pad.top+chartHeight} L ${pad.left} ${pad.top+chartHeight} Z`
  const labels=[0,.25,.5,.75,1].map(ratio=>Math.round(ratio*(points.length-1)))
  return <Box className="admin-revenue-chart"><svg viewBox={`0 0 ${width} ${height}`} role="img" aria-label="Daily collected revenue chart">
    {[0,.5,1].map(ratio=>{const y=pad.top+chartHeight-ratio*chartHeight;return <g key={ratio}><line x1={pad.left} x2={width-pad.right} y1={y} y2={y} className="admin-chart-gridline"/><text x={pad.left-10} y={y+4} textAnchor="end" className="admin-chart-label">{formatCurrency(max*ratio)}</text></g>})}
    <path d={area} className="admin-chart-area"/><path d={line} className="admin-chart-line"/>
    {coords.map((point,index)=><circle key={points[index].date} cx={point.x} cy={point.y} r="3.4" className="admin-chart-point"><title>{points[index].date}: {formatCurrency(point.value)}</title></circle>)}
    {labels.map(index=><text key={index} x={coords[index]?.x||pad.left} y={height-8} textAnchor={index===0?'start':index===points.length-1?'end':'middle'} className="admin-chart-label">{points[index]?.date?formatShortDate(points[index].date):''}</text>)}
  </svg></Box>
}

function formatShortDate(date) {
  const [, month, day] = date.split('-')
  const months = ['Jan','Feb','Mar','Apr','May','Jun','Jul','Aug','Sep','Oct','Nov','Dec']
  return `${Number(day)} ${months[Number(month)-1]}`
}

function shiftIsoDate(value, offset) {
  let [year, month, day] = value.split('-').map(Number)
  for (let step = 0; step < offset; step++) {
    day += 1
    const leap = year % 4 === 0 && (year % 100 !== 0 || year % 400 === 0)
    const daysInMonth = [31, leap ? 29 : 28, 31, 30, 31, 30, 31, 31, 30, 31, 30, 31][month - 1]
    if (day > daysInMonth) { day = 1; month += 1 }
    if (month > 12) { month = 1; year += 1 }
  }
  return `${year}-${String(month).padStart(2,'0')}-${String(day).padStart(2,'0')}`
}

function EmptyInsight({ children }) { return <Box className="admin-insight-empty"><Typography variant="body2" color="text.secondary">{children}</Typography></Box> }

function ProductTable({ products, onEdit, onDeactivate, onVariants }) {
  return <Box className="admin-table-scroll"><Table size="small" className="admin-product-table"><colgroup><col style={{width:'32%'}}/><col style={{width:'21%'}}/><col style={{width:'13%'}}/><col style={{width:'9%'}}/><col style={{width:'11%'}}/><col style={{width:'14%'}}/></colgroup><TableHead><TableRow><TableCell>Product</TableCell><TableCell>Category</TableCell><TableCell align="center">Price</TableCell><TableCell align="center">Stock</TableCell><TableCell align="center">Status</TableCell><TableCell align="center">Actions</TableCell></TableRow></TableHead><TableBody>{products.map(product => <TableRow key={product.id}><TableCell><Stack direction="row" spacing={1.25} alignItems="center" className="admin-product-identity">{product.imageUrls?.[0] ? <img src={product.imageUrls[0]} alt="" className="admin-small-image" loading="lazy" /> : <span className="admin-small-image-placeholder" />}<Box sx={{minWidth:0}}><Typography fontWeight={700} noWrap title={product.name}>{product.name}</Typography><Typography variant="caption" color="text.secondary" noWrap>{product.sku?`SKU ${product.sku} · `:''}ID {product.id}{product.variants?.length ? ` · ${product.variants.length} options` : ''}</Typography></Box></Stack></TableCell><TableCell data-label="Category"><Typography noWrap title={product.categoryName}>{product.categoryName}</Typography></TableCell><TableCell data-label="Price" align="center">{formatCurrency(Number(product.price))}</TableCell><TableCell data-label="Stock" align="center">{product.stock}</TableCell><TableCell data-label="Status" align="center"><Chip size="small" color={product.active ? 'success' : 'default'} label={product.active ? 'Active' : 'Inactive'} /></TableCell><TableCell data-label="Actions" align="center"><Stack direction="row" spacing={.25} justifyContent="center" className="admin-product-actions"><Tooltip title="Edit product"><IconButton size="small" aria-label={`Edit ${product.name}`} onClick={()=>onEdit(product)}><EditOutlined fontSize="small"/></IconButton></Tooltip>{product.variants?.length > 0 && <Tooltip title="Manage options"><span><IconButton size="small" disabled={!product.active} aria-label={`Manage options for ${product.name}`} onClick={() => onVariants(product)}><SettingsOutlined fontSize="small"/></IconButton></span></Tooltip>}{product.active&&<Tooltip title="Deactivate product"><IconButton color="error" size="small" aria-label={`Deactivate ${product.name}`} onClick={() => onDeactivate(product)}><DeleteOutlineRounded fontSize="small"/></IconButton></Tooltip>}</Stack></TableCell></TableRow>)}{products.length === 0 && <TableRow><TableCell colSpan={6}><Typography color="text.secondary" align="center" sx={{ py: 3 }}>No products found.</Typography></TableCell></TableRow>}</TableBody></Table></Box>
}
function CustomerTable({ users, onSelect }) {
  return <Box className="admin-table-scroll"><Table size="small" className="admin-customer-table"><colgroup><col style={{width:'22%'}}/><col style={{width:'10%'}}/><col style={{width:'29%'}}/><col style={{width:'13%'}}/><col style={{width:'13%'}}/><col style={{width:'13%'}}/></colgroup><TableHead><TableRow><TableCell>Customer</TableCell><TableCell align="center">ID</TableCell><TableCell>Email</TableCell><TableCell align="center">Role</TableCell><TableCell align="center">Status</TableCell><TableCell align="center">Details</TableCell></TableRow></TableHead><TableBody>{users.map(customer => <TableRow key={customer.id}><TableCell><Typography noWrap>{customer.firstName} {customer.lastName}</Typography></TableCell><TableCell align="center">{customer.id}</TableCell><TableCell>{customer.email}</TableCell><TableCell align="center">{customer.role}</TableCell><TableCell align="center"><Chip size="small" label={customer.enabled ? 'Enabled' : 'Disabled'} color={customer.enabled ? 'success' : 'default'} /></TableCell><TableCell align="center"><Button size="small" onClick={() => onSelect(customer)}>Open</Button></TableCell></TableRow>)}</TableBody></Table></Box>
}
function CategoryDialog({ open, form, setForm, categories, saving, onClose, onSubmit }) {
  const set=(key,value)=>setForm(current=>({...current,[key]:value}))
  const roots=categories.filter(category=>!category.parentId&&category.active&&category.id!==form.id)
  const attributes=form.attributes||[]
  const changeAttribute=(index,key,value)=>set('attributes',attributes.map((attribute,i)=>i===index?{...attribute,[key]:value}:attribute))
  const addAttribute=()=>set('attributes',[...attributes,{key:'',label:'',type:'TEXT',required:false,filterable:false,unit:'',optionsText:'',variantDimension:false}])
  return <Dialog open={open} onClose={onClose} fullWidth maxWidth="md"><DialogTitle>{form.id?'Edit category':'Add category'}</DialogTitle><Box component="form" onSubmit={onSubmit}><DialogContent><Stack spacing={1.6} sx={{pt:1}}><TextField label="Category name" value={form.name} onChange={event=>set('name',event.target.value)} required inputProps={{maxLength:100}}/><TextField label="Description" value={form.description||''} onChange={event=>set('description',event.target.value)} multiline minRows={2}/><FormControl fullWidth><InputLabel>Parent category</InputLabel><Select label="Parent category" value={form.parentId||''} onChange={event=>set('parentId',event.target.value)}><MenuItem value="">Top-level category</MenuItem>{roots.map(category=><MenuItem key={category.id} value={String(category.id)}>{category.name}</MenuItem>)}</Select></FormControl><TextField label="Display order" type="number" value={form.displayOrder??0} onChange={event=>set('displayOrder',event.target.value)} inputProps={{min:0,step:1}}/><TextField label="Category image URL" value={form.imageUrl||''} onChange={event=>set('imageUrl',event.target.value)} placeholder="https://…" helperText="Optional public image URL"/>{form.imageUrl&&<ImageLinkPreview url={form.imageUrl} index={0}/>}<FormControl><InputLabel>Status</InputLabel><Select label="Status" value={form.active?'active':'disabled'} onChange={event=>set('active',event.target.value==='active')}><MenuItem value="active">Active</MenuItem><MenuItem value="disabled">Disabled</MenuItem></Select></FormControl>
    <Divider/><Stack direction="row" justifyContent="space-between" alignItems="center"><Box><Typography fontWeight={700}>Product fields</Typography><Typography variant="caption" color="text.secondary">Define the details admins enter for products in this category.</Typography></Box><Button onClick={addAttribute}>Add field</Button></Stack>
    {attributes.map((attribute,index)=><Paper key={`attribute-${index}`} variant="outlined" sx={{p:1.25}}><Stack spacing={1}><Stack direction={{xs:'column',sm:'row'}} spacing={1}><TextField size="small" label="Field label" value={attribute.label} onChange={event=>changeAttribute(index,'label',event.target.value)} placeholder="Material" required fullWidth/><FormControl size="small" fullWidth><InputLabel>Field type</InputLabel><Select label="Field type" value={attribute.type||'TEXT'} onChange={event=>changeAttribute(index,'type',event.target.value)}>{[['TEXT','Text'],['NUMBER','Number'],['SELECT','Single choice'],['MULTI_SELECT','Multiple choice'],['BOOLEAN','Yes / no']].map(([value,label])=><MenuItem key={value} value={value}>{label}</MenuItem>)}</Select></FormControl><TextField size="small" label="Unit (optional)" value={attribute.unit||''} onChange={event=>changeAttribute(index,'unit',event.target.value)} sx={{maxWidth:150}}/></Stack>
      {['SELECT','MULTI_SELECT'].includes(attribute.type)&&<TextField size="small" label="Choices (comma separated)" value={attribute.optionsText||''} onChange={event=>changeAttribute(index,'optionsText',event.target.value)} placeholder="Leather, Canvas, Synthetic" required fullWidth/>}
      <Stack direction={{xs:'column',sm:'row'}} spacing={1}><FormControl size="small" fullWidth><InputLabel>Required</InputLabel><Select label="Required" value={attribute.required?'yes':'no'} onChange={event=>changeAttribute(index,'required',event.target.value==='yes')}><MenuItem value="yes">Required</MenuItem><MenuItem value="no">Optional</MenuItem></Select></FormControl><FormControl size="small" fullWidth><InputLabel>Store filter</InputLabel><Select label="Store filter" value={attribute.filterable?'yes':'no'} onChange={event=>changeAttribute(index,'filterable',event.target.value==='yes')}><MenuItem value="yes">Show as filter</MenuItem><MenuItem value="no">Details only</MenuItem></Select></FormControl>{attribute.type==='SELECT'&&<FormControl size="small" fullWidth><InputLabel>Variant option</InputLabel><Select label="Variant option" value={attribute.variantDimension?'yes':'no'} onChange={event=>changeAttribute(index,'variantDimension',event.target.value==='yes')}><MenuItem value="yes">Use for product variants</MenuItem><MenuItem value="no">Product detail only</MenuItem></Select></FormControl>}<Button color="error" onClick={()=>set('attributes',attributes.filter((_,i)=>i!==index))}>Remove</Button></Stack>
    </Stack></Paper>)}
    </Stack></DialogContent><DialogActions><Button onClick={onClose}>Cancel</Button><Button type="submit" variant="contained" disabled={saving}>{saving?'Saving…':form.id?'Save changes':'Create category'}</Button></DialogActions></Box></Dialog>
}

function BrandDialog({ open, form, setForm, saving, onClose, onSubmit }) {
  const set=(key,value)=>setForm(current=>({...current,[key]:value}))
  return <Dialog open={open} onClose={onClose} fullWidth maxWidth="sm"><DialogTitle>{form.id?'Edit brand':'Add brand'}</DialogTitle><Box component="form" onSubmit={onSubmit}><DialogContent><Stack spacing={1.6} sx={{pt:1}}><TextField label="Brand name" value={form.name} onChange={event=>set('name',event.target.value)} required inputProps={{maxLength:100}}/><TextField label="Description" value={form.description||''} onChange={event=>set('description',event.target.value)} multiline minRows={2}/><TextField label="Logo image URL" value={form.logoUrl||''} onChange={event=>set('logoUrl',event.target.value)} placeholder="https://…" helperText="Optional public image URL"/>{form.logoUrl&&<ImageLinkPreview url={form.logoUrl} index={0}/>}<FormControl><InputLabel>Status</InputLabel><Select label="Status" value={form.active?'active':'disabled'} onChange={event=>set('active',event.target.value==='active')}><MenuItem value="active">Active</MenuItem><MenuItem value="disabled">Disabled</MenuItem></Select></FormControl></Stack></DialogContent><DialogActions><Button onClick={onClose}>Cancel</Button><Button type="submit" variant="contained" disabled={saving}>{saving?'Saving…':form.id?'Save changes':'Create brand'}</Button></DialogActions></Box></Dialog>
}

function ProductDialog({ open, form, setForm, categories, brands, saving, onClose, onSubmit }) {
  const editing=Boolean(form.id)
  const [imageError, setImageError] = useState('')
  const [variantError, setVariantError] = useState('')
  const [specificationError, setSpecificationError] = useState('')
  const set = (key, value) => setForm(current => ({ ...current, [key]: value }))
  const selectedCategory=categories.find(item=>String(item.id)===String(form.categoryId))
  const categoryFields=selectedCategory?.attributes||[]
  const customSpecifications=form.customSpecifications||[]
  const dimensions=form.dimensions||[]
  const parsedDimensions=dimensions.map(item=>({name:(item.name||'').trim(),values:String(item.valuesText||'').split(',').map(value=>value.trim()).filter(Boolean)}))
  function selectCategory(categoryId) {
    const category=categories.find(item=>String(item.id)===String(categoryId))
    const defaults=(category?.attributes||[]).filter(field=>field.variantDimension).map(field=>({name:field.label,valuesText:(field.options||[]).join(', ')}))
    setForm(current=>({...current,categoryId,attributes:{},variants:current.categoryId?[]:current.variants,dimensions:current.categoryId||current.dimensions.length?current.dimensions:defaults}))
  }
  function addDimension() { set('dimensions',[...dimensions,{name:'',valuesText:''}]) }
  function addCustomSpecification() { set('customSpecifications',[...customSpecifications,{label:'',value:''}]) }
  function editCustomSpecification(index,key,value) { set('customSpecifications',customSpecifications.map((item,i)=>i===index?{...item,[key]:value}:item)) }
  function removeCustomSpecification(index) { set('customSpecifications',customSpecifications.filter((_,i)=>i!==index)) }
  function editDimension(index,key,value) { set('dimensions',dimensions.map((dimension,i)=>i===index?{...dimension,[key]:value}:dimension)) }
  function removeDimension(index) {
    const removedName=dimensions[index]?.name?.trim()
    setForm(current=>({...current,dimensions:current.dimensions.filter((_,i)=>i!==index),variants:current.variants.map(variant=>{const options={...variant.options};if(removedName)delete options[removedName];return {...variant,options}})}))
  }
  const imageUrls = form.imageUrls.split(/\r?\n/).map(value => value.trim()).filter(Boolean)
  const invalidImageUrls = imageUrls.filter(value => {
    try { const url = new URL(value); return !['http:', 'https:'].includes(url.protocol) || !url.hostname }
    catch { return true }
  })
  function submit(event) {
    setImageError('')
    setVariantError('')
    setSpecificationError('')
    if (imageUrls.length > 12) { event.preventDefault(); setImageError('Add up to 12 image links.'); return }
    if (invalidImageUrls.length) { event.preventDefault(); setImageError('Each image link must be a complete HTTP or HTTPS URL.'); return }
    if(dimensions.length>6){event.preventDefault();setVariantError('A product can have up to 6 option fields.');return}
    const validDimensions=parsedDimensions.filter(item=>item.name&&item.values.length)
    if(dimensions.length&&validDimensions.length!==dimensions.length){event.preventDefault();setVariantError('Complete every option name and choice list, or remove the unfinished option field.');return}
    if(new Set(validDimensions.map(item=>item.name.toLowerCase())).size!==validDimensions.length){event.preventDefault();setVariantError('Option field names must be unique.');return}
    if(validDimensions.length&&!form.variants.length){event.preventDefault();setVariantError('Generate combinations or add at least one variant before saving.');return}
    if(form.variants.length) {
      if(!validDimensions.length||form.variants.some(variant=>validDimensions.some(dimension=>!variant.options?.[dimension.name]))) {
        event.preventDefault(); setVariantError('Complete every option value on each variant before saving.'); return
      }
      const keys=form.variants.map(variant=>validDimensions.map(dimension=>`${dimension.name.toLowerCase()}=${variant.options[dimension.name].toLowerCase()}`).join('&'))
      if(new Set(keys).size!==keys.length) { event.preventDefault(); setVariantError('Each variant combination must be unique.'); return }
    }
    const filledSpecifications=customSpecifications.filter(item=>String(item.label||'').trim()||String(item.value||'').trim())
    if(filledSpecifications.some(item=>!String(item.label||'').trim()||!String(item.value||'').trim())) { event.preventDefault(); setSpecificationError('Enter both a name and value for each added product detail, or remove the empty row.'); return }
    const customKeys=filledSpecifications.map(item=>specificationKey(item.label))
    const categoryKeys=new Set(categoryFields.filter(field=>!field.variantDimension).map(field=>field.key))
    if(customKeys.some(key=>!key)) { event.preventDefault(); setSpecificationError('Use a detail name with letters or numbers, such as Strap material.'); return }
    if(new Set(customKeys).size!==customKeys.length||customKeys.some(key=>categoryKeys.has(key))) { event.preventDefault(); setSpecificationError('Each additional detail must have a unique name and must not duplicate a category specification.'); return }
    onSubmit(event)
  }
  function generateVariants() {
    setVariantError('')
    const usable=parsedDimensions.filter(item=>item.name&&item.values.length)
    let combinations=[{}]
    for(const dimension of usable) combinations=combinations.flatMap(current=>dimension.values.map(value=>({...current,[dimension.name]:value})))
    if(combinations.length>300){setVariantError('This creates more than 300 combinations. Reduce the choices or add variants individually.');return}
    const canonical=options=>Object.entries(options).sort(([a],[b])=>a.localeCompare(b,undefined,{sensitivity:'base'})).map(([name,value])=>`${name.toLowerCase()}=${value.toLowerCase()}`).join('&')
    const existing=new Set((form.existingVariants||[]).map(variant=>canonical(variant.options||{})))
    const current=new Set((form.variants||[]).map(variant=>canonical(variant.options||{})))
    const additions=combinations.filter(options=>!existing.has(canonical(options))&&!current.has(canonical(options)))
    if(!additions.length){setVariantError('All configured combinations already exist. Add a new choice or enter a different variant.');return}
    set('variants',[...form.variants,...additions.map(options=>({options,sku:'',stock:'0',price:'',description:'',imageUrl:''}))])
  }
  function addAnotherVariant() {
    setVariantError('')
    const usable=parsedDimensions.filter(item=>item.name&&item.values.length)
    if(!usable.length||usable.length!==dimensions.length)return
    set('variants',[...form.variants,{options:Object.fromEntries(usable.map(item=>[item.name,''])),sku:'',stock:'0',price:'',description:'',imageUrl:''}])
  }
  const editVariant=(index,key,value)=>setForm(current=>({...current,variants:current.variants.map((variant,i)=>i===index?{...variant,[key]:value}:variant)}))
  return <Dialog open={open} onClose={onClose} fullWidth maxWidth="md" scroll="paper" className="admin-product-dialog"><DialogTitle><Typography variant="h5" fontWeight={750}>{editing?'Edit product':'Add a product'}</Typography></DialogTitle><Box component="form" onSubmit={submit}><DialogContent dividers><Stack spacing={2} sx={{ pt: .5, '& > :nth-child(6)': { order: 4 }, '& > :nth-child(7)': { order: 2 }, '& > :nth-child(8)': { order: 3 } }}><Stack direction={{xs:'column',sm:'row'}} spacing={1.5}><TextField label="Product name" value={form.name} onChange={event=>set('name',event.target.value)} inputProps={{maxLength:200}} required fullWidth/><TextField label="SKU" value={form.sku||''} onChange={event=>set('sku',event.target.value)} inputProps={{maxLength:100}} fullWidth/></Stack><FormControl fullWidth><InputLabel>Brand</InputLabel><Select label="Brand" value={form.brand||''} onChange={event=>set('brand',event.target.value)}><MenuItem value="">No brand</MenuItem>{brands.filter(brand=>brand.active||brand.name===form.brand).map(brand=><MenuItem key={brand.id} value={brand.name}>{brand.name}{!brand.active?' (disabled)':''}</MenuItem>)}</Select></FormControl><TextField label="Description" value={form.description} onChange={event=>set('description',event.target.value)} multiline minRows={3} required fullWidth/><Stack direction={{xs:'column',sm:'row'}} spacing={1.5}><TextField label="Selling price (INR)" type="number" value={form.price} onChange={event=>set('price',event.target.value)} inputProps={{min:.01,step:.01}} required fullWidth/><TextField label="Original price (optional)" type="number" value={form.originalPrice} onChange={event=>set('originalPrice',event.target.value)} inputProps={{min:.01,step:.01}} fullWidth/>{!editing&&<TextField label={form.variants.length?'Stock across options':'Starting stock'} type="number" value={form.variants.length?form.variants.reduce((sum,variant)=>sum+Number(variant.stock||0),0):form.stock} onChange={event=>set('stock',event.target.value)} inputProps={{min:0,step:1}} disabled={form.variants.length>0} required fullWidth/>}</Stack><FormControl required fullWidth><InputLabel>Category</InputLabel><Select label="Category" value={form.categoryId} onChange={event=>selectCategory(event.target.value)}>{categories.filter(category=>category.active).map(category=><MenuItem key={category.id} value={String(category.id)}>{category.parentName?`${category.parentName} / ${category.name}`:category.name}</MenuItem>)}</Select>{categories.length===0&&<Typography variant="caption" color="error" sx={{mt:.75}}>Create a category before adding a product.</Typography>}</FormControl><Box><TextField label="Product image URLs" value={form.imageUrls} onChange={event=>{set('imageUrls',event.target.value);setImageError('')}} multiline minRows={2} maxRows={5} fullWidth helperText="One public HTTP or HTTPS image link per line." error={Boolean(imageError)} /><Stack direction="row" justifyContent="space-between" sx={{mt:.5}}><Typography variant="caption" color={imageError?'error':'text.secondary'}>{imageError || `${imageUrls.length} of 12 image links`}</Typography>{form.imageUrls&&<Button size="small" color="inherit" onClick={()=>{set('imageUrls','');setImageError('')}}>Clear</Button>}</Stack>{imageUrls.length>0&&<Box className="admin-image-preview-grid">{imageUrls.map((url,index)=><ImageLinkPreview key={`${index}-${url}`} url={url} index={index}/>)}</Box>}</Box>
    <TextField label="Product video URL (optional)" value={form.videoUrl||''} onChange={event=>set('videoUrl',event.target.value)} fullWidth helperText="Add a public MP4, WebM or MOV link, or a YouTube or Vimeo link. It will appear on the product page." inputProps={{maxLength:2048}} />
    <Paper variant="outlined" sx={{p:2,borderRadius:2}}><Stack spacing={1.5}><Box><Typography variant="subtitle1" fontWeight={700}>Product specifications</Typography><Typography variant="body2" color="text.secondary">Add descriptive details customers can review, such as shoe material or watch movement. These do not change stock.</Typography></Box>{!form.categoryId&&<Alert severity="info">Choose a category above to load its reusable fields. You can add product-specific details here now.</Alert>}{categoryFields.some(field=>!field.variantDimension)&&<><Typography variant="subtitle2" fontWeight={700}>Category details</Typography><Stack direction={{xs:'column',sm:'row'}} flexWrap="wrap" gap={1.25}>{categoryFields.filter(field=>!field.variantDimension).map(field=><Box key={field.key} sx={{width:{xs:'100%',sm:'calc(50% - 10px)'}}}>{['SELECT','BOOLEAN','MULTI_SELECT'].includes(field.type)?<FormControl fullWidth size="small"><InputLabel>{field.label}{field.required?' *':''}</InputLabel><Select multiple={field.type==='MULTI_SELECT'} label={`${field.label}${field.required?' *':''}`} value={field.type==='MULTI_SELECT'?String(form.attributes?.[field.key]||'').split(',').filter(Boolean):form.attributes?.[field.key]||''} onChange={event=>setForm(current=>({...current,attributes:{...current.attributes,[field.key]:field.type==='MULTI_SELECT'?event.target.value.join(','):event.target.value}}))} required={field.required} renderValue={value=>Array.isArray(value)?value.join(', '):value}><MenuItem value="">Not specified</MenuItem>{(field.type==='BOOLEAN'?['Yes','No']:(field.options||[])).map(value=><MenuItem key={value} value={field.type==='BOOLEAN'?String(value==='Yes'):value}>{value}</MenuItem>)}</Select></FormControl>:<TextField size="small" fullWidth type={field.type==='NUMBER'?'number':'text'} label={`${field.label}${field.unit?` (${field.unit})`:''}`} value={form.attributes?.[field.key]||''} required={field.required} onChange={event=>setForm(current=>({...current,attributes:{...current.attributes,[field.key]:event.target.value}}))} inputProps={field.type==='NUMBER'?{step:'any'}:{maxLength:500}}/>}</Box>)}</Stack></>}{customSpecifications.map((item,index)=><Stack key={`spec-${index}`} direction={{xs:'column',sm:'row'}} spacing={1} alignItems={{sm:'flex-start'}}><TextField size="small" fullWidth label="Detail name" placeholder="Strap material" value={item.label} onChange={event=>editCustomSpecification(index,'label',event.target.value)} inputProps={{maxLength:60}}/><TextField size="small" fullWidth label="Value" placeholder="Stainless steel" value={item.value} onChange={event=>editCustomSpecification(index,'value',event.target.value)} inputProps={{maxLength:500}}/><Button color="error" onClick={()=>removeCustomSpecification(index)}>Remove</Button></Stack>)}{specificationError&&<Alert severity="error">{specificationError}</Alert>}<Box><Button size="small" variant="outlined" onClick={addCustomSpecification} disabled={customSpecifications.length>=80}>Add product detail</Button></Box></Stack></Paper>
    <ProductVariantBuilder dimensions={dimensions} parsedDimensions={parsedDimensions} variants={form.variants||[]} existingVariants={form.existingVariants||[]} error={variantError} onAddDimension={addDimension} onEditDimension={editDimension} onRemoveDimension={removeDimension} onGenerate={generateVariants} onAddVariant={addAnotherVariant} onEditVariant={editVariant} onRemoveVariant={index=>set('variants',form.variants.filter((_,i)=>i!==index))} />
    </Stack></DialogContent><DialogActions><Button onClick={onClose}>Cancel</Button><Button type="submit" variant="contained" disabled={saving}>{saving?'Saving…':editing?'Save changes':'Add product'}</Button></DialogActions></Box></Dialog>
}
function ProductVariantBuilder({ dimensions, parsedDimensions, variants, existingVariants, error, onAddDimension, onEditDimension, onRemoveDimension, onGenerate, onAddVariant, onEditVariant, onRemoveVariant }) {
  return <Paper variant="outlined" className="admin-options-panel"><Stack spacing={1.5}>
    <Stack direction={{xs:'column',sm:'row'}} justifyContent="space-between" alignItems={{sm:'center'}} spacing={1}><Box><Typography fontWeight={700}>Options and variants</Typography><Typography variant="caption" color="text.secondary">Use for customer choices that can change stock, such as size or colour. Add descriptive facts like strap material under Product specifications.</Typography></Box><Button size="small" variant="outlined" onClick={onAddDimension}>Add option field</Button></Stack>
    {existingVariants.length>0&&<Box><Typography variant="caption" color="text.secondary">Existing options ({existingVariants.length})</Typography><Stack direction="row" flexWrap="wrap" gap={.75} sx={{mt:.5}}>{existingVariants.map(variant=><Chip key={variant.id} size="small" variant="outlined" label={variant.label}/>)}</Stack></Box>}
    {dimensions.map((dimension,index)=><Stack key={`dimension-${index}`} direction={{xs:'column',sm:'row'}} spacing={1}><TextField size="small" label="Option name" placeholder="Size or Colour" value={dimension.name} onChange={event=>onEditDimension(index,'name',event.target.value)} fullWidth/><TextField size="small" label="Available choices" placeholder="UK 6, UK 7, UK 8" helperText="Separate choices with commas" value={dimension.valuesText} onChange={event=>onEditDimension(index,'valuesText',event.target.value)} fullWidth/><Button color="error" onClick={()=>onRemoveDimension(index)}>Remove</Button></Stack>)}
    {error&&<Alert severity="error">{error}</Alert>}
    <Stack direction="row" flexWrap="wrap" gap={1}><Button size="small" variant="contained" onClick={onGenerate} disabled={!parsedDimensions.length||parsedDimensions.some(item=>!item.name||!item.values.length)}>Generate combinations</Button><Button size="small" variant="outlined" onClick={onAddVariant} disabled={!parsedDimensions.length||parsedDimensions.some(item=>!item.name||!item.values.length)}>Add another variant</Button></Stack>
    {variants.length>0&&<Box className="admin-variant-list">{variants.map((variant,index)=><Paper key={`variant-${index}`} variant="outlined" className="admin-variant-row"><Stack spacing={1}><Stack direction="row" justifyContent="space-between" alignItems="center"><Typography variant="subtitle2" fontWeight={700}>Variant {index+1}</Typography><IconButton size="small" color="error" aria-label={`Remove variant ${index+1}`} onClick={()=>onRemoveVariant(index)}><DeleteOutlineRounded/></IconButton></Stack><Stack direction={{xs:'column',sm:'row'}} flexWrap="wrap" gap={1}>{parsedDimensions.map(dimension=><FormControl key={dimension.name} size="small" sx={{minWidth:150,flex:1}}><InputLabel>{dimension.name||'Option'}</InputLabel><Select label={dimension.name||'Option'} value={variant.options?.[dimension.name]||''} onChange={event=>onEditVariant(index,'options',{...variant.options,[dimension.name]:event.target.value})}><MenuItem value="">Choose {dimension.name||'option'}</MenuItem>{dimension.values.map(value=><MenuItem key={value} value={value}>{value}</MenuItem>)}</Select></FormControl>)}<TextField size="small" label="SKU (optional)" value={variant.sku||''} onChange={event=>onEditVariant(index,'sku',event.target.value)} sx={{minWidth:145,flex:1}}/><TextField size="small" label="Stock" type="number" value={variant.stock??0} onChange={event=>onEditVariant(index,'stock',event.target.value)} inputProps={{min:0,step:1}} sx={{minWidth:100,flex:1}}/><TextField size="small" label="Price override (optional)" type="number" value={variant.price??''} onChange={event=>onEditVariant(index,'price',event.target.value)} inputProps={{min:.01,step:.01}} sx={{minWidth:165,flex:1}}/><TextField size="small" label="Image URL (optional)" value={variant.imageUrl||''} onChange={event=>onEditVariant(index,'imageUrl',event.target.value)} sx={{minWidth:200,flex:2}}/><TextField size="small" label="Description (optional)" value={variant.description||''} onChange={event=>onEditVariant(index,'description',event.target.value)} sx={{minWidth:200,flex:2}}/></Stack></Stack></Paper>)}</Box>}
  </Stack></Paper>
}
function ImageLinkPreview({ url, index }) {
  const [failed, setFailed] = useState(false)
  return <Paper variant="outlined" className="admin-image-preview" title={url}>
    {failed ? <Box className="admin-image-preview-empty"><Typography variant="caption">Image {index + 1} could not be loaded</Typography></Box> : <img src={url} alt={`Product preview ${index + 1}`} loading="lazy" onError={() => setFailed(true)} />}
    <Typography variant="caption" noWrap title={url}>Image {index + 1}</Typography>
  </Paper>
}
function VariantManagementDialog({ product, onClose, onSaved, onError }) {
  const [draftState,setDraftState]=useState({productId:null,drafts:[]})
  const [busy,setBusy]=useState(false)
  const drafts=product&&draftState.productId===product.id?draftState.drafts:(product?.variants||[]).map(variant=>({...variant,price:variant.price??''}))
  const changeDrafts=update=>setDraftState({productId:product?.id,drafts:update(drafts)})
  async function save(variant) {
    setBusy(true)
    try { await apiClient.adminRequest(`/products/${product.id}/variants/${variant.id}`,{method:'PUT',body:{stock:Number(variant.stock),price:variant.price===''?null:Number(variant.price),description:variant.description||null,imageUrl:variant.imageUrl||null,sku:variant.sku||null,active:variant.active}}); await onSaved() }
    catch(error){onError(error.message||'Could not update this option.')} finally {setBusy(false)}
  }
  return <Dialog open={Boolean(product)} onClose={onClose} fullWidth maxWidth="md"><DialogTitle>Manage options · {product?.name}</DialogTitle><DialogContent><Stack spacing={1.5} sx={{pt:1}}>{drafts.map((variant,index)=><Paper key={variant.id} variant="outlined" sx={{p:1.5}}><Stack spacing={1}><Typography fontWeight={700}>{variant.label}</Typography><Stack direction={{xs:'column',sm:'row'}} spacing={1}><TextField size="small" label="Stock" type="number" value={variant.stock} onChange={event=>changeDrafts(current=>current.map((item,i)=>i===index?{...item,stock:event.target.value}:item))} inputProps={{min:0,step:1}}/><TextField size="small" label="Price override" type="number" value={variant.price} onChange={event=>changeDrafts(current=>current.map((item,i)=>i===index?{...item,price:event.target.value}:item))} inputProps={{min:.01,step:.01}}/><TextField size="small" label="Image URL" fullWidth value={variant.imageUrl||''} onChange={event=>changeDrafts(current=>current.map((item,i)=>i===index?{...item,imageUrl:event.target.value}:item))}/></Stack><TextField size="small" label="Variant SKU" value={variant.sku||''} onChange={event=>changeDrafts(current=>current.map((item,i)=>i===index?{...item,sku:event.target.value}:item))}/><TextField size="small" label="Option description" multiline value={variant.description||''} onChange={event=>changeDrafts(current=>current.map((item,i)=>i===index?{...item,description:event.target.value}:item))}/><Stack direction="row" justifyContent="space-between" alignItems="center"><Button color={variant.active?'error':'success'} onClick={()=>changeDrafts(current=>current.map((item,i)=>i===index?{...item,active:!item.active}:item))}>{variant.active?'Mark unavailable':'Make available'}</Button><Button variant="contained" size="small" disabled={busy} onClick={()=>save(variant)}>Save option</Button></Stack></Stack></Paper>)}</Stack></DialogContent><DialogActions><Button onClick={onClose}>Done</Button></DialogActions></Dialog>
}
function CustomerDialog({ open, customer, form, setForm, orders, onClose, onSubmit }) {
  if (!form) return null
  const set = (key, value) => setForm(current => ({ ...current, [key]: value }))
  return <Dialog open={open} onClose={onClose} fullWidth maxWidth="md"><DialogTitle>Customer · ID {customer?.id}</DialogTitle><Box component="form" onSubmit={onSubmit}><DialogContent><Stack spacing={2} sx={{pt:1}}><Paper variant="outlined" sx={{p:1.5}}><Typography fontWeight={700} sx={{mb:1}}>Profile</Typography><Stack direction={{xs:'column',sm:'row'}} spacing={1.5}><TextField label="First name" value={form.firstName} onChange={event => set('firstName', event.target.value)} required fullWidth /><TextField label="Last name" value={form.lastName} onChange={event => set('lastName', event.target.value)} required fullWidth /></Stack><TextField sx={{mt:1.5}} label="Email" type="email" value={form.email} onChange={event => set('email', event.target.value)} required fullWidth/><Typography variant="body2" color="text.secondary" sx={{mt:1}}>Created: {customer?.createdAt ? new Date(customer.createdAt).toLocaleDateString() : '—'}</Typography><FormControl size="small" sx={{mt:1.5,minWidth:200}}><InputLabel>Account status</InputLabel><Select label="Account status" value={form.enabled ? 'enabled' : 'disabled'} onChange={event => set('enabled', event.target.value === 'enabled')}><MenuItem value="enabled">Enabled</MenuItem><MenuItem value="disabled">Disabled</MenuItem></Select></FormControl></Paper><Paper variant="outlined" sx={{p:1.5}}><Typography fontWeight={700} sx={{mb:1}}>Order history · {orders?.totalElements||0} total</Typography><Stack spacing={1}>{(orders?.items||[]).map(order=><Stack key={order.orderId} direction={{xs:'column',sm:'row'}} spacing={1} justifyContent="space-between" sx={{p:1,borderBottom:'1px solid',borderColor:'divider'}}><Box><Typography fontWeight={650}>Order #{order.orderId} · {order.paymentStatus==='SUCCESS'?'Paid':order.paymentStatus}</Typography><Typography variant="caption" color="text.secondary">{order.placedAt?new Date(order.placedAt).toLocaleString():'—'} · {order.items?.length||0} lines · {order.fulfillmentStatus}</Typography></Box><Typography fontWeight={700}>{formatCurrency(Number(order.totalAmount||0))}</Typography></Stack>)}{!orders?.items?.length&&<Typography variant="body2" color="text.secondary">No orders have been placed by this customer.</Typography>}</Stack></Paper><Alert severity="info">Passwords, session tokens, and payment credentials are never shown.</Alert></Stack></DialogContent><DialogActions><Button onClick={onClose}>Close</Button><Button type="submit" variant="contained">Save changes</Button></DialogActions></Box></Dialog>
}

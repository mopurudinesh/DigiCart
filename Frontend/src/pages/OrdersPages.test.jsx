import { cleanup, render, screen, waitFor } from '@testing-library/react'
import { afterEach, beforeEach, describe, expect, it, vi } from 'vitest'
import { MemoryRouter, Route, Routes } from 'react-router-dom'
import OrdersPage from './OrdersPage.jsx'
import OrderDetailsPage from './OrderDetailsPage.jsx'
import { storePaths } from '../app/storePaths.js'

const ordersApiMock = vi.hoisted(() => ({ list: vi.fn(), get: vi.fn() }))
vi.mock('../api/ordersApi.js', () => ({ ordersApi: ordersApiMock }))
vi.mock('../components/layout/StoreHeader.jsx', () => ({ default: () => <header>DigiCart header</header> }))
vi.mock('../components/layout/StoreFooter.jsx', () => ({ default: () => <footer>DigiCart footer</footer> }))

const historicalItem = {
  lineId: 21,
  productName: 'Original trail boot',
  productDescription: 'Saved purchase description',
  imageUrl: null,
  categoryName: 'Boots',
  quantity: 1,
  unitPrice: '2499.00',
  lineTotal: '2499.00',
}
const historicalOrder = {
  orderId: 7,
  status: 'SUCCESS',
  placedAt: '2026-11-30T10:00:00',
  paidAt: '2026-11-30T10:01:00',
  currency: 'INR',
  subtotal: '2499.00',
  shippingAmount: '0.00',
  platformFee: '5.00',
  gstAmount: '19.99',
  totalAmount: '2523.99',
  itemCount: 1,
  items: [historicalItem],
}

describe('Customer order pages', () => {
  afterEach(cleanup)

  beforeEach(() => {
    ordersApiMock.list.mockReset()
    ordersApiMock.get.mockReset()
  })

  it('shows completed purchases and links each purchase to its order detail', async () => {
    ordersApiMock.list.mockResolvedValue({ orders: [historicalOrder], page: 0, size: 10, totalItems: 1, totalPages: 1, hasNext: false })
    render(<MemoryRouter><OrdersPage /></MemoryRouter>)

    expect(await screen.findByRole('heading', { name: 'Order #7' })).toBeInTheDocument()
    expect(screen.getByText('Original trail boot')).toBeInTheDocument()
    expect(screen.getByText('₹2,523.99')).toBeInTheDocument()
    expect(screen.getByRole('link', { name: 'View order details' })).toHaveAttribute('href', storePaths.order(7))
    expect(ordersApiMock.list).toHaveBeenCalledWith({ page: 0, size: 10 })
  })

  it('shows an empty-history state when the customer has no completed purchases', async () => {
    ordersApiMock.list.mockResolvedValue({ orders: [], page: 0, size: 10, totalItems: 0, totalPages: 0, hasNext: false })
    render(<MemoryRouter><OrdersPage /></MemoryRouter>)

    expect(await screen.findByRole('heading', { name: 'No completed orders yet' })).toBeInTheDocument()
    expect(screen.getByRole('link', { name: 'Explore the store' })).toHaveAttribute('href', storePaths.home)
  })

  it('shows immutable item details and the saved bill for a purchase', async () => {
    ordersApiMock.get.mockResolvedValue(historicalOrder)
    render(<MemoryRouter initialEntries={['/orders/7']}><Routes><Route path="/orders/:orderId" element={<OrderDetailsPage />} /></Routes></MemoryRouter>)

    await waitFor(() => expect(ordersApiMock.get).toHaveBeenCalledWith('7'))
    expect(await screen.findByRole('heading', { name: 'Payment confirmed' })).toBeInTheDocument()
    expect(screen.getByText('Saved purchase description')).toBeInTheDocument()
    expect(screen.getByText('₹19.99')).toBeInTheDocument()
    expect(screen.getByText('Total paid')).toBeInTheDocument()
    expect(screen.getByRole('link', { name: 'Back to orders' })).toHaveAttribute('href', storePaths.orders)
  })
})

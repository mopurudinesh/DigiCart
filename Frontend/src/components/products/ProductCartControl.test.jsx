import { cleanup, fireEvent, render, screen, waitFor } from '@testing-library/react'
import { MemoryRouter, useLocation } from 'react-router-dom'
import { afterEach, beforeEach, describe, expect, it, vi } from 'vitest'
import { AuthContext } from '../../auth/context.js'
import { CartProvider } from '../../cart/CartProvider.jsx'
import ProductCartControl from './ProductCartControl.jsx'

const cartApiMock = vi.hoisted(() => ({ getCart: vi.fn(), add: vi.fn(), update: vi.fn(), remove: vi.fn() }))
vi.mock('../../api/cartApi.js', () => ({ cartApi: cartApiMock }))

const product = { id: 55, name: 'Everyday sneaker', stockAvailable: true }
const emptyCart = { items: [], itemCount: 0, subtotal: '0.00' }
const cartWithQuantity = (quantity) => ({ items: quantity ? [{ productId: 55, quantity, availableStock: 4 }] : [], itemCount: quantity, subtotal: '100.00' })
function LocationProbe() { const location = useLocation(); return <output aria-label="Current route">{location.pathname}</output> }

function renderControl(user) {
  return render(<MemoryRouter initialEntries={['/shop/Sneakers']}><AuthContext.Provider value={{ user, loading: false, refresh: vi.fn() }}>
    <CartProvider><ProductCartControl product={product} /><LocationProbe /></CartProvider>
  </AuthContext.Provider></MemoryRouter>)
}

describe('ProductCartControl', () => {
  afterEach(cleanup)

  beforeEach(() => {
    cartApiMock.getCart.mockResolvedValue(emptyCart)
    cartApiMock.add.mockResolvedValue(cartWithQuantity(1))
    cartApiMock.update.mockImplementation(async (_, quantity) => cartWithQuantity(quantity))
  })

  it('sends guests to sign-in and does not display the backend authentication error', async () => {
    renderControl(null)
    fireEvent.click(screen.getByRole('button', { name: 'Sign in to add Everyday sneaker to cart' }))
    expect(screen.getByLabelText('Current route')).toHaveTextContent('/login')
    expect(cartApiMock.add).not.toHaveBeenCalled()
  })

  it('adds an item and provides stock-limited plus and minus quantity controls', async () => {
    renderControl({ id: 4, firstName: 'Test' })
    await waitFor(() => expect(screen.getByRole('button', { name: 'Add Everyday sneaker to cart' })).toBeEnabled())
    fireEvent.click(screen.getByRole('button', { name: 'Add Everyday sneaker to cart' }))
    await waitFor(() => expect(screen.getByText('1')).toBeInTheDocument())
    fireEvent.click(screen.getByRole('button', { name: 'Increase Everyday sneaker quantity' }))
    await waitFor(() => expect(screen.getByText('2')).toBeInTheDocument())
    fireEvent.click(screen.getByRole('button', { name: 'Decrease Everyday sneaker quantity' }))
    await waitFor(() => expect(screen.getByText('1')).toBeInTheDocument())
    fireEvent.click(screen.getByRole('button', { name: 'Decrease Everyday sneaker quantity' }))
    await waitFor(() => expect(screen.getByRole('button', { name: 'Add Everyday sneaker to cart' })).toBeInTheDocument())
    expect(cartApiMock.update).toHaveBeenLastCalledWith(55, 0)
  })
})

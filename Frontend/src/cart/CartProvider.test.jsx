import { fireEvent, render, screen, waitFor } from '@testing-library/react'
import { beforeEach, describe, expect, it, vi } from 'vitest'
import { AuthContext } from '../auth/context.js'
import { CartProvider } from './CartProvider.jsx'
import { useCart } from './useCart.js'

const cartApiMock = vi.hoisted(() => ({ getCart: vi.fn(), add: vi.fn(), update: vi.fn(), remove: vi.fn() }))
vi.mock('../api/cartApi.js', () => ({ cartApi: cartApiMock }))

function CartProbe() {
  const { count, addItem } = useCart()
  return <><output aria-label="Cart count">{count}</output><button type="button" onClick={() => addItem(25)}>Add product</button></>
}

describe('CartProvider', () => {
  beforeEach(() => {
    cartApiMock.getCart.mockResolvedValue({ items: [], itemCount: 0, subtotal: '0.00' })
    cartApiMock.add.mockResolvedValue({ items: [{ productId: 25, quantity: 1 }], itemCount: 1, subtotal: '1299.00' })
  })

  it('loads the customer badge count and refreshes it after adding an item', async () => {
    const customer = { id: 42, firstName: 'Test' }
    render(<AuthContext.Provider value={{ user: customer, loading: false }}><CartProvider><CartProbe /></CartProvider></AuthContext.Provider>)

    await waitFor(() => expect(cartApiMock.getCart).toHaveBeenCalledOnce())
    fireEvent.click(screen.getByRole('button', { name: 'Add product' }))
    await waitFor(() => expect(screen.getByLabelText('Cart count')).toHaveTextContent('1'))
    expect(cartApiMock.add).toHaveBeenCalledWith(25, null, 1)
  })
})

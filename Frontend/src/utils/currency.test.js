import { describe, expect, it } from 'vitest'
import { formatCurrency } from './currency.js'

describe('formatCurrency', () => {
  it('formats amounts as INR with two decimal places', () => {
    expect(formatCurrency(1299)).toBe('₹1,299.00')
  })

  it('rejects non-finite values', () => {
    expect(() => formatCurrency(Number.NaN)).toThrow(TypeError)
  })
})

import { useContext } from 'react'
import { CartContext } from './context.js'

export function useCart() { return useContext(CartContext) }

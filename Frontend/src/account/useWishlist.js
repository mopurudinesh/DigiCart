import { useContext } from 'react'
import { WishlistContext } from './wishlistContext.js'

export function useWishlist() { return useContext(WishlistContext) }

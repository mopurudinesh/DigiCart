import { Box, Button, Container, Link, Stack, Typography } from '@mui/material'
import { Link as RouterLink } from 'react-router-dom'
import { storePaths } from '../../app/storePaths.js'
import BrandLogo from '../brand/BrandLogo.jsx'

const groups = [
  { title: 'SHOP', links: [{ label: 'Footwear', to: storePaths.shop('Footwear') }, { label: 'Watches', to: storePaths.shop('Watches') }, { label: 'New arrivals', to: storePaths.newArrivals }, { label: 'Best sellers', to: storePaths.bestSellers }, { label: 'Offers', to: storePaths.offers }] },
  { title: 'YOUR DIGICART', links: [{ label: 'Sign in', to: storePaths.login }, { label: 'Create account', to: storePaths.register }, { label: 'My orders', to: storePaths.orders }, { label: 'Wishlist', to: storePaths.wishlist }, { label: 'Saved addresses', to: storePaths.addresses }] },
  { title: 'CUSTOMER CARE', links: [{ label: 'Shopping cart', to: storePaths.cart }, { label: 'Contact support', href: 'mailto:digicart.helpdesk@gmail.com' }] },
]
const currentYear = new Date().getFullYear()

export default function StoreFooter() {
  return (
    <Box component="footer" className="store-footer">
      <Container maxWidth="lg">
        <Box className="store-footer-main">
          <Box className="store-footer-about">
            <Link component={RouterLink} to={storePaths.home} underline="none" className="store-footer-brand" aria-label="DigiCart home"><BrandLogo className="store-footer-brand-image" /></Link>
            <Typography variant="body2">A considered collection of footwear and watches for everyday style.</Typography>
          </Box>
          {groups.map((group) => (
            <Box component="nav" aria-label={group.title} key={group.title} className="store-footer-group">
              <Typography className="store-footer-heading">{group.title}</Typography>
              <Stack spacing={1}>
                {group.links.map((item) => <Link key={item.label} component={item.to ? RouterLink : 'a'} to={item.to} href={item.href} underline="none" className="store-footer-link">{item.label}</Link>)}
              </Stack>
            </Box>
          ))}
        </Box>
        <Box className="store-footer-bottom">
          <Stack direction="row" spacing={1} flexWrap="wrap" className="store-footer-nav" aria-label="Quick navigation">
            <Button component={RouterLink} to={storePaths.home}>Home</Button>
            <Button component={RouterLink} to={storePaths.shop('Footwear')}>Footwear</Button>
            <Button component={RouterLink} to={storePaths.shop('Watches')}>Watches</Button>
            <Button component={RouterLink} to={storePaths.cart}>Cart</Button>
            <Button component={RouterLink} to={storePaths.orders}>Orders</Button>
          </Stack>
          <Typography variant="caption">© {currentYear} DigiCart. All rights reserved.</Typography>
        </Box>
      </Container>
    </Box>
  )
}

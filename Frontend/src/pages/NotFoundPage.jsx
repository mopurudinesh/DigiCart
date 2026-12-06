import { Button, Container, Stack, Typography } from '@mui/material'
import { Link as RouterLink } from 'react-router-dom'
import { storePaths } from '../app/storePaths.js'

export default function NotFoundPage() {
  return (
    <Container component="main" maxWidth="sm" className="not-found">
      <Stack spacing={2} alignItems="flex-start">
        <Typography variant="overline" color="primary">DigiCart</Typography>
        <Typography component="h1" variant="h3">Page not found</Typography>
        <Typography color="text.secondary">That address does not point to a page in this store.</Typography>
        <Button component={RouterLink} to={storePaths.home} variant="contained">Back to home</Button>
      </Stack>
    </Container>
  )
}

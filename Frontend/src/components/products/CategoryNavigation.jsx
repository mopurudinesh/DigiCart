import { Button, Stack } from '@mui/material'

export default function CategoryNavigation({ categories, selectedCategory, onSelect }) {
  const selectedParent = categories.find((category) => category.name === selectedCategory)
    ?? categories.find((category) => category.children?.some((child) => child.name === selectedCategory))
  return (
    <Stack component="nav" aria-label="Product categories" spacing={1.25} className="category-navigation">
      {selectedParent?.children?.length ? <Stack direction="row" spacing={1} className="category-chip-list subcategory-chip-list" role="group" aria-label={`${selectedParent.name} subcategories`}>
        <Button type="button" size="small" variant={selectedCategory === selectedParent.name ? 'contained' : 'outlined'} aria-pressed={selectedCategory === selectedParent.name} onClick={() => onSelect(selectedParent.name)}>All {selectedParent.name}</Button>
        {selectedParent.children.map((category) => <Button key={category.id} type="button" size="small" variant={selectedCategory === category.name ? 'contained' : 'outlined'} aria-pressed={selectedCategory === category.name} onClick={() => onSelect(category.name)}>{category.name}</Button>)}
      </Stack> : null}
    </Stack>
  )
}

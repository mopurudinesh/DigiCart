import { Accordion, AccordionDetails, AccordionSummary, Box, Button, Checkbox, FormControlLabel, FormGroup, InputAdornment, Stack, TextField, Typography } from '@mui/material'
import ExpandMoreRounded from '@mui/icons-material/ExpandMoreRounded'
import SearchRounded from '@mui/icons-material/SearchRounded'

const discounts = [{ label: '10% or more', value: '10' }, { label: '20% or more', value: '20' }, { label: '30% or more', value: '30' }]

function Facet({ title, children, expanded = false }) {
  return <Accordion className="catalog-facet" defaultExpanded={expanded} disableGutters elevation={0}>
    <AccordionSummary expandIcon={<ExpandMoreRounded />} aria-label={`${title} filters`}><Typography className="catalog-facet-title">{title}</Typography></AccordionSummary>
    <AccordionDetails>{children}</AccordionDetails>
  </Accordion>
}

function CategoryLinks({ categories, selectedCategory, onSelect }) {
  const roots = categories.filter(category => category.name === 'Footwear' || category.name === 'Watches')
  return <Stack className="catalog-category-links" spacing={0.25}>
    <Button className={`catalog-category-link ${selectedCategory ? '' : 'selected'}`} onClick={() => onSelect('')}>All products</Button>
    {roots.map(root => <Box key={root.id}>
      <Button className={`catalog-category-link ${selectedCategory === root.name ? 'selected' : ''}`} onClick={() => onSelect(root.name)}>{root.name}</Button>
      {root.children?.map(child => <Button key={child.id} className={`catalog-category-link catalog-category-child ${selectedCategory === child.name ? 'selected' : ''}`} onClick={() => onSelect(child.name)}>{child.name}</Button>)}
    </Box>)}
  </Stack>
}

export default function CatalogFilterContents({ categories = [], selectedCategory = '', onCategory = () => {}, brand = '', onBrand = () => {}, minPrice = '', onMinPrice = () => {}, maxPrice = '', onMaxPrice = () => {}, minRating = '', onRating = () => {}, minDiscount = '', onDiscount = () => {}, offers = false, onOffers = () => {}, inStock = false, onInStock = () => {}, productOptions = [], optionName = '', optionValue = '', onOption = () => {}, attributeFacets = [], attributeKey = '', attributeValue = '', onAttribute = () => {} }) {
  return <Box className="catalog-filter-content">
    <Facet title="Categories" expanded><CategoryLinks categories={categories} selectedCategory={selectedCategory} onSelect={onCategory} /></Facet>
    <Facet title="Brand" expanded>
      <TextField fullWidth size="small" placeholder="Search brands" value={brand} onChange={event => onBrand(event.target.value)} inputProps={{ maxLength: 100, 'aria-label': 'Search brands' }} InputProps={{ startAdornment: <InputAdornment position="start"><SearchRounded fontSize="small" /></InputAdornment> }} />
    </Facet>
    {productOptions.map(([name, values]) => <Facet key={`option-${name}`} title={name}>
      <FormGroup className="catalog-facet-options">{values.slice(0, 12).map(value => <FormControlLabel key={value} control={<Checkbox size="small" checked={optionName === name && optionValue === value} onChange={() => onOption(name, optionName === name && optionValue === value ? '' : value)} />} label={value} />)}</FormGroup>
      {values.length > 12 && <Typography className="catalog-facet-more">+{values.length - 12} more values</Typography>}
    </Facet>)}
    {attributeFacets.map(facet => <Facet key={`attribute-${facet.key}`} title={facet.unit ? `${facet.label} (${facet.unit})` : facet.label}>
      <FormGroup className="catalog-facet-options">{facet.values.slice(0, 16).map(value => <FormControlLabel key={value} control={<Checkbox size="small" checked={attributeKey === facet.key && attributeValue === value} onChange={() => onAttribute(facet.key, attributeKey === facet.key && attributeValue === value ? '' : value)} />} label={value} />)}</FormGroup>
      {facet.values.length > 16 && <Typography className="catalog-facet-more">Showing 16 of {facet.values.length} values</Typography>}
    </Facet>)}
    <Facet title="Price" expanded><Stack direction="row" alignItems="center" spacing={1}>
      <TextField fullWidth size="small" type="number" label="Min ₹" value={minPrice} onChange={event => onMinPrice(event.target.value)} inputProps={{ min: 0, step: 1, 'aria-label': 'Minimum price in rupees' }} />
      <Typography color="text.secondary">to</Typography>
      <TextField fullWidth size="small" type="number" label="Max ₹" value={maxPrice} onChange={event => onMaxPrice(event.target.value)} inputProps={{ min: 0, step: 1, 'aria-label': 'Maximum price in rupees' }} />
    </Stack></Facet>
    <Facet title="Discount" expanded><FormGroup className="catalog-facet-options">{discounts.map(item => <FormControlLabel key={item.value} control={<Checkbox size="small" checked={minDiscount === item.value} onChange={() => onDiscount(minDiscount === item.value ? '' : item.value)} />} label={item.label} />)}</FormGroup></Facet>
    <Facet title="Customer ratings" expanded><FormGroup className="catalog-facet-options">{[['4', '4★ & above'], ['3', '3★ & above']].map(([value, label]) => <FormControlLabel key={value} control={<Checkbox size="small" checked={minRating === value} onChange={() => onRating(minRating === value ? '' : value)} />} label={label} />)}</FormGroup></Facet>
    <Facet title="Offers & availability" expanded><FormGroup className="catalog-facet-options">
      <FormControlLabel control={<Checkbox size="small" checked={offers} onChange={event => onOffers(event.target.checked)} />} label="Special price" />
      <FormControlLabel control={<Checkbox size="small" checked={inStock} onChange={event => onInStock(event.target.checked)} />} label="In stock" />
    </FormGroup></Facet>
  </Box>
}

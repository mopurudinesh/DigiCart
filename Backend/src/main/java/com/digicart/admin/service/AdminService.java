package com.digicart.admin.service;

import java.math.BigDecimal;
import java.net.URI;
import java.time.*;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.security.MessageDigest;
import java.nio.charset.StandardCharsets;
import org.json.JSONArray;
import org.json.JSONObject;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.digicart.admin.dto.AdminDtos.*;
import com.digicart.admin.model.AdminAuditEvent;
import com.digicart.admin.repository.AdminAuditEventRepository;
import com.digicart.admin.repository.AdminReportRepository;
import com.digicart.admin.repository.InventoryAdjustmentRepository;
import com.digicart.admin.repository.StoreSettingsRepository;
import com.digicart.admin.model.InventoryAdjustment;
import com.digicart.auth.model.UserAccount;
import com.digicart.auth.model.UserRole;
import com.digicart.auth.repository.UserAccountRepository;
import com.digicart.auth.security.AuthenticatedUser;
import com.digicart.cart.repository.CartItemRepository;
import com.digicart.catalog.category.repository.CategoryRepository;
import com.digicart.catalog.product.entity.Product;
import com.digicart.catalog.product.entity.Brand;
import com.digicart.catalog.product.entity.ProductImage;
import com.digicart.catalog.product.entity.ProductVariant;
import com.digicart.catalog.product.repository.ProductImageRepository;
import com.digicart.catalog.product.repository.BrandRepository;
import com.digicart.catalog.product.repository.ProductRepository;
import com.digicart.catalog.product.repository.ProductVariantRepository;
import com.digicart.catalog.product.util.ProductOptionsJson;

@Service
public class AdminService {
    private static final ZoneId BUSINESS_ZONE = ZoneId.of("Asia/Kolkata");
    private static final LocalDate MIN_REPORT_DATE = LocalDate.of(1970, 1, 1);
    private final ProductRepository products;
    private final ProductImageRepository images;
    private final CategoryRepository categories;
    private final CartItemRepository carts;
    private final UserAccountRepository users;
    private final AdminAuditEventRepository audit;
    private final AdminReportRepository reports;
    private final ProductVariantRepository variants;
    private final BrandRepository brands;
    private final InventoryAdjustmentRepository inventoryAdjustments;
    private final StoreSettingsRepository storeSettings;

    public AdminService(ProductRepository products, ProductImageRepository images, CategoryRepository categories,
            CartItemRepository carts, UserAccountRepository users, AdminAuditEventRepository audit,
            AdminReportRepository reports,ProductVariantRepository variants,BrandRepository brands,InventoryAdjustmentRepository inventoryAdjustments,
            StoreSettingsRepository storeSettings) {
        this.products=products; this.images=images; this.categories=categories; this.carts=carts;
        this.users=users; this.audit=audit; this.reports=reports; this.variants=variants; this.brands=brands; this.inventoryAdjustments=inventoryAdjustments;this.storeSettings=storeSettings;
    }

    @Transactional(readOnly=true)
    public PageResult<ProductAdminView> products(int page, int size) {
        return products(page,size,"",null,"",null);
    }

    @Transactional(readOnly=true)
    public PageResult<ProductAdminView> products(int page,int size,String search,Long categoryId,String brand,Boolean active) {
        String query=search==null?"":search.trim().substring(0,Math.min(100,search.trim().length()));
        String brandName=brand==null?"":brand.trim().substring(0,Math.min(100,brand.trim().length()));
        Page<Product> result=products.searchAdminCatalog(query,categoryId,brandName,active,page(page,Math.min(100,size)));
        List<Long> ids=result.getContent().stream().map(Product::getId).toList();
        Map<Long,List<String>> imageUrls=new HashMap<>();
        if (!ids.isEmpty()) for (var image:images.findCatalogImageUrls(ids))
            imageUrls.computeIfAbsent(image.getProductId(), ignored -> new ArrayList<>()).add(image.getImageUrl());
        Map<Long,List<VariantAdminView>> variantViews=new HashMap<>();
        if(!ids.isEmpty()) for(ProductVariant variant:variants.findAllForProducts(ids))
            variantViews.computeIfAbsent(variant.getProduct().getId(),ignored->new ArrayList<>()).add(toVariant(variant));
        return mapPage(result, p -> new ProductAdminView(p.getId(),p.getName(),p.getSku(),p.getBrand(),p.getDescription(),p.getPrice(),p.getOriginalPrice(),p.getStock(),
                p.getCategory().getId(),p.getCategory().getName(),p.isActive(),List.copyOf(imageUrls.getOrDefault(p.getId(),List.of())),
                List.copyOf(variantViews.getOrDefault(p.getId(),List.of())),readAttributeValues(p),p.getVideoUrl()));
    }

    @Transactional(readOnly=true)
    public List<CategoryAdminView> categories() {
        return categories.findAllByOrderByDisplayOrderAscNameAscIdAsc().stream()
                .map(category -> new CategoryAdminView(category.getId(),category.getName(),category.getDescription(),
                        category.getImageUrl(),category.getParent()==null?null:category.getParent().getId(),
                        category.getParent()==null?null:category.getParent().getName(),category.getDisplayOrder(),
                        category.isActive(),products.countByCategory_Id(category.getId()),readAttributeSchema(category)))
                .toList();
    }

    @Transactional
    public CategoryAdminView createCategory(CategoryRequest request,AuthenticatedUser principal) {
        String name=request.name().trim();
        if(categories.existsByNameIgnoreCase(name))
            throw new AdminProblem(HttpStatus.CONFLICT,"CATEGORY_EXISTS","A category with this name already exists.");
        var parent=categoryParent(request.parentId(),null);
        var category=categories.saveAndFlush(new com.digicart.catalog.category.entity.Category(name,
                trimOrNull(request.description()),normalizeImageUrl(request.imageUrl()),request.active(),parent,request.displayOrder()));
        category.setAttributeSchema(writeAttributeSchema(request.attributes()));
        audit(principal,"CATEGORY",category.getId(),"CREATE","{}");
        return toCategoryView(category);
    }

    @Transactional
    public CategoryAdminView updateCategory(long id,CategoryRequest request,AuthenticatedUser principal) {
        var category=categories.findById(id).orElseThrow(()->new AdminProblem(HttpStatus.NOT_FOUND,"CATEGORY_NOT_FOUND","Category not found."));
        String name=request.name().trim();
        if(categories.existsByNameIgnoreCaseAndIdNot(name,id))
            throw new AdminProblem(HttpStatus.CONFLICT,"CATEGORY_EXISTS","A category with this name already exists.");
        var parent=categoryParent(request.parentId(),id);
        if(category.getParent()==null && parent!=null && categories.countByParent_IdAndActiveTrue(id)>0)
            throw new AdminProblem(HttpStatus.CONFLICT,"CATEGORY_HAS_CHILDREN","Move or disable this category's subcategories before changing its level.");
        if(category.getParent()==null && !request.active() && categories.countByParent_IdAndActiveTrue(id)>0)
            throw new AdminProblem(HttpStatus.CONFLICT,"CATEGORY_HAS_CHILDREN","Disable its subcategories first so the storefront stays navigable.");
        category.update(name,trimOrNull(request.description()),normalizeImageUrl(request.imageUrl()),parent,request.displayOrder());
        category.setActive(request.active());
        category.setAttributeSchema(writeAttributeSchema(request.attributes()));
        audit(principal,"CATEGORY",id,"UPDATE","{}");
        return toCategoryView(category);
    }

    @Transactional
    public void deactivateCategory(long id,AuthenticatedUser principal) {
        var category=categories.findById(id).orElseThrow(()->new AdminProblem(HttpStatus.NOT_FOUND,"CATEGORY_NOT_FOUND","Category not found."));
        if(!category.isActive()) return;
        if(category.getParent()==null&&categories.countByParent_IdAndActiveTrue(id)>0)
            throw new AdminProblem(HttpStatus.CONFLICT,"CATEGORY_HAS_CHILDREN","Disable its subcategories first so the storefront stays navigable.");
        category.setActive(false);
        audit(principal,"CATEGORY",id,"DEACTIVATE","{}");
    }

    @Transactional
    public void deleteCategory(long id,AuthenticatedUser principal) {
        var category=categories.findById(id).orElseThrow(()->new AdminProblem(HttpStatus.NOT_FOUND,"CATEGORY_NOT_FOUND","Category not found."));
        if(products.countByCategory_Id(id)>0)
            throw new AdminProblem(HttpStatus.CONFLICT,"CATEGORY_HAS_PRODUCTS","Move or remove this category's products before deleting it.");
        if(categories.countByParent_Id(id)>0)
            throw new AdminProblem(HttpStatus.CONFLICT,"CATEGORY_HAS_CHILDREN","Delete or move this category's subcategories before deleting it.");
        audit(principal,"CATEGORY",id,"DELETE","{}");
        categories.delete(category);
        categories.flush();
    }

    @Transactional(readOnly=true)
    public List<BrandAdminView> brands() {
        return brands.findAllByOrderByNameAscIdAsc().stream()
                .map(brand -> new BrandAdminView(brand.getId(),brand.getName(),brand.getDescription(),brand.getLogoUrl(),
                        brand.isActive(),products.countByBrandIgnoreCaseAndActiveTrue(brand.getName())))
                .toList();
    }

    @Transactional
    public BrandAdminView createBrand(BrandRequest request,AuthenticatedUser principal) {
        String name=request.name().trim();
        if(brands.existsByNameIgnoreCase(name))
            throw new AdminProblem(HttpStatus.CONFLICT,"BRAND_EXISTS","A brand with this name already exists.");
        Brand brand=brands.saveAndFlush(new Brand(name,trimOrNull(request.description()),normalizeImageUrl(request.logoUrl()),request.active()));
        audit(principal,"BRAND",brand.getId(),"CREATE","{}");
        return toBrandView(brand);
    }

    @Transactional
    public BrandAdminView updateBrand(long id,BrandRequest request,AuthenticatedUser principal) {
        Brand brand=brands.findById(id).orElseThrow(()->new AdminProblem(HttpStatus.NOT_FOUND,"BRAND_NOT_FOUND","Brand not found."));
        String name=request.name().trim();
        if(brands.existsByNameIgnoreCaseAndIdNot(name,id))
            throw new AdminProblem(HttpStatus.CONFLICT,"BRAND_EXISTS","A brand with this name already exists.");
        String oldName=brand.getName();
        brand.update(name,trimOrNull(request.description()),normalizeImageUrl(request.logoUrl()));
        brand.setActive(request.active());
        if(!oldName.equals(name)) products.renameBrand(oldName,name);
        audit(principal,"BRAND",id,"UPDATE","{}");
        return toBrandView(brand);
    }

    @Transactional
    public BrandAdminView setBrandActive(long id,boolean active,AuthenticatedUser principal) {
        Brand brand=brands.findById(id).orElseThrow(()->new AdminProblem(HttpStatus.NOT_FOUND,"BRAND_NOT_FOUND","Brand not found."));
        brand.setActive(active);
        audit(principal,"BRAND",id,active?"ENABLE":"DISABLE","{}");
        return toBrandView(brand);
    }

    @Transactional
    public void deleteBrand(long id,AuthenticatedUser principal) {
        Brand brand=brands.findById(id).orElseThrow(()->new AdminProblem(HttpStatus.NOT_FOUND,"BRAND_NOT_FOUND","Brand not found."));
        if(products.countByBrandIgnoreCase(brand.getName())>0)
            throw new AdminProblem(HttpStatus.CONFLICT,"BRAND_HAS_PRODUCTS","Reassign or remove this brand's products before deleting it.");
        audit(principal,"BRAND",id,"DELETE","{}");
        brands.delete(brand);
        brands.flush();
    }

    private com.digicart.catalog.category.entity.Category categoryParent(Long parentId,Long editedId) {
        if(parentId==null) return null;
        if(editedId!=null&&parentId.equals(editedId))
            throw new AdminProblem(HttpStatus.BAD_REQUEST,"CATEGORY_CYCLE","A category cannot be its own parent.");
        return categories.findByIdAndActiveTrueAndParentIsNull(parentId)
                .orElseThrow(()->new AdminProblem(HttpStatus.BAD_REQUEST,"INVALID_PARENT","Choose an active top-level category as the parent."));
    }

    private CategoryAdminView toCategoryView(com.digicart.catalog.category.entity.Category category) {
        return new CategoryAdminView(category.getId(),category.getName(),category.getDescription(),category.getImageUrl(),
                category.getParent()==null?null:category.getParent().getId(),category.getParent()==null?null:category.getParent().getName(),
                category.getDisplayOrder(),category.isActive(),products.countByCategory_Id(category.getId()),readAttributeSchema(category));
    }

    private List<CategoryAttributeDefinition> readAttributeSchema(com.digicart.catalog.category.entity.Category category) {
        if (category.getAttributeSchema() == null || category.getAttributeSchema().isBlank()) return List.of();
        try {
            JSONArray array=new JSONArray(category.getAttributeSchema()); List<CategoryAttributeDefinition> result=new ArrayList<>();
            for(int i=0;i<array.length();i++) {
                JSONObject field=array.getJSONObject(i); List<String> options=new ArrayList<>(); JSONArray values=field.optJSONArray("options");
                if(values!=null) for(int j=0;j<values.length();j++) options.add(values.getString(j));
                result.add(new CategoryAttributeDefinition(field.getString("key"),field.getString("label"),field.getString("type"),field.optBoolean("required"),field.optBoolean("filterable"),field.optString("unit",null),options,field.optBoolean("variantDimension"),field.optInt("displayOrder")));
            }
            return List.copyOf(result);
        }
        catch (Exception ignored) { return List.of(); }
    }

    private String writeAttributeSchema(List<CategoryAttributeDefinition> requested) {
        List<CategoryAttributeDefinition> schema=requested==null?List.of():requested.stream()
                .sorted(Comparator.comparingInt(CategoryAttributeDefinition::displayOrder)).toList();
        Set<String> keys=new HashSet<>(); Set<String> labels=new HashSet<>();
        for(CategoryAttributeDefinition field:schema) {
            if(!keys.add(field.key())) throw new AdminProblem(HttpStatus.BAD_REQUEST,"DUPLICATE_ATTRIBUTE_KEY","Each product field needs a unique key.");
            if(!labels.add(field.label().trim().toLowerCase(Locale.ROOT))) throw new AdminProblem(HttpStatus.BAD_REQUEST,"DUPLICATE_ATTRIBUTE_LABEL","Each product field needs a distinct label.");
            List<String> options=field.options()==null?List.of():field.options().stream().map(String::trim).filter(value->!value.isEmpty()).distinct().toList();
            if((field.type().equals("SELECT")||field.type().equals("MULTI_SELECT"))&&options.isEmpty())
                throw new AdminProblem(HttpStatus.BAD_REQUEST,"ATTRIBUTE_OPTIONS_REQUIRED","Choice fields need at least one option.");
            if(!field.type().equals("SELECT")&&!field.type().equals("MULTI_SELECT")&&!options.isEmpty())
                throw new AdminProblem(HttpStatus.BAD_REQUEST,"ATTRIBUTE_OPTIONS_NOT_ALLOWED","Options can only be used with choice fields.");
            if(field.variantDimension()&&!field.type().equals("SELECT"))
                throw new AdminProblem(HttpStatus.BAD_REQUEST,"INVALID_VARIANT_ATTRIBUTE","Variant fields must use single-choice options.");
        }
        try {
            if(schema.isEmpty()) return null;
            JSONArray array=new JSONArray();
            for(CategoryAttributeDefinition field:schema) array.put(new JSONObject().put("key",field.key()).put("label",field.label()).put("type",field.type())
                    .put("required",field.required()).put("filterable",field.filterable()).put("unit",field.unit()==null?JSONObject.NULL:field.unit())
                    .put("options",new JSONArray(field.options()==null?List.of():field.options())).put("variantDimension",field.variantDimension()).put("displayOrder",field.displayOrder()));
            return array.toString();
        }
        catch(Exception ex) { throw new AdminProblem(HttpStatus.BAD_REQUEST,"INVALID_ATTRIBUTE_SCHEMA","Could not save these product fields."); }
    }

    private Map<String,String> validateAttributeValues(com.digicart.catalog.category.entity.Category category,Map<String,String> requested) {
        List<CategoryAttributeDefinition> schema=readAttributeSchema(category);
        Map<String,String> supplied=requested==null?Map.of():requested;
        Map<String,CategoryAttributeDefinition> definitions=new HashMap<>();
        for(CategoryAttributeDefinition field:schema) definitions.put(field.key(),field);
        Map<String,String> clean=new LinkedHashMap<>();
        for(CategoryAttributeDefinition field:schema) {
            String value=supplied.get(field.key());
            value=value==null?null:value.trim();
            if(value==null||value.isEmpty()) {
                if(field.required()) throw new AdminProblem(HttpStatus.BAD_REQUEST,"PRODUCT_ATTRIBUTE_REQUIRED",field.label()+" is required.");
                continue;
            }
            try {
                if(field.type().equals("NUMBER")) new BigDecimal(value);
                if(field.type().equals("BOOLEAN")&&!Set.of("true","false").contains(value.toLowerCase(Locale.ROOT))) throw new IllegalArgumentException();
                List<String> options=field.options()==null?List.of():field.options();
                if(field.type().equals("SELECT")&&!options.contains(value)) throw new IllegalArgumentException();
                if(field.type().equals("MULTI_SELECT")&&Arrays.stream(value.split(",")).map(String::trim).anyMatch(choice->!options.contains(choice))) throw new IllegalArgumentException();
            } catch(Exception ex) { throw new AdminProblem(HttpStatus.BAD_REQUEST,"INVALID_PRODUCT_ATTRIBUTE","Enter a valid value for "+field.label()+"."); }
            clean.put(field.key(),value);
        }
        for(Map.Entry<String,String> entry:supplied.entrySet()) {
            String key=entry.getKey()==null?"":entry.getKey().trim();
            if(definitions.containsKey(key)) continue;
            String value=entry.getValue()==null?"":entry.getValue().trim();
            if(key.isEmpty()||!key.matches("[a-z][a-z0-9_]{0,59}"))
                throw new AdminProblem(HttpStatus.BAD_REQUEST,"INVALID_PRODUCT_ATTRIBUTE","Custom specification names must contain letters, numbers, and spaces only.");
            if(value.length()>500)
                throw new AdminProblem(HttpStatus.BAD_REQUEST,"INVALID_PRODUCT_ATTRIBUTE","Product specification values must be 500 characters or fewer.");
            if(!value.isEmpty()) clean.put(key,value);
        }
        return Map.copyOf(clean);
    }

    private String serializeAttributeValues(Map<String,String> values) {
        try { return values.isEmpty()?null:ProductOptionsJson.write(values); }
        catch(Exception ex) { throw new AdminProblem(HttpStatus.BAD_REQUEST,"INVALID_PRODUCT_ATTRIBUTES","Could not save product specifications."); }
    }

    private Map<String,String> readAttributeValues(Product product) {
        if(product.getAttributeValues()==null||product.getAttributeValues().isBlank()) return Map.of();
        try { return ProductOptionsJson.read(product.getAttributeValues()); }
        catch(Exception ignored) { return Map.of(); }
    }

    private BrandAdminView toBrandView(Brand brand) {
        return new BrandAdminView(brand.getId(),brand.getName(),brand.getDescription(),brand.getLogoUrl(),brand.isActive(),
                products.countByBrandIgnoreCaseAndActiveTrue(brand.getName()));
    }

    private String activeBrandName(String value,String existingValue) {
        String name=trimOrNull(value);
        if(name==null) return null;
        return brands.findByNameIgnoreCase(name).filter(brand->brand.isActive()||brand.getName().equalsIgnoreCase(existingValue==null?"":existingValue)).map(Brand::getName)
                .orElseThrow(()->new AdminProblem(HttpStatus.BAD_REQUEST,"INVALID_BRAND","Choose an enabled brand from the list."));
    }

    private String normalizeSku(String value,Long currentId) {
        String sku=trimOrNull(value);
        if(sku==null) return null;
        boolean duplicate=currentId==null?products.existsBySkuIgnoreCase(sku):products.existsBySkuIgnoreCaseAndIdNot(sku,currentId);
        if(duplicate) throw new AdminProblem(HttpStatus.CONFLICT,"SKU_ALREADY_EXISTS","This SKU is already assigned to another product.");
        return sku;
    }

    private String normalizeVariantSku(String value,Long currentId) {
        String sku=trimOrNull(value); if(sku==null)return null;
        boolean duplicate=currentId==null?variants.existsBySkuIgnoreCase(sku):variants.existsBySkuIgnoreCaseAndIdNot(sku,currentId);
        if(duplicate)throw new AdminProblem(HttpStatus.CONFLICT,"VARIANT_SKU_ALREADY_EXISTS","This option SKU is already assigned to another variant.");
        return sku;
    }

    private List<String> normalizeImageUrls(List<String> requested) {
        List<String> urls=requested==null?List.of():requested.stream().filter(Objects::nonNull).map(String::trim).filter(url->!url.isEmpty()).distinct().toList();
        if(urls.size()>12||urls.stream().anyMatch(url->!validImageUrl(url)))
            throw new AdminProblem(HttpStatus.BAD_REQUEST,"INVALID_IMAGE_URL","Image URLs must be valid HTTP or HTTPS links (up to 12).");
        return urls;
    }

    private static String escapeJson(String value) {
        return value.replace("\\","\\\\").replace("\"","\\\"");
    }

    @Transactional
    public ProductAdminView addProduct(ProductCreateRequest request, AuthenticatedUser principal) {
        var category=categories.findByIdAndActiveTrue(request.categoryId())
                .orElseThrow(() -> new AdminProblem(HttpStatus.BAD_REQUEST,"INVALID_CATEGORY","Choose an active category"));
        List<String> urls=normalizeImageUrls(request.imageUrls());
        List<VariantCreateRequest> requested=request.variants()==null?List.of():request.variants();
        int stock=requested.isEmpty()?request.stock():requested.stream().mapToInt(VariantCreateRequest::stock).sum();
        if(stock>1_000_000) throw new AdminProblem(HttpStatus.BAD_REQUEST,"INVALID_STOCK","Total stock across options must not exceed 1,000,000.");
        if (request.originalPrice() != null && request.originalPrice().compareTo(request.price()) < 0)
            throw new AdminProblem(HttpStatus.BAD_REQUEST,"INVALID_ORIGINAL_PRICE","Original price must be at least the selling price.");
        String brand=activeBrandName(request.brand(),null);
        String sku=normalizeSku(request.sku(),null);
        Map<String,String> attributeValues=validateAttributeValues(category,request.attributes());
        Product product=new Product(category,request.name().trim(),brand,request.description().trim(),request.price(),request.originalPrice(),stock,true);
        String videoUrl=normalizeVideoUrl(request.videoUrl());
        product.updateCatalog(category,request.name().trim(),sku,brand,request.description().trim(),request.price(),request.originalPrice(),videoUrl);
        product.setAttributeValues(serializeAttributeValues(attributeValues));
        product=products.saveAndFlush(product);
        for (int i=0;i<urls.size();i++) images.save(new ProductImage(product,urls.get(i),i,product.getName()));
        Set<String> keys=new HashSet<>();
        for(VariantCreateRequest entry:requested) {
            Map<String,String> options=normalizeOptions(entry.options()); String key=variantKey(options);
            if(!keys.add(key)) throw new AdminProblem(HttpStatus.BAD_REQUEST,"DUPLICATE_VARIANT","Each option combination must be unique.");
            String label=options.entrySet().stream().map(option->option.getKey()+": "+option.getValue()).reduce((a,b)->a+" · "+b).orElse("Option");
            ProductVariant variant=new ProductVariant(product,key,label,writeJson(options),trimOrNull(entry.description()),entry.price(),entry.stock(),normalizeImageUrl(entry.imageUrl()));
            variant.setSku(normalizeVariantSku(entry.sku(),null));
            variants.save(variant);
        }
        audit(principal,"PRODUCT",product.getId(),"CREATE","{\"fields\":[\"name\",\"description\",\"price\",\"stock\",\"categoryId\",\"imageUrls\"]}");
        List<VariantAdminView> created=requested.isEmpty()?List.of():variants.findAllByProduct_IdOrderByIdAsc(product.getId()).stream().map(this::toVariant).toList();
        return new ProductAdminView(product.getId(),product.getName(),product.getSku(),product.getBrand(),product.getDescription(),product.getPrice(),product.getOriginalPrice(),product.getStock(),category.getId(),category.getName(),true,urls,created,attributeValues,product.getVideoUrl());
    }

    @Transactional
    public ProductAdminView updateProduct(long id,ProductUpdateRequest request,AuthenticatedUser principal) {
        Product product=products.findByIdForCheckoutUpdate(id)
                .orElseThrow(()->new AdminProblem(HttpStatus.NOT_FOUND,"PRODUCT_NOT_FOUND","Product not found"));
        var category=categories.findByIdAndActiveTrue(request.categoryId())
                .orElseThrow(()->new AdminProblem(HttpStatus.BAD_REQUEST,"INVALID_CATEGORY","Choose an active category"));
        List<String> urls=normalizeImageUrls(request.imageUrls());
        BigDecimal original=request.originalPrice();
        if(original!=null&&original.compareTo(request.price())<0)
            throw new AdminProblem(HttpStatus.BAD_REQUEST,"INVALID_ORIGINAL_PRICE","Original price must be at least the selling price.");
        String sku=normalizeSku(request.sku(),id);
        String brand=activeBrandName(request.brand(),product.getBrand());
        Map<String,String> attributeValues=validateAttributeValues(category,request.attributes());
        String oldCategory=product.getCategory().getName();
        String videoUrl=normalizeVideoUrl(request.videoUrl());
        product.updateCatalog(category,request.name().trim(),sku,brand,request.description().trim(),request.price(),original,videoUrl);
        product.setAttributeValues(serializeAttributeValues(attributeValues));
        images.deleteAllByProduct_Id(id);
        for(int index=0;index<urls.size();index++) images.save(new ProductImage(product,urls.get(index),index,product.getName()));
        List<VariantCreateRequest> additions=request.variants()==null?List.of():request.variants();
        if(!additions.isEmpty()) {
            long addedStock=additions.stream().mapToLong(VariantCreateRequest::stock).sum();
            if((long)product.getStock()+addedStock>1_000_000)
                throw new AdminProblem(HttpStatus.BAD_REQUEST,"INVALID_STOCK","Total stock across options must not exceed 1,000,000.");
            Set<String> keys=variants.findAllByProduct_IdOrderByIdAsc(id).stream().map(ProductVariant::getVariantKey)
                    .collect(java.util.stream.Collectors.toCollection(HashSet::new));
            for(VariantCreateRequest entry:additions) {
                Map<String,String> options=normalizeOptions(entry.options()); String key=variantKey(options);
                if(!keys.add(key)) throw new AdminProblem(HttpStatus.CONFLICT,"DUPLICATE_VARIANT","This option combination already exists for the product.");
                String label=options.entrySet().stream().map(option->option.getKey()+": "+option.getValue()).reduce((a,b)->a+" · "+b).orElse("Option");
                ProductVariant variant=new ProductVariant(product,key,label,writeJson(options),trimOrNull(entry.description()),entry.price(),entry.stock(),normalizeImageUrl(entry.imageUrl()));
                variant.setSku(normalizeVariantSku(entry.sku(),null));
                variants.save(variant);
            }
            product.adjustStock((int)addedStock);
        }
        audit(principal,"PRODUCT",id,"UPDATE","{\"fields\":[\"name\",\"sku\",\"brand\",\"description\",\"price\",\"originalPrice\",\"categoryId\",\"imageUrls\",\"variants\"],\"previousCategory\":\""+escapeJson(oldCategory)+"\"}");
        List<VariantAdminView> optionViews=variants.findAllByProduct_IdOrderByIdAsc(id).stream().map(this::toVariant).toList();
        return new ProductAdminView(product.getId(),product.getName(),product.getSku(),product.getBrand(),product.getDescription(),product.getPrice(),product.getOriginalPrice(),product.getStock(),category.getId(),category.getName(),product.isActive(),urls,optionViews,attributeValues,product.getVideoUrl());
    }

    @Transactional
    public VariantAdminView updateVariant(long productId,long variantId,VariantUpdateRequest request,AuthenticatedUser principal) {
        Product product=products.findByIdForCheckoutUpdate(productId).orElseThrow(()->new AdminProblem(HttpStatus.NOT_FOUND,"PRODUCT_NOT_FOUND","Product not found"));
        ProductVariant variant=variants.findForUpdate(variantId,productId).orElseThrow(()->new AdminProblem(HttpStatus.NOT_FOUND,"VARIANT_NOT_FOUND","Product option not found"));
        int oldAvailable=variant.isActive()?variant.getStock():0;
        int newAvailable=request.active()?request.stock():0;
        int adjustment=newAvailable-oldAvailable;
        if((long)product.getStock()+adjustment>1_000_000||(long)product.getStock()+adjustment<0)
            throw new AdminProblem(HttpStatus.BAD_REQUEST,"INVALID_STOCK","Total available stock must stay between 0 and 1,000,000.");
        product.adjustStock(newAvailable-oldAvailable);
        variant.updateInventory(request.stock(),request.price(),trimOrNull(request.description()),normalizeImageUrl(request.imageUrl()),request.active());
        variant.setSku(normalizeVariantSku(request.sku(),variantId));
        if(adjustment!=0) saveInventoryAdjustment(product,variant,principal,adjustment,oldAvailable,newAvailable,
                request.active()?"Admin updated variant stock":"Admin disabled variant availability");
        if(!request.active()) carts.deleteAllByVariant_Id(variantId);
        audit(principal,"PRODUCT_VARIANT",variantId,"UPDATE_INVENTORY","{\"fields\":[\"stock\",\"price\",\"description\",\"imageUrl\",\"active\"]}");
        return toVariant(variant);
    }

    @Transactional(readOnly=true)
    public PageResult<InventoryAdjustmentView> inventoryAdjustments(int pageNumber,int pageSize,String search) {
        String query=search==null?"":search.trim();
        if(query.length()>100) throw new AdminProblem(HttpStatus.BAD_REQUEST,"INVALID_SEARCH","Search must be 100 characters or less.");
        PageRequest pageable=page(pageNumber,pageSize);
        Page<InventoryAdjustment> result=query.isEmpty()?inventoryAdjustments.findAllByOrderByCreatedAtDescIdDesc(pageable)
                :inventoryAdjustments.findByProduct_NameContainingIgnoreCaseOrderByCreatedAtDescIdDesc(query,pageable);
        return mapPage(result,AdminService::toInventoryAdjustment);
    }

    @Transactional
    public InventoryAdjustmentView adjustInventory(InventoryAdjustmentRequest request,AuthenticatedUser principal) {
        Product product=products.findByIdForCheckoutUpdate(request.productId())
                .orElseThrow(()->new AdminProblem(HttpStatus.NOT_FOUND,"PRODUCT_NOT_FOUND","Product not found."));
        List<ProductVariant> productVariants=variants.findAllByProduct_IdOrderByIdAsc(product.getId());
        ProductVariant variant=null; int oldStock;
        if(request.variantId()!=null) {
            variant=variants.findForUpdate(request.variantId(),product.getId())
                    .orElseThrow(()->new AdminProblem(HttpStatus.NOT_FOUND,"VARIANT_NOT_FOUND","Product option not found."));
            if(!variant.isActive()) throw new AdminProblem(HttpStatus.CONFLICT,"VARIANT_DISABLED","Enable this option before adjusting its available stock.");
            oldStock=variant.getStock();
        } else {
            if(!productVariants.isEmpty()) throw new AdminProblem(HttpStatus.BAD_REQUEST,"VARIANT_REQUIRED","Choose a product option to adjust its stock.");
            oldStock=product.getStock();
        }
        int delta=request.quantityDelta();
        if(delta==0) throw new AdminProblem(HttpStatus.BAD_REQUEST,"ZERO_ADJUSTMENT","Enter a non-zero stock adjustment.");
        long next=(long)oldStock+delta;
        if(next<0||next>1_000_000) throw new AdminProblem(HttpStatus.BAD_REQUEST,"INVALID_STOCK_ADJUSTMENT","The adjustment must leave stock between 0 and 1,000,000.");
        int newStock=(int)next;
        if(variant==null) product.adjustStock(delta);
        else {
            product.adjustStock(delta);
            variant.updateInventory(newStock,variant.getPrice(),variant.getDescription(),variant.getImageUrl(),true);
        }
        InventoryAdjustment saved=saveInventoryAdjustment(product,variant,principal,delta,oldStock,newStock,request.reason().trim());
        audit(principal,"INVENTORY",saved.getId(),"ADJUST","{\"productId\":"+product.getId()+",\"variantId\":"+(variant==null?"null":variant.getId())+",\"delta\":"+delta+"}");
        return toInventoryAdjustment(saved);
    }

    private InventoryAdjustment saveInventoryAdjustment(Product product,ProductVariant variant,AuthenticatedUser principal,
            int delta,int previous,int resulting,String reason) {
        UserAccount admin=users.getReferenceById(principal.id());
        return inventoryAdjustments.saveAndFlush(new InventoryAdjustment(product,variant,admin,delta,previous,resulting,reason));
    }

    private static InventoryAdjustmentView toInventoryAdjustment(InventoryAdjustment entry) {
        return new InventoryAdjustmentView(entry.getId(),entry.getProduct().getId(),entry.getProduct().getName(),
                entry.getVariant()==null?null:entry.getVariant().getId(),entry.getVariant()==null?null:entry.getVariant().getDisplayLabel(),
                entry.getQuantityDelta(),entry.getPreviousStock(),entry.getResultingStock(),entry.getReason(),
                entry.getAdmin().getFirstName()+" "+entry.getAdmin().getLastName(),entry.getCreatedAt());
    }

    @Transactional
    public void deactivateProduct(long id, AuthenticatedUser principal) {
        Product product=products.findByIdForCheckoutUpdate(id)
                .orElseThrow(() -> new AdminProblem(HttpStatus.NOT_FOUND,"PRODUCT_NOT_FOUND","Product not found"));
        if (!product.isActive()) return;
        product.deactivate();
        long removedCarts=carts.deleteAllByProduct_Id(id);
        audit(principal,"PRODUCT",id,"DEACTIVATE","{\"removedCartLines\":"+removedCarts+"}");
    }

    @Transactional(readOnly=true)
    public PageResult<UserAdminView> users(int page,int size,String search) {
        String query=search==null?"":search.trim().substring(0,Math.min(100,search.trim().length()));
        return mapPage(users.searchByRole(UserRole.CUSTOMER,query,page(page,size)),AdminService::toUser);
    }

    @Transactional(readOnly=true)
    public UserAdminView user(long id) {
        return users.findById(id).map(AdminService::toUser)
                .orElseThrow(() -> new AdminProblem(HttpStatus.NOT_FOUND,"USER_NOT_FOUND","Customer not found"));
    }

    @Transactional
    public UserAdminView updateUser(long id,UserUpdateRequest request,AuthenticatedUser principal) {
        UserAccount user=users.findByIdForCartUpdate(id)
                .orElseThrow(() -> new AdminProblem(HttpStatus.NOT_FOUND,"USER_NOT_FOUND","Customer not found"));
        String email=request.email().trim().toLowerCase(Locale.ROOT);
        users.findByEmailIgnoreCase(email).filter(other -> !other.getId().equals(id)).ifPresent(other -> {
            throw new AdminProblem(HttpStatus.CONFLICT,"EMAIL_ALREADY_EXISTS","An account with this email already exists");
        });
        boolean enabled=request.enabled();
        if (user.getRole()==UserRole.ADMIN && user.isEnabled() && !enabled && users.countByRoleAndEnabledTrue(UserRole.ADMIN)<=1)
            throw new AdminProblem(HttpStatus.CONFLICT,"LAST_ADMIN_REQUIRED","The last enabled administrator cannot be disabled");
        user.updateProfile(request.firstName().trim(),request.lastName().trim(),email,enabled);
        audit(principal,"USER",id,"UPDATE_PROFILE","{\"fields\":[\"firstName\",\"lastName\",\"email\",\"enabled\"]}");
        return toUser(user);
    }

    @Transactional(readOnly=true)
    public BusinessReport report(LocalDate startDate,LocalDate endDate,String label) {
        Object[] rows=reports.summarizeOrders(toUtc(startDate.atStartOfDay(BUSINESS_ZONE)),toUtc(endDate.atStartOfDay(BUSINESS_ZONE)))
                .stream().findFirst().orElse(new Object[]{0L,BigDecimal.ZERO});
        long orderCount=((Number)rows[0]).longValue();
        BigDecimal gross=decimal(rows[1]);
        List<Object[]> categoryRows=reports.summarizeCategories(toUtc(startDate.atStartOfDay(BUSINESS_ZONE)),toUtc(endDate.atStartOfDay(BUSINESS_ZONE)));
        long quantity=categoryRows.stream().mapToLong(row -> ((Number)row[1]).longValue()).sum();
        List<CategorySales> sales=categoryRows.stream().map(row -> new CategorySales((String)row[0],((Number)row[1]).longValue(),decimal(row[2]))).toList();
        return new BusinessReport(label,"Asia/Kolkata",gross==null?BigDecimal.ZERO:gross,orderCount,quantity,sales);
    }

    @Transactional(readOnly=true)
    public BusinessReport daily(LocalDate date) { return report(date,date.plusDays(1),date.toString()); }
    @Transactional(readOnly=true)
    public BusinessReport monthly(int year,int month) {
        if (year<1970 || year>9999 || month<1 || month>12) throw new AdminProblem(HttpStatus.BAD_REQUEST,"INVALID_PERIOD","Choose a valid year and month");
        LocalDate start=LocalDate.of(year,month,1); return report(start,start.plusMonths(1),String.format("%04d-%02d",year,month));
    }
    @Transactional(readOnly=true)
    public BusinessReport yearly(int year) {
        if (year<1970 || year>9998) throw new AdminProblem(HttpStatus.BAD_REQUEST,"INVALID_PERIOD","Choose a valid year");
        LocalDate start=LocalDate.of(year,1,1); return report(start,start.plusYears(1),Integer.toString(year));
    }
    @Transactional(readOnly=true)
    public BusinessReport overall() {
        LocalDate today=LocalDate.now(BUSINESS_ZONE);
        return report(MIN_REPORT_DATE,today.plusDays(1),"Overall");
    }

    @Transactional(readOnly=true)
    public DashboardResponse dashboard(int days) {
        if(days!=7 && days!=30 && days!=90)
            throw new AdminProblem(HttpStatus.BAD_REQUEST,"INVALID_PERIOD","Choose a 7, 30, or 90 day dashboard period");
        LocalDate today=LocalDate.now(BUSINESS_ZONE);
        return dashboard(today.minusDays(days-1L),today);
    }

    @Transactional(readOnly=true)
    public DashboardResponse dashboard(LocalDate startDate,LocalDate endDate) {
        if(startDate==null||endDate==null||endDate.isBefore(startDate))
            throw new AdminProblem(HttpStatus.BAD_REQUEST,"INVALID_DATE_RANGE","Choose a start date on or before the end date.");
        if(endDate.isAfter(LocalDate.now(BUSINESS_ZONE)))
            throw new AdminProblem(HttpStatus.BAD_REQUEST,"INVALID_DATE_RANGE","The end date cannot be in the future.");
        long rangeDays=ChronoUnit.DAYS.between(startDate,endDate)+1;
        if(rangeDays>Integer.MAX_VALUE) throw new AdminProblem(HttpStatus.BAD_REQUEST,"INVALID_DATE_RANGE","This date range is too large to process.");
        int days=(int)rangeDays;
        LocalDate currentStart=startDate;
        LocalDate currentEnd=endDate.plusDays(1);
        LocalDate previousStart=currentStart.minusDays(days);
        LocalDateTime currentFrom=toUtc(currentStart.atStartOfDay(BUSINESS_ZONE));
        LocalDateTime currentTo=toUtc(currentEnd.atStartOfDay(BUSINESS_ZONE));
        LocalDateTime previousFrom=toUtc(previousStart.atStartOfDay(BUSINESS_ZONE));
        LocalDateTime previousTo=currentFrom;

        List<DailySales> trend=reports.salesByDay(currentFrom,currentTo).stream().map(row ->
                new DailySales(String.valueOf(row[0]),decimal(row[1]),((Number)row[2]).longValue())).toList();
        List<Object[]> categoryRows=reports.summarizeCategories(currentFrom,currentTo);
        List<CategorySales> categorySales=categoryRows.stream().map(row ->
                new CategorySales((String)row[0],((Number)row[1]).longValue(),decimal(row[2]))).toList();
        List<ProductPerformance> bestSellers=reports.topProducts(currentFrom,currentTo).stream().map(row ->
                new ProductPerformance(((Number)row[0]).longValue(),(String)row[1],(String)row[2],
                        ((Number)row[3]).longValue(),decimal(row[4]))).toList();
        int lowStockThreshold=storeSettings.findById((byte)1).map(com.digicart.admin.model.StoreSettings::getLowStockThreshold).orElse(5);
        List<LowStockProduct> lowStock=products.findByActiveTrueAndStockLessThanEqualOrderByStockAscIdAsc(
                        lowStockThreshold,PageRequest.of(0,6)).getContent().stream().map(product ->
                new LowStockProduct(product.getId(),product.getName(),product.getCategory().getName(),product.getStock())).toList();
        InventorySummary inventory=new InventorySummary(lowStockThreshold,products.countByActiveTrue(),
                products.countByActiveTrueAndStockLessThanEqual(lowStockThreshold),products.countByActiveTrueAndStockEquals(0),lowStock);
        List<RecentOrder> recent=reports.recentOrders().stream().map(row ->
                new RecentOrder(((Number)row[0]).longValue(),(String)row[1],(String)row[2],decimal(row[3]),String.valueOf(row[4]))).toList();
        return new DashboardResponse(days,"Asia/Kolkata",
                dashboardPeriod(currentStart,currentEnd,currentFrom,currentTo),
                dashboardPeriod(previousStart,currentStart,previousFrom,previousTo),trend,categorySales,bestSellers,inventory,recent);
    }

    private DashboardPeriod dashboardPeriod(LocalDate start,LocalDate end,LocalDateTime from,LocalDateTime to) {
        Object[] summary=reports.summarizeOrders(from,to).stream().findFirst().orElse(new Object[]{0L,BigDecimal.ZERO});
        long count=((Number)summary[0]).longValue();
        BigDecimal revenue=decimal(summary[1]);
        long quantity=reports.summarizeCategories(from,to).stream().mapToLong(row -> ((Number)row[1]).longValue()).sum();
        Object[] customerSummary=reports.summarizeCustomers(from,to).stream()
                .findFirst().orElse(new Object[]{0L,0L});
        long customers=((Number)customerSummary[0]).longValue();
        long returning=((Number)customerSummary[1]).longValue();
        BigDecimal average=count==0?BigDecimal.ZERO:revenue.divide(BigDecimal.valueOf(count),2,java.math.RoundingMode.HALF_UP);
        return new DashboardPeriod(start.toString(),end.minusDays(1).toString(),revenue,count,average,quantity,customers,returning);
    }

    private void audit(AuthenticatedUser principal,String type,long target,String action,String details) {
        UserAccount actor=users.getReferenceById(principal.id());
        audit.save(new AdminAuditEvent(actor,type,target,action,details));
    }
    private static boolean validImageUrl(String value) {
        try { URI uri=URI.create(value); return ("https".equalsIgnoreCase(uri.getScheme())||"http".equalsIgnoreCase(uri.getScheme())) && uri.getHost()!=null; }
        catch (RuntimeException ex) { return false; }
    }
    private static LocalDateTime toUtc(ZonedDateTime value) { return LocalDateTime.ofInstant(value.toInstant(),ZoneOffset.UTC); }
    private static BigDecimal decimal(Object value) {
        if (value == null) return BigDecimal.ZERO;
        if (value instanceof BigDecimal amount) return amount;
        if (value instanceof Number number) return new BigDecimal(number.toString());
        throw new IllegalStateException("Unexpected numeric report value: " + value.getClass().getName());
    }
    private static PageRequest page(int page,int size) {
        if (page<0 || size<1 || size>50) throw new AdminProblem(HttpStatus.BAD_REQUEST,"INVALID_PAGE","Page must be zero or greater and size must be between 1 and 50");
        return PageRequest.of(page,size,Sort.unsorted());
    }
    private static UserAdminView toUser(UserAccount user) {
        return new UserAdminView(user.getId(),user.getFirstName(),user.getLastName(),user.getEmail(),user.getRole().name(),user.isEnabled(),user.getCreatedAt());
    }
    private VariantAdminView toVariant(ProductVariant variant) {
        return new VariantAdminView(variant.getId(),variant.getDisplayLabel(),variant.getSku(),readOptions(variant),variant.getDescription(),variant.getPrice(),variant.getStock(),variant.getImageUrl(),variant.isActive());
    }
    private Map<String,String> normalizeOptions(Map<String,String> options) {
        if(options==null||options.isEmpty()||options.size()>6) throw new AdminProblem(HttpStatus.BAD_REQUEST,"INVALID_VARIANT_OPTIONS","Each option combination must have between 1 and 6 values.");
        Map<String,String> normalized=new TreeMap<>(String.CASE_INSENSITIVE_ORDER);
        options.forEach((key,value)->{String k=key==null?"":key.trim(),v=value==null?"":value.trim();
            if(k.isEmpty()||v.isEmpty()||k.length()>40||v.length()>80||normalized.putIfAbsent(k,v)!=null)
                throw new AdminProblem(HttpStatus.BAD_REQUEST,"INVALID_VARIANT_OPTIONS","Option names and values must be unique and non-empty.");});
        return normalized;
    }
    private String variantKey(Map<String,String> options) {
        try { String canonical=options.entrySet().stream().map(e->e.getKey().toLowerCase(Locale.ROOT)+"="+e.getValue().toLowerCase(Locale.ROOT)).reduce((a,b)->a+"&"+b).orElse("");
            return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(canonical.getBytes(StandardCharsets.UTF_8))); }
        catch(Exception ex){throw new IllegalStateException(ex);}
    }
    private String writeJson(Map<String,String> options) { return ProductOptionsJson.write(options); }
    private Map<String,String> readOptions(ProductVariant variant) { try{return ProductOptionsJson.read(variant.getOptionValues());}catch(Exception ex){return Map.of();} }
    private String normalizeImageUrl(String value) { if(value==null||value.isBlank())return null; String url=value.trim(); if(!validImageUrl(url))throw new AdminProblem(HttpStatus.BAD_REQUEST,"INVALID_IMAGE_URL","Image URLs must be valid HTTP or HTTPS links."); return url; }
    private String normalizeVideoUrl(String value) { if(value==null||value.isBlank())return null; String url=value.trim(); if(!validImageUrl(url))throw new AdminProblem(HttpStatus.BAD_REQUEST,"INVALID_VIDEO_URL","Product video must be a valid HTTP or HTTPS URL."); return url; }
    private static String trimOrNull(String value){return value==null||value.isBlank()?null:value.trim();}
    private static <S,T> PageResult<T> mapPage(Page<S> page,java.util.function.Function<S,T> converter) {
        return new PageResult<>(page.getContent().stream().map(converter).toList(),page.getNumber(),page.getSize(),page.getTotalElements(),page.getTotalPages());
    }
}

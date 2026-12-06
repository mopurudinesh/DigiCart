package com.digicart.admin.controller;

import java.time.LocalDate;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import com.digicart.admin.dto.AdminDtos.*;
import com.digicart.admin.service.AdminService;
import com.digicart.admin.service.AdminReviewService;
import com.digicart.admin.service.AdminOrderService;
import com.digicart.admin.service.AdminPaymentService;
import com.digicart.admin.service.AdminRefundService;
import com.digicart.admin.service.CouponPromotionService;
import com.digicart.admin.service.StoreSettingsService;
import com.digicart.admin.dto.AdminReviewDtos.ReviewPage;
import com.digicart.admin.dto.AdminReviewDtos.ReviewView;
import com.digicart.admin.dto.AdminReviewDtos.VisibilityRequest;
import com.digicart.admin.dto.AdminDtos.BrandStatusRequest;
import com.digicart.auth.security.AuthenticatedUser;
import jakarta.validation.Valid;

@RestController
@Validated
@RequestMapping("/admin")
public class AdminController {
    private final AdminService admin;
    private final AdminReviewService reviews;
    private final AdminOrderService orderOperations;
    private final AdminPaymentService paymentOperations;
    private final AdminRefundService refunds;
    private final CouponPromotionService promotions;
    private final StoreSettingsService storeSettings;
    public AdminController(AdminService admin, AdminReviewService reviews, AdminOrderService orderOperations,
            AdminPaymentService paymentOperations, AdminRefundService refunds,CouponPromotionService promotions,StoreSettingsService storeSettings) {
        this.admin=admin; this.reviews=reviews; this.orderOperations=orderOperations; this.paymentOperations=paymentOperations; this.refunds=refunds;this.promotions=promotions;this.storeSettings=storeSettings;
    }

    @GetMapping("/settings/store") public StoreSettingsView storeSettings(){return storeSettings.get();}
    @PutMapping("/settings/store") public StoreSettingsView updateStoreSettings(@Valid @RequestBody StoreSettingsRequest request,
            @AuthenticationPrincipal AuthenticatedUser user){return storeSettings.update(request,user);}

    @GetMapping("/coupons") public java.util.List<CouponAdminView> coupons() { return promotions.list(); }
    @PostMapping("/coupons") @ResponseStatus(HttpStatus.CREATED)
    public CouponAdminView createCoupon(@Valid @RequestBody CouponRequest request,@AuthenticationPrincipal AuthenticatedUser user) { return promotions.create(request,user); }
    @PutMapping("/coupons/{couponId}")
    public CouponAdminView updateCoupon(@PathVariable long couponId,@Valid @RequestBody CouponRequest request,@AuthenticationPrincipal AuthenticatedUser user) { return promotions.update(couponId,request,user); }
    @PatchMapping("/coupons/{couponId}/status")
    public CouponAdminView setCouponStatus(@PathVariable long couponId,@Valid @RequestBody CouponStatusRequest request,@AuthenticationPrincipal AuthenticatedUser user) { return promotions.setActive(couponId,request.active(),user); }

    @GetMapping("/payments") public PageResult<PaymentAdminView> payments(@RequestParam(defaultValue="0") int page,
            @RequestParam(defaultValue="20") int size,@RequestParam(defaultValue="") String search,
            @RequestParam(defaultValue="") String status) { return paymentOperations.list(page,size,search,status); }

    @GetMapping("/orders") public PageResult<AdminOrderView> orders(@RequestParam(defaultValue="0") int page,
            @RequestParam(defaultValue="20") int size, @RequestParam(defaultValue="") String search,
            @RequestParam(defaultValue="") String paymentStatus, @RequestParam(defaultValue="") String fulfillmentStatus) {
        return orderOperations.list(page,size,search,paymentStatus,fulfillmentStatus);
    }

    @GetMapping("/orders/{orderId}") public AdminOrderView order(@PathVariable long orderId) {
        return orderOperations.get(orderId);
    }

    @GetMapping("/users/{userId}/orders") public PageResult<AdminOrderView> customerOrders(@PathVariable long userId,
            @RequestParam(defaultValue="0") int page,@RequestParam(defaultValue="10") int size) {
        return orderOperations.listForCustomer(userId,page,size);
    }

    @PatchMapping("/orders/{orderId}/fulfillment") public AdminOrderView updateFulfillment(@PathVariable long orderId,
            @Valid @RequestBody FulfillmentStatusRequest request, @AuthenticationPrincipal AuthenticatedUser user) {
        return orderOperations.updateFulfillment(orderId,request,user);
    }

    @PostMapping("/orders/{orderId}/cancel-pending") public AdminOrderView cancelPendingCheckout(@PathVariable long orderId,
            @AuthenticationPrincipal AuthenticatedUser user) { return orderOperations.cancelPendingCheckout(orderId,user); }

    @PostMapping("/orders/{orderId}/refund") public RefundAdminView requestFullRefund(@PathVariable long orderId,
            @AuthenticationPrincipal AuthenticatedUser user) { return refunds.requestFullRefund(orderId,user); }

    @GetMapping("/reviews") public ReviewPage reviews(@RequestParam(defaultValue="0") int page,
            @RequestParam(defaultValue="20") int size) { return reviews.list(page,size); }

    @PatchMapping("/reviews/{reviewId}") public ReviewView setReviewVisibility(@PathVariable long reviewId,
            @Valid @RequestBody VisibilityRequest request,@AuthenticationPrincipal AuthenticatedUser user) {
        return reviews.setVisibility(reviewId,request.visible(),user);
    }

    @GetMapping("/products") public PageResult<ProductAdminView> products(
            @RequestParam(defaultValue="0") int page,@RequestParam(defaultValue="20") int size,
            @RequestParam(defaultValue="") String search,@RequestParam(required=false) Long categoryId,
            @RequestParam(defaultValue="") String brand,@RequestParam(required=false) Boolean active) {
        return admin.products(page,size,search,categoryId,brand,active);
    }
    @GetMapping("/categories") public java.util.List<CategoryAdminView> categories() { return admin.categories(); }
    @PostMapping("/categories") @ResponseStatus(HttpStatus.CREATED)
    public CategoryAdminView createCategory(@Valid @RequestBody CategoryRequest request,@AuthenticationPrincipal AuthenticatedUser user) {
        return admin.createCategory(request,user);
    }
    @PutMapping("/categories/{categoryId}")
    public CategoryAdminView updateCategory(@PathVariable long categoryId,@Valid @RequestBody CategoryRequest request,
            @AuthenticationPrincipal AuthenticatedUser user) { return admin.updateCategory(categoryId,request,user); }
    @DeleteMapping("/categories/{categoryId}") @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deactivateCategory(@PathVariable long categoryId,@AuthenticationPrincipal AuthenticatedUser user) {
        admin.deactivateCategory(categoryId,user);
    }
    @DeleteMapping("/categories/{categoryId}/permanent") @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteCategory(@PathVariable long categoryId,@AuthenticationPrincipal AuthenticatedUser user) {
        admin.deleteCategory(categoryId,user);
    }
    @GetMapping("/brands") public java.util.List<BrandAdminView> brands() { return admin.brands(); }
    @PostMapping("/brands") @ResponseStatus(HttpStatus.CREATED)
    public BrandAdminView createBrand(@Valid @RequestBody BrandRequest request,@AuthenticationPrincipal AuthenticatedUser user) {
        return admin.createBrand(request,user);
    }
    @PutMapping("/brands/{brandId}")
    public BrandAdminView updateBrand(@PathVariable long brandId,@Valid @RequestBody BrandRequest request,
            @AuthenticationPrincipal AuthenticatedUser user) { return admin.updateBrand(brandId,request,user); }
    @PatchMapping("/brands/{brandId}/status")
    public BrandAdminView setBrandStatus(@PathVariable long brandId,@Valid @RequestBody BrandStatusRequest request,
            @AuthenticationPrincipal AuthenticatedUser user) { return admin.setBrandActive(brandId,request.active(),user); }
    @DeleteMapping("/brands/{brandId}") @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteBrand(@PathVariable long brandId,@AuthenticationPrincipal AuthenticatedUser user) {
        admin.deleteBrand(brandId,user);
    }
    @PostMapping("/products/add") @ResponseStatus(HttpStatus.CREATED)
    public ProductAdminView addProduct(@Valid @RequestBody ProductCreateRequest request,
            @AuthenticationPrincipal AuthenticatedUser user) { return admin.addProduct(request,user); }
    @PutMapping("/products/{productId}")
    public ProductAdminView updateProduct(@PathVariable long productId,@Valid @RequestBody ProductUpdateRequest request,
            @AuthenticationPrincipal AuthenticatedUser user) { return admin.updateProduct(productId,request,user); }
    @DeleteMapping("/products/delete/{productId}") @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteProduct(@PathVariable long productId,@AuthenticationPrincipal AuthenticatedUser user) {
        admin.deactivateProduct(productId,user);
    }
    @PutMapping("/products/{productId}/variants/{variantId}")
    public VariantAdminView updateVariant(@PathVariable long productId,@PathVariable long variantId,
            @Valid @RequestBody VariantUpdateRequest request,@AuthenticationPrincipal AuthenticatedUser user) {
        return admin.updateVariant(productId,variantId,request,user);
    }
    @GetMapping("/inventory/adjustments") public PageResult<InventoryAdjustmentView> inventoryAdjustments(
            @RequestParam(defaultValue="0") int page,@RequestParam(defaultValue="20") int size,
            @RequestParam(defaultValue="") String search) { return admin.inventoryAdjustments(page,size,search); }
    @PostMapping("/inventory/adjustments") @ResponseStatus(HttpStatus.CREATED)
    public InventoryAdjustmentView adjustInventory(@Valid @RequestBody InventoryAdjustmentRequest request,
            @AuthenticationPrincipal AuthenticatedUser user) { return admin.adjustInventory(request,user); }
    @GetMapping("/users") public PageResult<UserAdminView> users(
            @RequestParam(defaultValue="0") int page,@RequestParam(defaultValue="20") int size,
            @RequestParam(defaultValue="") String search) { return admin.users(page,size,search); }
    @GetMapping("/user/getbyid/{userId}") public UserAdminView user(@PathVariable long userId) { return admin.user(userId); }
    @PutMapping("/user/modify/{userId}") public UserAdminView updateUser(@PathVariable long userId,
            @Valid @RequestBody UserUpdateRequest request,@AuthenticationPrincipal AuthenticatedUser user) {
        return admin.updateUser(userId,request,user);
    }
    @GetMapping("/business/daily") public BusinessReport daily(@RequestParam(defaultValue="") String date) {
        LocalDate requested=date.isBlank()?LocalDate.now(java.time.ZoneId.of("Asia/Kolkata")):LocalDate.parse(date);
        return admin.daily(requested);
    }
    @GetMapping("/business/monthly") public BusinessReport monthly(@RequestParam int year,@RequestParam int month) {
        return admin.monthly(year,month);
    }
    @GetMapping("/business/yearly") public BusinessReport yearly(@RequestParam int year) { return admin.yearly(year); }
    @GetMapping("/business/overall") public BusinessReport overall() { return admin.overall(); }
    @GetMapping("/dashboard") public DashboardResponse dashboard(@RequestParam(required=false) java.time.LocalDate startDate,
            @RequestParam(required=false) java.time.LocalDate endDate,@RequestParam(defaultValue="30") int days) {
        if(startDate!=null||endDate!=null) return admin.dashboard(startDate,endDate);
        return admin.dashboard(days);
    }
}

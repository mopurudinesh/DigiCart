package com.digicart.admin.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.digicart.admin.model.CouponRedemption;

public interface CouponRedemptionRepository extends JpaRepository<CouponRedemption,Long> {
    long countByCoupon_IdAndStatusIn(long couponId,List<String> statuses);
    long countByCoupon_IdAndUser_IdAndStatusIn(long couponId,long userId,List<String> statuses);
    Optional<CouponRedemption> findByOrder_Id(long orderId);
}

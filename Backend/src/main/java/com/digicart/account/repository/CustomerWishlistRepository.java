package com.digicart.account.repository;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import com.digicart.account.model.CustomerWishlistItem;

public interface CustomerWishlistRepository extends JpaRepository<CustomerWishlistItem, Long> {
    List<CustomerWishlistItem> findAllByUser_IdOrderByCreatedAtDescIdDesc(long userId);
    Optional<CustomerWishlistItem> findByUser_IdAndProduct_Id(long userId, long productId);
}

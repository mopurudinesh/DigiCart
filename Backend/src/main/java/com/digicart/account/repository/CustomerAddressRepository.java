package com.digicart.account.repository;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import com.digicart.account.model.CustomerAddress;

public interface CustomerAddressRepository extends JpaRepository<CustomerAddress, Long> {
    List<CustomerAddress> findAllByUser_IdOrderByDefaultAddressDescIdDesc(long userId);
    Optional<CustomerAddress> findByIdAndUser_Id(long id, long userId);
    boolean existsByUser_Id(long userId);
    @Modifying @Query("update CustomerAddress a set a.defaultAddress = false where a.user.id = :userId")
    int clearDefaults(@Param("userId") long userId);
    Optional<CustomerAddress> findFirstByUser_IdOrderByIdAsc(long userId);
}

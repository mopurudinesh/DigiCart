package com.digicart.admin.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.digicart.admin.model.StoreSettings;

public interface StoreSettingsRepository extends JpaRepository<StoreSettings,Byte> { }

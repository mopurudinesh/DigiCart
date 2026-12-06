package com.digicart.admin.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.digicart.admin.model.AdminAuditEvent;

public interface AdminAuditEventRepository extends JpaRepository<AdminAuditEvent, Long> { }

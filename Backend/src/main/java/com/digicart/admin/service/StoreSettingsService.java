package com.digicart.admin.service;

import java.util.Locale;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.digicart.admin.dto.AdminDtos.StoreSettingsRequest;
import com.digicart.admin.dto.AdminDtos.StoreSettingsView;
import com.digicart.admin.model.AdminAuditEvent;
import com.digicart.admin.model.StoreSettings;
import com.digicart.admin.repository.AdminAuditEventRepository;
import com.digicart.admin.repository.StoreSettingsRepository;
import com.digicart.auth.model.UserAccount;
import com.digicart.auth.repository.UserAccountRepository;
import com.digicart.auth.security.AuthenticatedUser;

@Service
public class StoreSettingsService {
    private final StoreSettingsRepository settings;
    private final UserAccountRepository users;
    private final AdminAuditEventRepository audit;
    public StoreSettingsService(StoreSettingsRepository settings,UserAccountRepository users,AdminAuditEventRepository audit){this.settings=settings;this.users=users;this.audit=audit;}

    @Transactional(readOnly=true)
    public StoreSettingsView get(){return view(settings.findById((byte)1).orElseThrow(()->new AdminProblem(HttpStatus.INTERNAL_SERVER_ERROR,"STORE_SETTINGS_MISSING","Store settings have not been initialized.")));}

    @Transactional
    public StoreSettingsView update(StoreSettingsRequest request,AuthenticatedUser principal){
        StoreSettings current=settings.findById((byte)1).orElseThrow(()->new AdminProblem(HttpStatus.INTERNAL_SERVER_ERROR,"STORE_SETTINGS_MISSING","Store settings have not been initialized."));
        UserAccount actor=users.findById(principal.id()).orElseThrow(()->new AdminProblem(HttpStatus.UNAUTHORIZED,"ADMIN_ACCOUNT_NOT_FOUND","Administrator account is no longer available."));
        String name=request.displayName().trim();String email=request.supportEmail().trim().toLowerCase(Locale.ROOT);
        if(name.isBlank())throw new AdminProblem(HttpStatus.BAD_REQUEST,"INVALID_STORE_NAME","Store display name is required.");
        current.update(name,email,request.lowStockThreshold(),actor);
        audit.save(new AdminAuditEvent(actor,"STORE_SETTINGS",1,"UPDATE","{\"displayName\":\""+name.replace("\"","\\\"")+"\",\"lowStockThreshold\":"+request.lowStockThreshold()+"}"));
        return view(current);
    }
    private static StoreSettingsView view(StoreSettings current){return new StoreSettingsView(current.getDisplayName(),current.getSupportEmail(),current.getLowStockThreshold(),current.getUpdatedAt());}
}

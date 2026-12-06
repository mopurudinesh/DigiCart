package com.digicart.admin.model;

import java.time.LocalDateTime;

import com.digicart.auth.model.UserAccount;
import jakarta.persistence.*;

@Entity
@Table(name="store_settings")
public class StoreSettings {
    @Id @Column(name="id") private Byte id;
    @Column(name="display_name",nullable=false,length=80) private String displayName;
    @Column(name="support_email",nullable=false,length=254) private String supportEmail;
    @Column(name="low_stock_threshold",nullable=false) private int lowStockThreshold;
    @ManyToOne(fetch=FetchType.LAZY) @JoinColumn(name="updated_by") private UserAccount updatedBy;
    @Column(name="updated_at",insertable=false,updatable=false) private LocalDateTime updatedAt;
    protected StoreSettings() { }
    public String getDisplayName(){return displayName;} public String getSupportEmail(){return supportEmail;}
    public int getLowStockThreshold(){return lowStockThreshold;} public LocalDateTime getUpdatedAt(){return updatedAt;}
    public void update(String name,String email,int threshold,UserAccount actor){displayName=name;supportEmail=email;lowStockThreshold=threshold;updatedBy=actor;}
}

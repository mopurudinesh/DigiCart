package com.digicart.account.model;

import com.digicart.auth.model.UserAccount;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "customer_addresses")
public class CustomerAddress {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private UserAccount user;

    @Column(nullable = false, length = 40) private String label;
    @Column(name = "recipient_name", nullable = false, length = 120) private String recipientName;
    @Column(name = "phone_number", nullable = false, length = 20) private String phoneNumber;
    @Column(name = "address_line1", nullable = false, length = 180) private String addressLine1;
    @Column(name = "address_line2", length = 180) private String addressLine2;
    @Column(nullable = false, length = 100) private String city;
    @Column(nullable = false, length = 100) private String state;
    @Column(name = "postal_code", nullable = false, length = 20) private String postalCode;
    @Column(nullable = false, length = 80) private String country;
    @Column(name = "is_default", nullable = false) private boolean defaultAddress;

    protected CustomerAddress() { }

    public CustomerAddress(UserAccount user, String label, String recipientName, String phoneNumber,
            String addressLine1, String addressLine2, String city, String state, String postalCode,
            String country, boolean defaultAddress) {
        this.user=user; this.label=label; this.recipientName=recipientName; this.phoneNumber=phoneNumber;
        this.addressLine1=addressLine1; this.addressLine2=addressLine2; this.city=city; this.state=state;
        this.postalCode=postalCode; this.country=country; this.defaultAddress=defaultAddress;
    }

    public Long getId() { return id; }
    public UserAccount getUser() { return user; }
    public String getLabel() { return label; }
    public String getRecipientName() { return recipientName; }
    public String getPhoneNumber() { return phoneNumber; }
    public String getAddressLine1() { return addressLine1; }
    public String getAddressLine2() { return addressLine2; }
    public String getCity() { return city; }
    public String getState() { return state; }
    public String getPostalCode() { return postalCode; }
    public String getCountry() { return country; }
    public boolean isDefaultAddress() { return defaultAddress; }

    public void update(String label, String recipientName, String phoneNumber, String addressLine1,
            String addressLine2, String city, String state, String postalCode, String country) {
        this.label=label; this.recipientName=recipientName; this.phoneNumber=phoneNumber;
        this.addressLine1=addressLine1; this.addressLine2=addressLine2; this.city=city;
        this.state=state; this.postalCode=postalCode; this.country=country;
    }
    public void setDefaultAddress(boolean value) { this.defaultAddress=value; }
}

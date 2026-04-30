package com.asset.management.entity;

import lombok.Getter;
import lombok.Setter;
import org.springframework.format.annotation.DateTimeFormat;

import javax.persistence.*;
import java.time.LocalDate;

@Getter
@Setter
@Entity
@Table(name = "asset_purchases")
public class AssetPurchase {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String assetName;
    private String assetType;
    private String model;
    private int quantity;
    private double unitPrice;
    private double totalPrice;
    private String supplier;
    private String status; // PENDING, APPROVED, REJECTED, COMPLETED

    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private LocalDate purchaseDate;

    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private LocalDate expectedDate;

    private String remarks;

    @ManyToOne
    @JoinColumn(name = "applicant_id")
    private User applicant;

    @ManyToOne
    @JoinColumn(name = "approver_id")
    private User approver;

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof AssetPurchase)) return false;
        return id != null && id.equals(((AssetPurchase) o).getId());
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }
}

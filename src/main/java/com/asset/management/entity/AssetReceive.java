package com.asset.management.entity;

import lombok.Getter;
import lombok.Setter;
import org.springframework.format.annotation.DateTimeFormat;

import javax.persistence.*;
import java.time.LocalDate;

@Getter
@Setter
@Entity
@Table(name = "asset_receives")
public class AssetReceive {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private int quantity;
    private String purpose;
    private String status; // PENDING, APPROVED, REJECTED

    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private LocalDate receiveDate;

    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private LocalDate approvalDate;

    private String remarks;

    @ManyToOne
    @JoinColumn(name = "asset_id")
    private Asset asset;

    @ManyToOne
    @JoinColumn(name = "receiver_id")
    private User receiver;

    @ManyToOne
    @JoinColumn(name = "approver_id")
    private User approver;

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof AssetReceive)) return false;
        return id != null && id.equals(((AssetReceive) o).getId());
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }
}

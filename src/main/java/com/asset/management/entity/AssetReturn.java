package com.asset.management.entity;

import lombok.Getter;
import lombok.Setter;
import org.springframework.format.annotation.DateTimeFormat;

import javax.persistence.*;
import java.time.LocalDate;

@Getter
@Setter
@Entity
@Table(name = "asset_returns")
public class AssetReturn {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private int quantity;
    private String reason;
    private String status; // PENDING, APPROVED, REJECTED

    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private LocalDate returnDate;

    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private LocalDate approvalDate;

    private String remarks;

    @ManyToOne
    @JoinColumn(name = "asset_id")
    private Asset asset;

    @ManyToOne
    @JoinColumn(name = "returner_id")
    private User returner;

    @ManyToOne
    @JoinColumn(name = "approver_id")
    private User approver;

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof AssetReturn)) return false;
        return id != null && id.equals(((AssetReturn) o).getId());
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }
}

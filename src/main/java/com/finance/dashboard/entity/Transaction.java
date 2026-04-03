package com.finance.dashboard.entity;

import com.finance.dashboard.enums.TransactionType;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.LocalDate;

@Entity
@Table(name="transactions")
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class Transaction {
    @Id
    @GeneratedValue(strategy= GenerationType.IDENTITY)
    private Long id;

    @Column(nullable=false)
    private BigDecimal amount;

    @Enumerated(EnumType.STRING)
    @Column(nullable=false)
    private TransactionType type;
    @Column (nullable=false)
    private String category;
    @Column(nullable = false)
    private LocalDate date;
    @Column
    private String notes;
    @Column(nullable=false,updatable=false)
    private LocalDateTime createdAt;
    @Column(nullable=false)
    private boolean deleted=false;

    @ManyToOne
    @JoinColumn(name="user_id",nullable=false)
    private User user;

    @PrePersist
    protected void onCreate(){
        createdAt=LocalDateTime.now();
    }

}

package com.tripsync.settlement.entity;

import com.tripsync.common.entity.BaseEntity;
import com.tripsync.trip.entity.Trip;
import com.tripsync.user.entity.User;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Entity
@Table(
        name = "settlements",
        indexes = {
                @Index(
                        name = "idx_settlements_trip",
                        columnList = "trip_id"
                ),
                @Index(
                        name = "idx_settlements_trip_payer",
                        columnList = "trip_id, payer_id"
                ),
                @Index(
                        name = "idx_settlements_trip_payee",
                        columnList = "trip_id, payee_id"
                )

        }
)
public class Settlement extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "trip_id", nullable = false)
    private Trip trip;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "payer_id",nullable = false)
    private User payer;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "payee_id",nullable = false)
    private User payee;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal amount;

    @Column(name = "settle_at",nullable = false)
    private LocalDateTime settleAt;

    @Column(length = 500)
    private String note;

}

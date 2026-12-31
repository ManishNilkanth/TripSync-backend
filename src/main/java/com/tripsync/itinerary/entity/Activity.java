package com.tripsync.itinerary.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Entity
@Table(
        name = "activities",
        indexes = {
                @Index(
                        name = "idx_activities_itinerary_id",
                        columnList = "itinerary_id"
                )
        }

)
public class Activity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(nullable = false,name = "itinerary_id")
    private Itinerary itinerary;

    @Column(nullable = false, length = 150)
    private String title;

    @Column(length = 1000)
    private String description;

    @Column(length = 250)
    private String location;

    @Column(name = "start_time")
    private LocalTime startTime;

    @Column(name = "end_time")
    private LocalTime endTime;

    @Column(precision = 12, scale = 2)
    private BigDecimal estimatedCost;

    @Column(name = "display_order", nullable = false)
    private Integer displayOrder = 0;
}

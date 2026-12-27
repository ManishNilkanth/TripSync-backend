package com.tripsync.itinerary.entity;


import com.tripsync.trip.entity.Trip;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Entity
@Table(
        name = "itineraries",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uk_itineraries_trip_date",
                        columnNames = {"trip_id","itinerary_date"}
                )
        }
)
public class Itinerary {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false,fetch = FetchType.LAZY)
    @JoinColumn(name = "trip_id", nullable = false)
    private Trip trip;

    @Column(nullable = false, name = "itinerary_date")
    private LocalDate itineraryDate;

    @Column(length = 1000)
    private String notes;
}

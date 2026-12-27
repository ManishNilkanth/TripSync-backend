package com.tripsync.invitation.entity;

import com.tripsync.common.entity.BaseEntity;
import com.tripsync.trip.entity.Trip;
import com.tripsync.trip.entity.TripMemberRole;
import com.tripsync.user.entity.User;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Entity
@Table(
        name = "trip_invitation",
        indexes = {
                @Index(
                        name = "idx_trip_invitation_trip_id",
                        columnList = "trip_id"
                ),
                @Index(
                        name = "idx_trip_invitation_invitee_email",
                        columnList = "invitee_email"
                )
        }
)
public class TripInvitation extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "trip_id",nullable = false)
    private Trip trip;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(nullable = false, name = "invited_by_id")
    private User user;

    @Column(name = "invitee_email", nullable = false, length = 150)
    private String inviteeEmail;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private TripMemberRole proposedRole = TripMemberRole.VIEWER;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private InvitationStatus status = InvitationStatus.PENDING;

    @Column(nullable = false, name = "expired_at")
    private LocalDateTime expiresAt;
}

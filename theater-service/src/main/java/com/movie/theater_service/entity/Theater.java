package com.movie.theater_service.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

/**
 * Represents a physical movie theater.
 * - ownerId   : The THEATER_OWNER user who owns this theater (required)
 * - managerId : An optional THEATER_MANAGER user assigned to handle day-to-day operations
 */
@Entity
@Table(name = "theaters", indexes = {
        @Index(name = "idx_theater_owner",   columnList = "ownerId"),
        @Index(name = "idx_theater_city",    columnList = "city"),
        @Index(name = "idx_theater_active",  columnList = "isActive")
})
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Theater {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    private String address;

    @Column(nullable = false)
    private String city;

    @Column(nullable = false)
    private String state;

    @Column(nullable = false)
    private String zipCode;

    @Column(nullable = false)
    private String phoneNumber;

    @Column(nullable = false)
    private Integer totalScreens;

    /** The THEATER_OWNER user who owns this theater */
    @Column(nullable = false)
    private Long ownerId;

    /** An optional THEATER_MANAGER assigned by the owner or admin */
    @Column
    private Long managerId;

    @Column(nullable = false)
    private Boolean isActive;
    
    @Column
    private Double defaultBasePrice;
    
    @Column(columnDefinition = "TEXT")
    private String defaultSeatLayoutConfig;
    
    @Column(columnDefinition = "TEXT")
    private String concessionsConfig;

    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(nullable = false)
    private LocalDateTime updatedAt;
}

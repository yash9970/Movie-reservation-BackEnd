package com.movie.user_service.entity;

/**
 * User roles in the Movie Reservation System:
 * - CUSTOMER        : Regular user who browses movies and books tickets
 * - THEATER_OWNER   : Owns one or more theaters, can manage their cinemas and showtimes
 * - THEATER_MANAGER : Manages a specific theater on behalf of an owner (e.g. daily ops)
 * - ADMIN           : Super-admin with full system access
 */
public enum UserRole {
    CUSTOMER,
    THEATER_OWNER,
    THEATER_MANAGER,
    ADMIN
}

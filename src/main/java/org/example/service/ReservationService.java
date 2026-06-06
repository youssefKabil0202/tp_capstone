package org.example.service;

import org.example.model.Reservation;
import org.example.model.StatutReservation;
import java.time.LocalDateTime;
import java.util.List;

public interface ReservationService {
    Reservation createReservation(Reservation reservation);
    Reservation updateReservation(Reservation reservation);
    void cancelReservation(Long reservationId);
    void confirmReservation(Long reservationId);
    Reservation getReservationById(Long id);
    List<Reservation> getReservationsByUser(Long userId);
    List<Reservation> getReservationsByRoom(Long roomId);
    List<Reservation> getReservationsByDateRange(LocalDateTime debut, LocalDateTime fin);
    List<Reservation> getReservationsByStatut(StatutReservation statut);
    boolean isRoomAvailable(Long roomId, LocalDateTime debut, LocalDateTime fin);
    List<Reservation> getUpcomingReservations(int limit);
}
package org.example.repository;

import org.example.model.Reservation;
import org.example.model.StatutReservation;
import java.time.LocalDateTime;
import java.util.List;

public interface ReservationRepository {
    Reservation findById(Long id);
    List<Reservation> findAll();
    List<Reservation> findByUtilisateurId(Long utilisateurId);
    List<Reservation> findBySalleId(Long salleId);
    List<Reservation> findByDateRange(LocalDateTime debut, LocalDateTime fin);
    List<Reservation> findByStatut(StatutReservation statut);
    List<Reservation> findConflictsForSalle(Long salleId, LocalDateTime debut, LocalDateTime fin);
    void save(Reservation reservation);
    void update(Reservation reservation);
    void delete(Reservation reservation);
    void deleteById(Long id);
    long count();
    boolean existsConflictingReservation(Long salleId, LocalDateTime debut, LocalDateTime fin, Long excludeReservationId);
}

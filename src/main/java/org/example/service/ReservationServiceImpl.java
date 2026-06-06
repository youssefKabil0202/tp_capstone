package org.example.service;

import org.example.model.Reservation;
import org.example.model.StatutReservation;
import org.example.repository.ReservationRepository;
import org.example.repository.SalleRepository;
import javax.persistence.EntityManager;
import javax.persistence.OptimisticLockException;
import java.time.LocalDateTime;
import java.util.List;

public class ReservationServiceImpl implements ReservationService {

    private final EntityManager em;
    private final ReservationRepository reservationRepository;

    public ReservationServiceImpl(EntityManager em, ReservationRepository reservationRepository) {
        this.em = em;
        this.reservationRepository = reservationRepository;
    }

    @Override
    public Reservation createReservation(Reservation reservation) {
        // Vérifier la disponibilité
        if (!isRoomAvailable(reservation.getSalle().getId(),
                reservation.getDateDebut(),
                reservation.getDateFin())) {
            throw new IllegalStateException("La salle n'est pas disponible sur ce créneau");
        }

        // Vérifier que la date de fin est après la date de début
        if (reservation.getDateFin().isBefore(reservation.getDateDebut())) {
            throw new IllegalArgumentException("La date de fin doit être après la date de début");
        }

        em.getTransaction().begin();
        try {
            reservationRepository.save(reservation);
            em.getTransaction().commit();
            return reservation;
        } catch (Exception e) {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            throw new RuntimeException("Erreur lors de la création de la réservation: " + e.getMessage(), e);
        }
    }

    @Override
    public Reservation updateReservation(Reservation reservation) {
        em.getTransaction().begin();
        try {
            Reservation updated = reservationRepository.findById(reservation.getId());
            if (updated == null) {
                throw new RuntimeException("Réservation non trouvée");
            }

            // Vérifier la disponibilité si les dates ont changé
            if (!updated.getDateDebut().equals(reservation.getDateDebut()) ||
                    !updated.getDateFin().equals(reservation.getDateFin())) {
                if (!isRoomAvailable(updated.getSalle().getId(),
                        reservation.getDateDebut(),
                        reservation.getDateFin())) {
                    throw new IllegalStateException("La salle n'est pas disponible sur ce créneau");
                }
            }

            updated.setDateDebut(reservation.getDateDebut());
            updated.setDateFin(reservation.getDateFin());
            updated.setMotif(reservation.getMotif());
            updated.setStatut(reservation.getStatut());

            reservationRepository.update(updated);
            em.getTransaction().commit();
            return updated;
        } catch (OptimisticLockException e) {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            throw new RuntimeException("Conflit de modification. Veuillez réessayer.", e);
        } catch (Exception e) {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            throw new RuntimeException("Erreur lors de la mise à jour: " + e.getMessage(), e);
        }
    }

    @Override
    public void cancelReservation(Long reservationId) {
        em.getTransaction().begin();
        try {
            Reservation reservation = reservationRepository.findById(reservationId);
            if (reservation == null) {
                throw new RuntimeException("Réservation non trouvée");
            }
            reservation.setStatut(StatutReservation.ANNULEE);
            reservationRepository.update(reservation);
            em.getTransaction().commit();
        } catch (Exception e) {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            throw new RuntimeException("Erreur lors de l'annulation: " + e.getMessage(), e);
        }
    }

    @Override
    public void confirmReservation(Long reservationId) {
        em.getTransaction().begin();
        try {
            Reservation reservation = reservationRepository.findById(reservationId);
            if (reservation == null) {
                throw new RuntimeException("Réservation non trouvée");
            }
            reservation.setStatut(StatutReservation.CONFIRMEE);
            reservationRepository.update(reservation);
            em.getTransaction().commit();
        } catch (Exception e) {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            throw new RuntimeException("Erreur lors de la confirmation: " + e.getMessage(), e);
        }
    }

    @Override
    public Reservation getReservationById(Long id) {
        return reservationRepository.findById(id);
    }

    @Override
    public List<Reservation> getReservationsByUser(Long userId) {
        return reservationRepository.findByUtilisateurId(userId);
    }

    @Override
    public List<Reservation> getReservationsByRoom(Long roomId) {
        return reservationRepository.findBySalleId(roomId);
    }

    @Override
    public List<Reservation> getReservationsByDateRange(LocalDateTime debut, LocalDateTime fin) {
        return reservationRepository.findByDateRange(debut, fin);
    }

    @Override
    public List<Reservation> getReservationsByStatut(StatutReservation statut) {
        return reservationRepository.findByStatut(statut);
    }

    @Override
    public boolean isRoomAvailable(Long roomId, LocalDateTime debut, LocalDateTime fin) {
        return !reservationRepository.existsConflictingReservation(roomId, debut, fin, null);
    }

    @Override
    public List<Reservation> getUpcomingReservations(int limit) {
        return em.createQuery(
                        "SELECT r FROM Reservation r WHERE r.dateDebut > :now AND r.statut = :statut ORDER BY r.dateDebut",
                        Reservation.class)
                .setParameter("now", LocalDateTime.now())
                .setParameter("statut", StatutReservation.CONFIRMEE)
                .setMaxResults(limit)
                .getResultList();
    }
}
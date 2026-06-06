package org.example.repository;

import org.example.model.Reservation;
import org.example.model.StatutReservation;
import javax.persistence.EntityManager;
import javax.persistence.TypedQuery;
import java.time.LocalDateTime;
import java.util.List;

public class ReservationRepositoryImpl implements ReservationRepository {

    private final EntityManager em;

    public ReservationRepositoryImpl(EntityManager em) {
        this.em = em;
    }

    @Override
    public Reservation findById(Long id) {
        return em.find(Reservation.class, id);
    }

    @Override
    public List<Reservation> findAll() {
        return em.createQuery("SELECT r FROM Reservation r", Reservation.class).getResultList();
    }

    @Override
    public List<Reservation> findByUtilisateurId(Long utilisateurId) {
        return em.createQuery("SELECT r FROM Reservation r WHERE r.utilisateur.id = :userId", Reservation.class)
                .setParameter("userId", utilisateurId)
                .getResultList();
    }

    @Override
    public List<Reservation> findBySalleId(Long salleId) {
        return em.createQuery("SELECT r FROM Reservation r WHERE r.salle.id = :salleId", Reservation.class)
                .setParameter("salleId", salleId)
                .getResultList();
    }

    @Override
    public List<Reservation> findByDateRange(LocalDateTime debut, LocalDateTime fin) {
        return em.createQuery("SELECT r FROM Reservation r WHERE r.dateDebut >= :debut AND r.dateFin <= :fin", Reservation.class)
                .setParameter("debut", debut)
                .setParameter("fin", fin)
                .getResultList();
    }

    @Override
    public List<Reservation> findByStatut(StatutReservation statut) {
        return em.createQuery("SELECT r FROM Reservation r WHERE r.statut = :statut", Reservation.class)
                .setParameter("statut", statut)
                .getResultList();
    }

    @Override
    public List<Reservation> findConflictsForSalle(Long salleId, LocalDateTime debut, LocalDateTime fin) {
        return em.createQuery(
                        "SELECT r FROM Reservation r WHERE r.salle.id = :salleId " +
                                "AND r.statut != :annule " +
                                "AND ((r.dateDebut <= :fin AND r.dateFin >= :debut))",
                        Reservation.class)
                .setParameter("salleId", salleId)
                .setParameter("debut", debut)
                .setParameter("fin", fin)
                .setParameter("annule", StatutReservation.ANNULEE)
                .getResultList();
    }

    @Override
    public void save(Reservation reservation) {
        em.persist(reservation);
    }

    @Override
    public void update(Reservation reservation) {
        em.merge(reservation);
    }

    @Override
    public void delete(Reservation reservation) {
        em.remove(em.contains(reservation) ? reservation : em.merge(reservation));
    }

    @Override
    public void deleteById(Long id) {
        Reservation reservation = findById(id);
        if (reservation != null) {
            delete(reservation);
        }
    }

    @Override
    public long count() {
        return em.createQuery("SELECT COUNT(r) FROM Reservation r", Long.class).getSingleResult();
    }

    @Override
    public boolean existsConflictingReservation(Long salleId, LocalDateTime debut, LocalDateTime fin, Long excludeReservationId) {
        String jpql = "SELECT COUNT(r) FROM Reservation r WHERE r.salle.id = :salleId " +
                "AND r.statut != :annule " +
                "AND ((r.dateDebut <= :fin AND r.dateFin >= :debut))";

        if (excludeReservationId != null) {
            jpql += " AND r.id != :excludeId";
        }

        TypedQuery<Long> query = em.createQuery(jpql, Long.class)
                .setParameter("salleId", salleId)
                .setParameter("debut", debut)
                .setParameter("fin", fin)
                .setParameter("annule", StatutReservation.ANNULEE);

        if (excludeReservationId != null) {
            query.setParameter("excludeId", excludeReservationId);
        }

        return query.getSingleResult() > 0;
    }
}
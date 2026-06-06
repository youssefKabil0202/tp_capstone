package org.example.repository;

import org.example.model.Salle;
import org.example.model.StatutReservation;
import javax.persistence.EntityManager;
import javax.persistence.TypedQuery;
import javax.persistence.criteria.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class SalleRepositoryImpl implements SalleRepository {

    private final EntityManager em;

    public SalleRepositoryImpl(EntityManager em) {
        this.em = em;
    }

    @Override
    public Salle findById(Long id) {
        return em.find(Salle.class, id);
    }

    @Override
    public List<Salle> findAll() {
        return em.createQuery("SELECT s FROM Salle s", Salle.class).getResultList();
    }

    @Override
    public List<Salle> findByCapaciteMin(Integer capaciteMin) {
        return em.createQuery("SELECT s FROM Salle s WHERE s.capacite >= :capacite", Salle.class)
                .setParameter("capacite", capaciteMin)
                .getResultList();
    }

    @Override
    public List<Salle> findByBatiment(String batiment) {
        return em.createQuery("SELECT s FROM Salle s WHERE s.batiment = :batiment", Salle.class)
                .setParameter("batiment", batiment)
                .getResultList();
    }

    @Override
    public List<Salle> findByEquipementId(Long equipementId) {
        return em.createQuery("SELECT DISTINCT s FROM Salle s JOIN s.equipements e WHERE e.id = :equipementId", Salle.class)
                .setParameter("equipementId", equipementId)
                .getResultList();
    }

    @Override
    public List<Salle> findAvailableRooms(LocalDateTime debut, LocalDateTime fin) {
        return em.createQuery(
                        "SELECT DISTINCT s FROM Salle s WHERE s.id NOT IN " +
                                "(SELECT r.salle.id FROM Reservation r " +
                                "WHERE r.statut != :annule " +
                                "AND (r.dateDebut < :fin AND r.dateFin > :debut))",
                        Salle.class)
                .setParameter("debut", debut)
                .setParameter("fin", fin)
                .setParameter("annule", StatutReservation.ANNULEE)
                .getResultList();
    }

    @Override
    public List<Salle> findAvailableRoomsWithMinCapacity(LocalDateTime debut, LocalDateTime fin, Integer capaciteMin) {
        return em.createQuery(
                        "SELECT DISTINCT s FROM Salle s WHERE s.capacite >= :capaciteMin " +
                                "AND s.id NOT IN " +
                                "(SELECT r.salle.id FROM Reservation r " +
                                "WHERE r.statut != :annule " +
                                "AND (r.dateDebut < :fin AND r.dateFin > :debut))",
                        Salle.class)
                .setParameter("debut", debut)
                .setParameter("fin", fin)
                .setParameter("capaciteMin", capaciteMin)
                .setParameter("annule", StatutReservation.ANNULEE)
                .getResultList();
    }

    @Override
    public List<Salle> searchRooms(Map<String, Object> criteria) {
        CriteriaBuilder cb = em.getCriteriaBuilder();
        CriteriaQuery<Salle> cq = cb.createQuery(Salle.class);
        Root<Salle> salle = cq.from(Salle.class);
        List<Predicate> predicates = new ArrayList<>();

        if (criteria.containsKey("capaciteMin")) {
            predicates.add(cb.ge(salle.get("capacite"), (Integer) criteria.get("capaciteMin")));
        }

        if (criteria.containsKey("capaciteMax")) {
            predicates.add(cb.le(salle.get("capacite"), (Integer) criteria.get("capaciteMax")));
        }

        if (criteria.containsKey("batiment")) {
            predicates.add(cb.equal(salle.get("batiment"), criteria.get("batiment")));
        }

        if (criteria.containsKey("etage")) {
            predicates.add(cb.equal(salle.get("etage"), criteria.get("etage")));
        }

        if (criteria.containsKey("equipement")) {
            Long equipementId = (Long) criteria.get("equipement");
            Join<Salle, Object> equipements = salle.join("equipements");
            predicates.add(cb.equal(equipements.get("id"), equipementId));
            cq.distinct(true);
        }

        cq.where(predicates.toArray(new Predicate[0]));
        cq.orderBy(cb.asc(salle.get("nom")));

        return em.createQuery(cq).getResultList();
    }

    @Override
    public void save(Salle salle) {
        em.persist(salle);
    }

    @Override
    public void update(Salle salle) {
        em.merge(salle);
    }

    @Override
    public void delete(Salle salle) {
        em.remove(em.contains(salle) ? salle : em.merge(salle));
    }

    @Override
    public void deleteById(Long id) {
        Salle salle = findById(id);
        if (salle != null) {
            delete(salle);
        }
    }

    @Override
    public long count() {
        return em.createQuery("SELECT COUNT(s) FROM Salle s", Long.class).getSingleResult();
    }

    @Override
    public List<Salle> findPaginated(int page, int pageSize) {
        return em.createQuery("SELECT s FROM Salle s ORDER BY s.id", Salle.class)
                .setFirstResult((page - 1) * pageSize)
                .setMaxResults(pageSize)
                .getResultList();
    }

    @Override
    public int getTotalPages(int pageSize) {
        long total = count();
        return (int) Math.ceil((double) total / pageSize);
    }
}

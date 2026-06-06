package org.example.service;

import org.example.model.Salle;
import org.example.repository.SalleRepository;
import javax.persistence.EntityManager;
import javax.persistence.OptimisticLockException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

public class SalleServiceImpl implements SalleService {

    private final EntityManager em;
    private final SalleRepository salleRepository;

    public SalleServiceImpl(EntityManager em, SalleRepository salleRepository) {
        this.em = em;
        this.salleRepository = salleRepository;
    }

    @Override
    public Salle createSalle(Salle salle) {
        em.getTransaction().begin();
        try {
            salleRepository.save(salle);
            em.getTransaction().commit();
            return salle;
        } catch (Exception e) {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            throw new RuntimeException("Erreur lors de la création de la salle: " + e.getMessage(), e);
        }
    }

    @Override
    public Salle updateSalle(Salle salle) {
        em.getTransaction().begin();
        try {
            Salle updated = salleRepository.findById(salle.getId());
            if (updated == null) {
                throw new RuntimeException("Salle non trouvée");
            }

            updated.setNom(salle.getNom());
            updated.setCapacite(salle.getCapacite());
            updated.setDescription(salle.getDescription());
            updated.setBatiment(salle.getBatiment());
            updated.setEtage(salle.getEtage());
            updated.setNumero(salle.getNumero());
            updated.setEquipements(salle.getEquipements());

            salleRepository.update(updated);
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
    public void deleteSalle(Long salleId) {
        em.getTransaction().begin();
        try {
            Salle salle = salleRepository.findById(salleId);
            if (salle == null) {
                throw new RuntimeException("Salle non trouvée");
            }
            salleRepository.delete(salle);
            em.getTransaction().commit();
        } catch (Exception e) {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            throw new RuntimeException("Erreur lors de la suppression: " + e.getMessage(), e);
        }
    }

    @Override
    public Salle getSalleById(Long id) {
        return salleRepository.findById(id);
    }

    @Override
    public List<Salle> getAllSalles() {
        return salleRepository.findAll();
    }

    @Override
    public List<Salle> findAvailableRooms(LocalDateTime debut, LocalDateTime fin) {
        return salleRepository.findAvailableRooms(debut, fin);
    }

    @Override
    public List<Salle> findAvailableRoomsWithCapacity(LocalDateTime debut, LocalDateTime fin, Integer capaciteMin) {
        if (capaciteMin == null || capaciteMin <= 0) {
            return findAvailableRooms(debut, fin);
        }
        return salleRepository.findAvailableRoomsWithMinCapacity(debut, fin, capaciteMin);
    }

    @Override
    public List<Salle> searchRooms(Map<String, Object> criteria) {
        return salleRepository.searchRooms(criteria);
    }

    @Override
    public List<Salle> getRoomsByCapacity(Integer capaciteMin) {
        return salleRepository.findByCapaciteMin(capaciteMin);
    }

    @Override
    public List<Salle> getRoomsByBuilding(String batiment) {
        return salleRepository.findByBatiment(batiment);
    }

    @Override
    public List<Salle> getRoomsByEquipment(Long equipementId) {
        return salleRepository.findByEquipementId(equipementId);
    }

    @Override
    public List<Salle> getPaginatedRooms(int page, int pageSize) {
        return salleRepository.findPaginated(page, pageSize);
    }

    @Override
    public int getTotalPages(int pageSize) {
        return salleRepository.getTotalPages(pageSize);
    }

    @Override
    public long countRooms() {
        return salleRepository.count();
    }
}
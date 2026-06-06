package org.example.repository;


import org.example.model.Salle;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

public interface SalleRepository {
    Salle findById(Long id);
    List<Salle> findAll();
    List<Salle> findByCapaciteMin(Integer capaciteMin);
    List<Salle> findByBatiment(String batiment);
    List<Salle> findByEquipementId(Long equipementId);
    List<Salle> findAvailableRooms(LocalDateTime debut, LocalDateTime fin);
    List<Salle> findAvailableRoomsWithMinCapacity(LocalDateTime debut, LocalDateTime fin, Integer capaciteMin);
    List<Salle> searchRooms(Map<String, Object> criteria);
    void save(Salle salle);
    void update(Salle salle);
    void delete(Salle salle);
    void deleteById(Long id);
    long count();
    List<Salle> findPaginated(int page, int pageSize);
    int getTotalPages(int pageSize);
}
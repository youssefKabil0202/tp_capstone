package org.example.service;

import org.example.model.Salle;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

public interface SalleService {
    Salle createSalle(Salle salle);
    Salle updateSalle(Salle salle);
    void deleteSalle(Long salleId);
    Salle getSalleById(Long id);
    List<Salle> getAllSalles();
    List<Salle> findAvailableRooms(LocalDateTime debut, LocalDateTime fin);
    List<Salle> findAvailableRoomsWithCapacity(LocalDateTime debut, LocalDateTime fin, Integer capaciteMin);
    List<Salle> searchRooms(Map<String, Object> criteria);
    List<Salle> getRoomsByCapacity(Integer capaciteMin);
    List<Salle> getRoomsByBuilding(String batiment);
    List<Salle> getRoomsByEquipment(Long equipementId);
    List<Salle> getPaginatedRooms(int page, int pageSize);
    int getTotalPages(int pageSize);
    long countRooms();
}
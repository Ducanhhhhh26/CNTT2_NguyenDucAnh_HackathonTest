package com.pawcare;

import java.time.LocalDate;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface StayRepository extends JpaRepository<Stay, Long> {
    List<Stay> findByCheckInDate(LocalDate date);
    List<Stay> findByPetNameContainingIgnoreCaseOrderByIdAsc(String name);
    List<Stay> findByPetNameContainingIgnoreCaseAndStatusOrderByIdAsc(String name, String status);
    long countByCheckInDateAndKennelTypeAndStatus(LocalDate date, String type, String status);
}

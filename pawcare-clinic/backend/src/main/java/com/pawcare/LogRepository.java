package com.pawcare;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface LogRepository extends JpaRepository<RescheduleLog, Long> {
    List<RescheduleLog> findByStayIdOrderByIdAsc(Long stayId);
}

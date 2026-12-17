package com.pawcare;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name = "reschedule_logs")
public class RescheduleLog {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;
    public Long stayId;
    public LocalDate oldDate, newDate, actionDate;
    public int daysBefore, fee;
}

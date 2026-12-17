package com.pawcare;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name = "stays")
public class Stay {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;
    public String petName;
    public String ownerName;
    public String kennelType;
    public LocalDate checkInDate;
    public int nights;
    public int totalPrice;
    public String status;
    public int rescheduleCount, totalFee, discount, finalAmount;
}

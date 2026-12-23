package com.eshwar.tracker;
import jakarta.persistence.*;
import java.time.*;

@Entity @Table(uniqueConstraints = @UniqueConstraint(columnNames = {"user_id", "work_date"}))
public class Attendance {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) public Long id;
    @ManyToOne(optional = false) @JoinColumn(name = "user_id") public User user;
    @Column(name = "work_date") public LocalDate workDate;
    public LocalTime checkIn;
    public LocalTime checkOut;
}

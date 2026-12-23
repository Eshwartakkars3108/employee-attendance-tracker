package com.eshwar.tracker;
import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
public class LeaveRequest {
    public enum Status { PENDING, APPROVED, REJECTED }
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) public Long id;
    @ManyToOne(optional = false) public User user;
    public LocalDate fromDate;
    public LocalDate toDate;
    public String reason;
    @Enumerated(EnumType.STRING) public Status status = Status.PENDING;
}

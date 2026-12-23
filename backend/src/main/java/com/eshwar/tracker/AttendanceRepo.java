package com.eshwar.tracker;
import java.util.*;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AttendanceRepo extends JpaRepository<Attendance, Long> {
    Optional<Attendance> findByUserAndWorkDate(User user, java.time.LocalDate workDate); List<Attendance> findByUserOrderByWorkDateDesc(User user);
}

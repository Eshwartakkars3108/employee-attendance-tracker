package com.eshwar.tracker;
import java.util.*;
import org.springframework.data.jpa.repository.JpaRepository;

public interface LeaveRepo extends JpaRepository<LeaveRequest, Long> {
    List<LeaveRequest> findByUserOrderByIdDesc(User user);
}

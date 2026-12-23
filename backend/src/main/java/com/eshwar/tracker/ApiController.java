package com.eshwar.tracker;
import java.security.Principal;
import java.time.*;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController @RequestMapping("/api")
public class ApiController {
    private static final ZoneId ZONE = ZoneId.of("Asia/Kolkata");
    private final UserRepo users;
    private final AttendanceRepo attendance;
    private final LeaveRepo leaves;

    ApiController(UserRepo users, AttendanceRepo attendance, LeaveRepo leaves) {
        this.users = users; this.attendance = attendance; this.leaves = leaves;
    }

    record NewLeave(LocalDate fromDate, LocalDate toDate, String reason) {}
    record Decision(LeaveRequest.Status status) {}

    private User current(Principal p) { return users.findByUsername(p.getName()).orElseThrow(); }
    private boolean isReviewer(User u) { return u.role != User.Role.EMPLOYEE; }
    private ResponseStatusException error(HttpStatus status, String message) {
        return new ResponseStatusException(status, message);
    }

    @GetMapping("/me") User me(Principal p) { return current(p); }

    @GetMapping("/attendance") List<Attendance> attendance(Principal p) {
        User u = current(p);
        return isReviewer(u) ? attendance.findAll() : attendance.findByUserOrderByWorkDateDesc(u);
    }

    @PostMapping("/attendance/check-in") Attendance checkIn(Principal p) {
        User u = current(p);
        LocalDate today = LocalDate.now(ZONE);
        if (attendance.findByUserAndWorkDate(u, today).isPresent())
            throw error(HttpStatus.CONFLICT, "You already checked in today");
        var a = new Attendance();
        a.user = u; a.workDate = today; a.checkIn = LocalTime.now(ZONE).withNano(0);
        return attendance.save(a);
    }

    @PostMapping("/attendance/check-out") Attendance checkOut(Principal p) {
        var a = attendance.findByUserAndWorkDate(current(p), LocalDate.now(ZONE))
            .orElseThrow(() -> error(HttpStatus.CONFLICT, "Check in first"));
        if (a.checkOut != null) throw error(HttpStatus.CONFLICT, "You already checked out today");
        a.checkOut = LocalTime.now(ZONE).withNano(0);
        return attendance.save(a);
    }

    @GetMapping("/leaves") List<LeaveRequest> leaves(Principal p) {
        User u = current(p);
        return isReviewer(u) ? leaves.findAll() : leaves.findByUserOrderByIdDesc(u);
    }

    @PostMapping("/leaves") LeaveRequest apply(@RequestBody NewLeave body, Principal p) {
        if (body.fromDate() == null || body.toDate() == null || body.toDate().isBefore(body.fromDate())
                || body.reason() == null || body.reason().isBlank())
            throw error(HttpStatus.BAD_REQUEST, "Enter a reason and a valid date range");
        var l = new LeaveRequest();
        l.user = current(p); l.fromDate = body.fromDate(); l.toDate = body.toDate(); l.reason = body.reason();
        return leaves.save(l);
    }

    @PatchMapping("/leaves/{id}") LeaveRequest decide(@PathVariable Long id, @RequestBody Decision body, Principal p) {
        User reviewer = current(p);
        var l = leaves.findById(id).orElseThrow(() -> error(HttpStatus.NOT_FOUND, "Leave not found"));
        if (!isReviewer(reviewer) || l.user.id.equals(reviewer.id))
            throw error(HttpStatus.FORBIDDEN, "You cannot review this request");
        if (l.status != LeaveRequest.Status.PENDING || body.status() == null || body.status() == LeaveRequest.Status.PENDING)
            throw error(HttpStatus.CONFLICT, "Only pending requests can be approved or rejected");
        l.status = body.status();
        return leaves.save(l);
    }
}

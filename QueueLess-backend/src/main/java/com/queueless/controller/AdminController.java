package com.queueless.controller;

import com.queueless.dto.Dtos.*;
import com.queueless.model.Role;
import com.queueless.service.AppointmentService;
import com.queueless.service.UserService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin")
public class AdminController {
    private final UserService users;
    private final AppointmentService appointments;

    public AdminController(UserService users, AppointmentService appointments) {
        this.users = users;
        this.appointments = appointments;
    }

    @GetMapping("/customers")
    public List<UserResponse> customers() { return users.list(Role.CUSTOMER); }

    @GetMapping("/appointments")
    public List<AppointmentResponse> allAppointments() { return appointments.all(); }

    @GetMapping("/staff")
    public List<UserResponse> staff() { return users.list(Role.STAFF); }

    @PostMapping("/staff")
    @ResponseStatus(HttpStatus.CREATED)
    public UserResponse addStaff(@Valid @RequestBody RegisterRequest request) { return users.addStaff(request); }

    @PutMapping("/staff/{id}/active")
    public UserResponse setActive(@PathVariable Long id, @RequestBody ActiveRequest request) {
        return users.setStaffActive(id, request.active());
    }
}

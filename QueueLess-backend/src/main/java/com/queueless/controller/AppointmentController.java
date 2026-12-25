package com.queueless.controller;

import com.queueless.dto.Dtos.*;
import com.queueless.model.User;
import com.queueless.service.AppointmentService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/appointments")
public class AppointmentController {
    private final AppointmentService appointments;

    public AppointmentController(AppointmentService appointments) { this.appointments = appointments; }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public AppointmentResponse book(@AuthenticationPrincipal User user, @Valid @RequestBody BookRequest request) {
        return appointments.book(user, request);
    }

    @GetMapping("/my")
    public List<AppointmentResponse> mine(@AuthenticationPrincipal User user) {
        return appointments.mine(user);
    }

    @PutMapping("/{id}/cancel")
    public AppointmentResponse cancel(@AuthenticationPrincipal User user, @PathVariable Long id) {
        return appointments.cancel(user, id);
    }
}

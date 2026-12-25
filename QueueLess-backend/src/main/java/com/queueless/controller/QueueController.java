package com.queueless.controller;

import com.queueless.dto.Dtos.*;
import com.queueless.service.AppointmentService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/queue")
public class QueueController {
    private final AppointmentService appointments;

    public QueueController(AppointmentService appointments) { this.appointments = appointments; }

    @GetMapping("/{serviceId}")
    public List<AppointmentResponse> today(@PathVariable Long serviceId) {
        return appointments.queue(serviceId);
    }

    @PostMapping("/{serviceId}/next")
    public AppointmentResponse next(@PathVariable Long serviceId) {
        return appointments.callNext(serviceId);
    }

    @PutMapping("/appointments/{id}/status")
    public AppointmentResponse status(@PathVariable Long id, @Valid @RequestBody StatusRequest request) {
        return appointments.finish(id, request.status());
    }
}

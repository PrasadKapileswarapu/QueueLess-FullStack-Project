package com.queueless.controller;

import com.queueless.dto.Dtos.*;
import com.queueless.service.ServiceManager;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/services")
public class ServiceController {
    private final ServiceManager services;

    public ServiceController(ServiceManager services) { this.services = services; }

    @GetMapping
    public List<ServiceResponse> list() { return services.list(); }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ServiceResponse add(@Valid @RequestBody ServiceRequest request) { return services.add(request); }

    @PutMapping("/{id}")
    public ServiceResponse update(@PathVariable Long id, @Valid @RequestBody ServiceRequest request) {
        return services.update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) { services.delete(id); }
}

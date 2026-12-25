package com.queueless.service;

import com.queueless.dto.Dtos.*;
import com.queueless.exception.ApiException;
import com.queueless.model.ServiceItem;
import com.queueless.repository.ServiceRepository;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

@Service
public class ServiceManager {
    private final ServiceRepository services;

    public ServiceManager(ServiceRepository services) {
        this.services = services;
    }

    public List<ServiceResponse> list() {
        return services.findByActiveTrueOrderByName().stream().map(ServiceResponse::of).toList();
    }

    public ServiceResponse add(ServiceRequest r) {
        return ServiceResponse.of(services.save(
                new ServiceItem(r.name().trim(), r.description(), r.durationMinutes())));
    }

    public ServiceResponse update(Long id, ServiceRequest r) {
        ServiceItem item = find(id);
        item.update(r.name().trim(), r.description(), r.durationMinutes());
        return ServiceResponse.of(services.save(item));
    }

    /** Soft delete, so old appointments keep their service name. */
    public void delete(Long id) {
        ServiceItem item = find(id);
        item.setActive(false);
        services.save(item);
    }

    private ServiceItem find(Long id) {
        return services.findById(id)
                .filter(ServiceItem::isActive)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Service not found"));
    }
}

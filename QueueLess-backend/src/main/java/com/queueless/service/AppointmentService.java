package com.queueless.service;

import com.queueless.dto.Dtos.*;
import com.queueless.exception.ApiException;
import com.queueless.model.*;
import com.queueless.repository.*;
import java.time.Clock;
import java.time.LocalDate;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AppointmentService {
    private static final List<Status> OPEN = List.of(Status.WAITING, Status.CALLED);

    private final AppointmentRepository appointments;
    private final ServiceRepository services;
    private final Clock clock;

    public AppointmentService(AppointmentRepository appointments, ServiceRepository services, Clock clock) {
        this.appointments = appointments;
        this.services = services;
        this.clock = clock;
    }

    @Transactional(isolation = Isolation.READ_COMMITTED)
    public AppointmentResponse book(User customer, BookRequest request) {
        LocalDate today = LocalDate.now(clock);
        if (request.date().isBefore(today) || request.date().isAfter(today.plusDays(30))) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Choose a date from today up to 30 days ahead");
        }
        ServiceItem service = lockService(request.serviceId());
        if (!service.isActive()) {
            throw new ApiException(HttpStatus.NOT_FOUND, "Service not found");
        }
        if (appointments.existsByCustomerIdAndServiceIdAndAppointmentDateAndStatusIn(
                customer.getId(), service.getId(), request.date(), OPEN)) {
            throw new ApiException(HttpStatus.CONFLICT, "You already have a token for this service on that date");
        }
        int token = appointments.lastToken(service.getId(), request.date()) + 1;
        return withQueueInfo(appointments.save(new Appointment(customer, service, request.date(), token)));
    }

    public List<AppointmentResponse> mine(User customer) {
        return appointments.findByCustomerIdOrderByAppointmentDateDescIdDesc(customer.getId())
                .stream().map(this::withQueueInfo).toList();
    }

    public List<AppointmentResponse> all() {
        return appointments.findAllByOrderByAppointmentDateDescIdDesc()
                .stream().map(AppointmentResponse::of).toList();
    }

    @Transactional(isolation = Isolation.READ_COMMITTED)
    public AppointmentResponse cancel(User customer, Long id) {
        // read only the id first, so the appointment itself is loaded after the lock
        Long serviceId = appointments.findServiceId(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Appointment not found"));
        lockService(serviceId);   // stops staff calling this token while we cancel it
        Appointment a = find(id);
        if (!a.getCustomer().getId().equals(customer.getId())) {
            throw new ApiException(HttpStatus.NOT_FOUND, "Appointment not found");
        }
        if (a.getStatus() != Status.WAITING) {
            throw new ApiException(HttpStatus.CONFLICT, "Only waiting appointments can be cancelled");
        }
        a.setStatus(Status.CANCELLED);
        return AppointmentResponse.of(a);
    }

    /** Today's queue for one service. */
    public List<AppointmentResponse> queue(Long serviceId) {
        return appointments.findByServiceIdAndAppointmentDateOrderByTokenNumber(serviceId, LocalDate.now(clock))
                .stream().map(AppointmentResponse::of).toList();
    }

    @Transactional(isolation = Isolation.READ_COMMITTED)
    public AppointmentResponse callNext(Long serviceId) {
        lockService(serviceId);
        LocalDate today = LocalDate.now(clock);
        if (first(serviceId, today, Status.CALLED) != null) {
            throw new ApiException(HttpStatus.CONFLICT, "Mark the current token Completed or No-show first");
        }
        Appointment next = first(serviceId, today, Status.WAITING);
        if (next == null) {
            throw new ApiException(HttpStatus.NOT_FOUND, "No customers are waiting");
        }
        next.setStatus(Status.CALLED);
        return AppointmentResponse.of(next);
    }

    @Transactional
    public AppointmentResponse finish(Long id, Status status) {
        if (status != Status.COMPLETED && status != Status.NO_SHOW) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Status must be COMPLETED or NO_SHOW");
        }
        Appointment a = find(id);
        if (a.getStatus() != Status.CALLED) {
            throw new ApiException(HttpStatus.CONFLICT, "Only a called token can be updated");
        }
        a.setStatus(status);
        return AppointmentResponse.of(a);
    }

    private AppointmentResponse withQueueInfo(Appointment a) {
        if (a.getStatus() != Status.WAITING || a.getAppointmentDate().isBefore(LocalDate.now(clock))) {
            return AppointmentResponse.of(a);
        }
        Long serviceId = a.getService().getId();
        long ahead = appointments.countByServiceIdAndAppointmentDateAndStatusAndTokenNumberLessThan(
                serviceId, a.getAppointmentDate(), Status.WAITING, a.getTokenNumber());
        Appointment current = first(serviceId, a.getAppointmentDate(), Status.CALLED);
        long wait = (ahead + (current == null ? 0 : 1)) * a.getService().getDurationMinutes();
        return AppointmentResponse.of(a, ahead, current == null ? null : current.getTokenNumber(), wait);
    }

    private Appointment first(Long serviceId, LocalDate date, Status status) {
        return appointments.findFirstByServiceIdAndAppointmentDateAndStatusOrderByTokenNumber(serviceId, date, status)
                .orElse(null);
    }

    private ServiceItem lockService(Long id) {
        return services.lockById(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Service not found"));
    }

    private Appointment find(Long id) {
        return appointments.findById(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Appointment not found"));
    }
}

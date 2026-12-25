package com.queueless.dto;

import com.queueless.model.*;
import jakarta.validation.constraints.*;
import java.time.LocalDate;

/** Request and response objects. Entities are never returned directly. */
public final class Dtos {
    private Dtos() { }

    public record RegisterRequest(
            @NotBlank String name,
            @NotBlank @Email String email,
            @NotBlank @Size(min = 6, max = 72) String password) { }

    public record LoginRequest(@NotBlank String email, @NotBlank String password) { }

    public record AuthResponse(String token, String name, String email, Role role) { }

    public record ServiceRequest(
            @NotBlank String name,
            @Size(max = 255) String description,
            @Min(1) @Max(480) int durationMinutes) { }

    public record ServiceResponse(Long id, String name, String description, int durationMinutes) {
        public static ServiceResponse of(ServiceItem s) {
            return new ServiceResponse(s.getId(), s.getName(), s.getDescription(), s.getDurationMinutes());
        }
    }

    public record BookRequest(@NotNull Long serviceId, @NotNull LocalDate date) { }

    public record StatusRequest(@NotNull Status status) { }

    public record ActiveRequest(boolean active) { }

    public record UserResponse(Long id, String name, String email, boolean active) {
        public static UserResponse of(User u) {
            return new UserResponse(u.getId(), u.getName(), u.getEmail(), u.isActive());
        }
    }

    public record AppointmentResponse(Long id, String customerName, Long serviceId, String serviceName,
            LocalDate date, int tokenNumber, Status status,
            Long peopleAhead, Integer nowServing, Long estimatedWaitMinutes) {
        public static AppointmentResponse of(Appointment a) {
            return of(a, null, null, null);
        }

        public static AppointmentResponse of(Appointment a, Long ahead, Integer serving, Long wait) {
            return new AppointmentResponse(a.getId(), a.getCustomer().getName(), a.getService().getId(),
                    a.getService().getName(), a.getAppointmentDate(), a.getTokenNumber(), a.getStatus(),
                    ahead, serving, wait);
        }
    }
}

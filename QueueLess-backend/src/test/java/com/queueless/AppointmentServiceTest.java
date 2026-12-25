package com.queueless;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import com.queueless.dto.Dtos.BookRequest;
import com.queueless.exception.ApiException;
import com.queueless.model.Status;
import com.queueless.repository.*;
import com.queueless.service.AppointmentService;
import java.time.*;
import org.junit.jupiter.api.Test;

class AppointmentServiceTest {
    private final Clock clock = Clock.fixed(Instant.parse("2026-01-10T06:00:00Z"), ZoneOffset.UTC);
    private final AppointmentService service = new AppointmentService(
            mock(AppointmentRepository.class), mock(ServiceRepository.class), clock);

    @Test
    void cannotBookAPastDate() {
        BookRequest request = new BookRequest(1L, LocalDate.of(2026, 1, 9));
        assertThrows(ApiException.class, () -> service.book(null, request));
    }

    @Test
    void staffCannotSetStatusBackToWaiting() {
        assertThrows(ApiException.class, () -> service.finish(1L, Status.WAITING));
    }
}

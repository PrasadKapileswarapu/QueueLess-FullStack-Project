package com.queueless.repository;

import com.queueless.model.Appointment;
import com.queueless.model.Status;
import java.time.LocalDate;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface AppointmentRepository extends JpaRepository<Appointment, Long> {
    @Query("select coalesce(max(a.tokenNumber), 0) from Appointment a "
         + "where a.service.id = :serviceId and a.appointmentDate = :date")
    int lastToken(@Param("serviceId") Long serviceId, @Param("date") LocalDate date);

    @Query("select a.service.id from Appointment a where a.id = :id")
    Optional<Long> findServiceId(@Param("id") Long id);

    boolean existsByCustomerIdAndServiceIdAndAppointmentDateAndStatusIn(
            Long customerId, Long serviceId, LocalDate date, Collection<Status> statuses);

    List<Appointment> findByCustomerIdOrderByAppointmentDateDescIdDesc(Long customerId);

    List<Appointment> findAllByOrderByAppointmentDateDescIdDesc();

    List<Appointment> findByServiceIdAndAppointmentDateOrderByTokenNumber(Long serviceId, LocalDate date);

    Optional<Appointment> findFirstByServiceIdAndAppointmentDateAndStatusOrderByTokenNumber(
            Long serviceId, LocalDate date, Status status);

    long countByServiceIdAndAppointmentDateAndStatusAndTokenNumberLessThan(
            Long serviceId, LocalDate date, Status status, int tokenNumber);
}

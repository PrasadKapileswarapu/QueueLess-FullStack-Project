package com.queueless.model;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name = "appointments", uniqueConstraints =
        @UniqueConstraint(columnNames = {"service_id", "appointment_date", "token_number"}))
public class Appointment {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(optional = false) @JoinColumn(name = "customer_id")
    private User customer;
    @ManyToOne(optional = false) @JoinColumn(name = "service_id")
    private ServiceItem service;
    @Column(name = "appointment_date", nullable = false)
    private LocalDate appointmentDate;
    @Column(name = "token_number", nullable = false)
    private int tokenNumber;
    @Enumerated(EnumType.STRING) @Column(nullable = false)
    private Status status = Status.WAITING;

    protected Appointment() { }

    public Appointment(User customer, ServiceItem service, LocalDate date, int tokenNumber) {
        this.customer = customer;
        this.service = service;
        this.appointmentDate = date;
        this.tokenNumber = tokenNumber;
    }

    public Long getId() { return id; }
    public User getCustomer() { return customer; }
    public ServiceItem getService() { return service; }
    public LocalDate getAppointmentDate() { return appointmentDate; }
    public int getTokenNumber() { return tokenNumber; }
    public Status getStatus() { return status; }
    public void setStatus(Status status) { this.status = status; }
}

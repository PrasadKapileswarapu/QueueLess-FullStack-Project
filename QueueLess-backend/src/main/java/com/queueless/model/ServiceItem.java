package com.queueless.model;

import jakarta.persistence.*;

@Entity
@Table(name = "services")
public class ServiceItem {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false)
    private String name;
    private String description;
    private int durationMinutes;
    private boolean active = true;

    protected ServiceItem() { }

    public ServiceItem(String name, String description, int durationMinutes) {
        update(name, description, durationMinutes);
    }

    public void update(String name, String description, int durationMinutes) {
        this.name = name;
        this.description = description;
        this.durationMinutes = durationMinutes;
    }

    public Long getId() { return id; }
    public String getName() { return name; }
    public String getDescription() { return description; }
    public int getDurationMinutes() { return durationMinutes; }
    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }
}

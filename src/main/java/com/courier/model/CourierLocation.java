package com.courier.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

import java.time.Instant;

@Getter
@Setter
@Entity
@Table(name = "courier_location")
public class CourierLocation extends BaseEntity {

    @Column(name = "courier_id", nullable = false)
    private Long courierId;

    @Column(name = "lat", nullable = false)
    private Double lat;

    @Column(name = "lng", nullable = false)
    private Double lng;

    @Column(name = "time", nullable = false)
    private Instant time;
}

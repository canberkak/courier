package com.courier.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.Fetch;
import org.hibernate.annotations.FetchMode;

import java.time.Instant;

@Getter
@Setter
@Entity
@Table(name = "store_entrance")
public class StoreEntrance extends BaseEntity {

    @Column(name = "courier_id", nullable = false)
    private Long courierId;

    @ManyToOne(fetch = FetchType.LAZY)
    @Fetch(FetchMode.JOIN)
    @JoinColumn(name = "store_id", nullable = false)
    private Store store;

    @Column(name = "entry_time", nullable = false)
    private Instant entryTime;
}

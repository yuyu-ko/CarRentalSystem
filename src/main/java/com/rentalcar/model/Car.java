package com.rentalcar.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

@Entity
@Table(name = "cars")
public class Car {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private CarType type;

    @NotNull
    @Min(0)
    @Column(nullable = false)
    private Integer totalCount;

    @NotNull
    @Min(0)
    @Column(nullable = false)
    private Integer availableCount;

    public Car() {
    }

    public Car(CarType type, Integer totalCount) {
        this.type = type;
        this.totalCount = totalCount;
        this.availableCount = totalCount;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public CarType getType() {
        return type;
    }

    public void setType(CarType type) {
        this.type = type;
    }

    public Integer getTotalCount() {
        return totalCount;
    }

    public void setTotalCount(Integer totalCount) {
        this.totalCount = totalCount;
    }

    public Integer getAvailableCount() {
        return availableCount;
    }

    public void setAvailableCount(Integer availableCount) {
        this.availableCount = availableCount;
    }

    public void incrementAvailable() {
        this.availableCount++;
    }

    public void decrementAvailable() {
        if (this.availableCount > 0) {
            this.availableCount--;
        }
    }
}

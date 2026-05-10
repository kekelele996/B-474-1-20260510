package com.example.lab.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.persistence.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@Entity
@Table(name = "equipments")
public class Equipment {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String code; // LABxx-xxx logic

    private String name;
    private String model;
    private String manufacturer;

    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate purchaseDate;

    private BigDecimal price;

    @ManyToOne
    @JoinColumn(name = "lab_id")
    private Lab lab;

    private String status; // NORMAL, BORROWED, REPAIRING, SCRAPPED

    private Integer lifeSpan; // in years
}

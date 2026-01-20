package com.shop.apiservice.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;
import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;

@Getter
@Setter
@Entity
@Table(name = "roles")
public class Role implements Serializable {
    @NotNull
    @Size(max = 20)
    @Id
    @Column(name = "name", length = 50, nullable = false)
    private String name;

    private String permission;
}

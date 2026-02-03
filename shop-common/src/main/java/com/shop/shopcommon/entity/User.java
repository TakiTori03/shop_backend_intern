package com.shop.shopcommon.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonManagedReference;
import com.shop.shopcommon.constant.GenderEnum;
import com.shop.shopcommon.entity.behavior.SoftDeletable;
import com.shop.shopcommon.entity.behavior.SoftDeleteEntity;
import jakarta.persistence.*;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

import static com.shop.shopcommon.constant.AppConstants.PHONE_NUMBER_REG;

@Getter
@Setter
@Entity
@Table(name = "users")
public class User extends SoftDeleteEntity implements SoftDeletable {
    @Column(name = "email", length = 100, unique = true, nullable = false)
    private String email;

    @JsonIgnore
    @Column(name = "password", length = 100, nullable = false)
    private String password;

    @Column(name = "name", length = 100, nullable = false)
    private String name;

    @Enumerated(EnumType.STRING)
    @Column(name = "gender")
    private GenderEnum gender;

    @Pattern(regexp = PHONE_NUMBER_REG)
    @Column(name = "phone_number", length = 15)
    private String phoneNumber;

    @Column(name = "address", length = 200)
    private String address;

    @Column(name = "date_of_birth")
    private Instant dateOfBirth;

    @Size(max = 256)
    @Column(name = "avatar", length = 256)
    private String avatar;

    // trang thai user (0): NOT_ACTIVATED, (1): ACTIVATED, (2): BANNED
    @Column(name = "status", nullable = false, columnDefinition = "TINYINT")
    private Integer status;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "role_name")
    private Role role;

    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL)
    @JsonManagedReference
    private List<Review> reviews = new ArrayList<>();

    @Override
    public void maskDeleted() {
        String suffix = "_del_" + System.currentTimeMillis();
        this.email = this.email + suffix;
        super.setDeleted(true);
        super.setDeletedAt(Instant.now());
    }

//    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
//    private List<UserSession> sessions = new ArrayList<>();
}
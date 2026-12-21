package com.logistiq.organisation;

import jakarta.persistence.*;
import lombok.*;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "organisations")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Organisation {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false, length = 150)
    private String name;

    @Column(name = "registration_no", unique = true, length = 60)
    private String registrationNo;

    @Column(name = "tax_number", length = 60)
    private String taxNumber;

    @Column(nullable = false, length = 150)
    private String email;

    @Column(length = 40)
    private String phone;

    private String address;

    @Column(length = 80)
    private String city;

    @Column(length = 80)
    private String province;

    @Column(nullable = false, length = 80)
    @Builder.Default
    private String country = "South Africa";

    @Column(nullable = false, length = 10)
    @Builder.Default
    private String currency = "ZAR";

    @Column(nullable = false)
    @Builder.Default
    private boolean active = true;

    @Column(name = "created_at", nullable = false, updatable = false)
    @Builder.Default
    private Instant createdAt = Instant.now();

    @Column(name = "updated_at", nullable = false)
    @Builder.Default
    private Instant updatedAt = Instant.now();

    @PreUpdate
    void touch() {
        this.updatedAt = Instant.now();
    }
}

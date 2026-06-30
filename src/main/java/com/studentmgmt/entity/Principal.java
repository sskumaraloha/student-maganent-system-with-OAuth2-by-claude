package com.studentmgmt.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.Where;

import java.time.LocalDate;
import java.util.UUID;

@Entity
@Table(name = "principals", indexes = {
        @Index(name = "idx_principals_user_id", columnList = "user_id", unique = true)
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@SQLDelete(sql = "UPDATE principals SET deleted = true WHERE id = ?")
@Where(clause = "deleted = false")
public class Principal extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id", updatable = false, nullable = false)
    private UUID id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false, unique = true)
    private User user;

    @Column(name = "qualification", length = 200)
    private String qualification;

    @Column(name = "appointment_date")
    private LocalDate appointmentDate;

    @Column(name = "office_location", length = 200)
    private String officeLocation;

    @Column(name = "deleted", nullable = false)
    @Builder.Default
    private boolean deleted = false;
}

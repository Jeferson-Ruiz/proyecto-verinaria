package com.msvc.employee.infraestructure.adapter.out.persistence.user;

import java.time.LocalDate;
import java.util.LinkedHashSet;
import java.util.Set;
import com.msvc.employee.domain.models.WorkSpace;
import com.msvc.employee.infraestructure.adapter.out.persistence.employee.EmployeeJpaEntity;
import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@Table(name = "users")
public class UserJpaEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_user")
    private Long id;

    @Column(name = "user_email", nullable = false, unique = true, length = 100)
    private String email;

    @Column(name = "user_password", nullable = false, length = 255)
    private String password;

    @Column(name = "user_system_access", nullable = false)
    private boolean systemAccess;

    @Column(name = "user_registration_date", nullable = false)
    private LocalDate registrationDate;

    @OneToOne
    @JoinColumn(name = "employee_id", unique = true)
    private EmployeeJpaEntity employee;

    @ElementCollection
    @Enumerated(EnumType.STRING)
    @CollectionTable(name = "users_work_spaces", joinColumns = @JoinColumn(name = "user_id"))
    @Column(name = "work_space")
    private Set<WorkSpace> workSpaces = new LinkedHashSet<>();

}

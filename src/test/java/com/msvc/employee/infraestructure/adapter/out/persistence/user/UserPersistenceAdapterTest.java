package com.msvc.employee.infraestructure.adapter.out.persistence.user;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import com.msvc.employee.domain.models.Employee;
import com.msvc.employee.domain.models.User;
import com.msvc.employee.domain.models.WorkSpace;
import com.msvc.employee.infraestructure.adapter.out.persistence.employee.EmployeeJpaEntity;
import java.time.LocalDate;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class UserPersistenceAdapterTest {

    @Mock
    private UserJpaRepository userJpaRepository;

    @InjectMocks
    private UserPersistenceAdapter userPersistenceAdapter;

    @Test
    void saveReturnsDomainWithEmployeeId() {
        when(userJpaRepository.save(any(UserJpaEntity.class)))
                .thenAnswer(invocation -> invocation.<UserJpaEntity>getArgument(0));
        User saved = userPersistenceAdapter.save(user());
        assertEquals(1L, saved.getEmployee().getId().longValue());
    }

    @Test
    void saveReturnsEmptyWorkSpacesWhenUserHasNullWorkSpaces() {
        User user = user();
        user.setWorkSpaces(null);
        when(userJpaRepository.save(any(UserJpaEntity.class)))
                .thenAnswer(invocation -> invocation.<UserJpaEntity>getArgument(0));
        User saved = userPersistenceAdapter.save(user);
        assertTrue(saved.getWorkSpaces().isEmpty());
    }

    @Test
    void findByIdMapsEntityToDomain() {
        when(userJpaRepository.findById(2L)).thenReturn(Optional.of(entity()));
        User user = userPersistenceAdapter.findById(2L).orElseThrow();
        assertEquals("hash", user.getPassword());
    }

    @Test
    void findByEmailReturnsEmptyWhenRepositoryIsEmpty() {
        when(userJpaRepository.findByEmail("juan@example.com")).thenReturn(Optional.empty());
        Optional<User> result = userPersistenceAdapter.findByEmail("juan@example.com");
        assertTrue(result.isEmpty());
    }

    @Test
    void findAllMapsEntitiesToDomain() {
        when(userJpaRepository.findAll()).thenReturn(List.of(entity()));
        List<User> users = userPersistenceAdapter.findAll();
        assertEquals("juan@example.com", users.get(0).getEmail());
    }

    @Test
    void existsByEmailReturnsRepositoryResult() {
        when(userJpaRepository.existsByEmail("juan@example.com")).thenReturn(true);
        boolean exists = userPersistenceAdapter.existsByEmail("juan@example.com");
        assertTrue(exists);
    }

    @Test
    void existsByEmployeeIdReturnsRepositoryResult() {
        when(userJpaRepository.existsByEmployee_Id(1L)).thenReturn(true);
        boolean exists = userPersistenceAdapter.existsByEmployeeId(1L);
        assertTrue(exists);
    }

    @Test
    void findByEmployeeIdMapsEntityToDomain() {
        when(userJpaRepository.findByEmployee_Id(1L)).thenReturn(Optional.of(entity()));
        User user = userPersistenceAdapter.findByEmployeeId(1L).orElseThrow();
        assertEquals(1L, user.getEmployee().getId().longValue());
    }

    private User user() {
        Employee employee = new Employee();
        employee.setId(1L);
        User user = new User();
        user.setId(2L);
        user.setEmail("juan@example.com");
        user.setPassword("hash");
        user.setSystemAccess(true);
        user.setRegistrationDate(LocalDate.of(2026, 1, 1));
        user.setWorkSpaces(Set.of(WorkSpace.HEALTH));
        user.setEmployee(employee);
        return user;
    }

    private UserJpaEntity entity() {
        EmployeeJpaEntity employeeEntity = new EmployeeJpaEntity();
        employeeEntity.setId(1L);
        UserJpaEntity entity = new UserJpaEntity();
        entity.setId(2L);
        entity.setEmail("juan@example.com");
        entity.setPassword("hash");
        entity.setSystemAccess(true);
        entity.setRegistrationDate(LocalDate.of(2026, 1, 1));
        entity.setWorkSpaces(new LinkedHashSet<>(Set.of(WorkSpace.HEALTH)));
        entity.setEmployee(employeeEntity);
        return entity;
    }
}

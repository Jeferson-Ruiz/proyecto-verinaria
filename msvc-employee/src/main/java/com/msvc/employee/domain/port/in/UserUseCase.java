package com.msvc.employee.domain.port.in;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import com.msvc.employee.domain.models.User;
import com.msvc.employee.domain.models.WorkSpace;

public interface UserUseCase {

    List<User> seachAllUser();

    User searchByEmail(String email);

    boolean existsByEmployeeId(Long employeeId);

    Optional<User> findByEmployeeId(Long employeeId);

    void updateEmailByEmployeeId(Long employeeId, String email);

    void updateSystemAccessByEmployeeId(Long employeeId, boolean systemAccess);

    void updateWorkSpacesByEmployeeId(Long employeeId, Set<WorkSpace> workSpaces);

    User create(User user);

    User createForEmployee(Long employeeId);

    void updatePassword(Long id, String newPassword, String oldPassword);
}

package com.msvc.employee.domain.port.out;

import com.msvc.employee.domain.models.WorkSpace;
import java.util.Set;

public interface AuthUserNotifierPort {

    void authNotify(AuthUserData data);

    void updateEmail(Long employeeId, String email);

    void updateAreas(Long employeeId, Set<WorkSpace> areas);

    void updateEnabled(Long employeeId, boolean enabled);

    record AuthUserData(
            Long empleadoId,
            String email,
            String passwordHash,
            Set<WorkSpace> areas,
            boolean enabled) {
    }
}

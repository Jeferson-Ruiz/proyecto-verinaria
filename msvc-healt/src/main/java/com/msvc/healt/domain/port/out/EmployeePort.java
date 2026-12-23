package com.msvc.healt.domain.port.out;

import java.util.Optional;

public interface EmployeePort {

    Optional<String> findFullNameByCode(String code);
}

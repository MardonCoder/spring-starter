package org.mardon.spring.dto;

import lombok.Value;
import lombok.experimental.FieldNameConstants;
import org.mardon.spring.database.entity.Role;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

@Value
@FieldNameConstants
public class UserCreateEditDto {
    String username;
//    @DateTimeFormat(pattern = "yyyy-MM-dd")
    LocalDate birthDate;
    String firstName;
    String lastName;
    Role role;
    Integer companyId;
}

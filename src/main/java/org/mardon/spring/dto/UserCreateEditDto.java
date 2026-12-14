package org.mardon.spring.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Size;
import lombok.Value;
import lombok.experimental.FieldNameConstants;
import org.mardon.spring.database.entity.Role;

import java.time.LocalDate;

@Value
@FieldNameConstants
public class UserCreateEditDto {
    @Email
    String username;

//    @DateTimeFormat(pattern = "yyyy-MM-dd")
    @Past
    LocalDate birthDate;

    @NotNull
    String firstname;

    @NotNull
            @Size(min = 3, max = 64)
    String lastname;

    Role role;

    Integer companyId;
}

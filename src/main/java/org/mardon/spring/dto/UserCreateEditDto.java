package org.mardon.spring.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Size;
import lombok.Value;
import lombok.experimental.FieldNameConstants;
import org.mardon.spring.database.entity.Role;
import org.mardon.spring.validation.UserInfo;
import org.mardon.spring.validation.group.CreateAction;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDate;

@Value
@FieldNameConstants
@UserInfo(groups = CreateAction.class)
public class UserCreateEditDto {
    @Email
    String username;

//    @DateTimeFormat(pattern = "yyyy-MM-dd")
    @Past
    LocalDate birthDate;

    String firstname;

    @Size(min = 3, max = 64)
    String lastname;

    Role role;

    Integer companyId;

    MultipartFile image;
}

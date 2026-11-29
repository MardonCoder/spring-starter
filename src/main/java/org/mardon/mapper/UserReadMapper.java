package org.mardon.mapper;

import lombok.AllArgsConstructor;
import org.mardon.spring.database.entity.Company;
import org.mardon.spring.database.entity.User;
import org.mardon.spring.dto.CompanyReadDto;
import org.mardon.spring.dto.UserReadDto;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
@AllArgsConstructor
public class UserReadMapper  implements Mapper<User, UserReadDto> {

    private final CompanyReadMapper companyReadMapper;

    @Override
    public UserReadDto map(User obj) {
        var company = Optional.ofNullable(obj.getCompany()).map(companyReadMapper::map).orElse(null);
        return new UserReadDto(
                obj.getId(), obj.getUsername(), obj.getBirthDate(), obj.getFirstName(), obj.getLastName(),
                obj.getRole(), company
        );
    }
}

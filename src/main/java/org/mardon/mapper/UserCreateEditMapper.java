package org.mardon.mapper;

import lombok.RequiredArgsConstructor;
import org.mardon.spring.database.entity.Company;
import org.mardon.spring.database.entity.User;
import org.mardon.spring.database.repository.CompanyRepository;
import org.mardon.spring.dto.UserCreateEditDto;
import org.mardon.spring.dto.UserReadDto;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
@RequiredArgsConstructor
public class UserCreateEditMapper implements Mapper<UserCreateEditDto, User> {

    private final CompanyRepository companyRepository;

    @Override
    public User map(UserCreateEditDto fromObj, User toObj) {
        copy(fromObj, toObj);
        return toObj;
    }

    @Override
    public User map(UserCreateEditDto obj) {
        var user = new User();
        copy(obj, user);

        return user;
    }

    private void copy(UserCreateEditDto obj, User user) {
        user.setUsername(obj.getUsername());
        user.setFirstName(obj.getFirstName());
        user.setLastName(obj.getLastName());
        user.setBirthDate(obj.getBirthDate());
        user.setRole(obj.getRole());
        user.setCompany(getCompany(obj.getCompanyId()));
    }

    private Company getCompany(Integer companyId){
        return Optional.ofNullable(companyId).flatMap(companyRepository::findById).orElse(null);
    }
}













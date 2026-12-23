package org.mardon.mapper;

import lombok.RequiredArgsConstructor;
import org.mardon.spring.database.entity.Company;
import org.mardon.spring.database.entity.User;
import org.mardon.spring.database.repository.CompanyRepository;
import org.mardon.spring.dto.UserCreateEditDto;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.util.Optional;
import java.util.function.Predicate;

@Component
@RequiredArgsConstructor
public class UserCreateEditMapper implements Mapper<UserCreateEditDto, User> {

    private final CompanyRepository companyRepository;

    private final PasswordEncoder passwordEncoder;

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
        user.setFirstname(obj.getFirstname());
        user.setLastname(obj.getLastname());
        user.setBirthDate(obj.getBirthDate());
        user.setRole(obj.getRole());
        user.setCompany(getCompany(obj.getCompanyId()));

        Optional.ofNullable(obj.getRawPassword())
                .filter(StringUtils::hasText)
                .map(passwordEncoder::encode)
                .ifPresent(user::setPassword);

        Optional.ofNullable(obj.getImage())
                .filter(Predicate.not(MultipartFile::isEmpty))
                .ifPresent(img -> user.setImage(img.getOriginalFilename()));
    }

    private Company getCompany(Integer companyId){
        return Optional.ofNullable(companyId).flatMap(companyRepository::findById).orElse(null);
    }
}













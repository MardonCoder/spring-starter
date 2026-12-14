package org.mardon.spring.database.repository;

import org.jooq.Condition;
import org.mardon.spring.database.entity.Company;
import org.mardon.spring.database.entity.Role;
import org.mardon.spring.database.entity.User;
import org.mardon.spring.dto.PersonalInfo;
import org.mardon.spring.dto.UserFilter;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface FilterUserRepository {
    List<User> findAllByFilter(UserFilter filter);

    List<PersonalInfo> findAllByCompanyIdAndRole(Integer companyId, Role role);

    void updateCompanyAndRole(List<User> users);

    void updateCompanyAndRoleNamed(List<User> users);

    Page<User> findAll(Condition condition, Pageable pageable);
}

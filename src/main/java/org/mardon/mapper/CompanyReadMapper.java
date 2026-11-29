package org.mardon.mapper;

import org.mardon.spring.database.entity.Company;
import org.mardon.spring.dto.CompanyReadDto;
import org.springframework.stereotype.Component;

@Component
public class CompanyReadMapper implements Mapper<Company, CompanyReadDto> {
    @Override
    public CompanyReadDto map(Company obj) {
        return new CompanyReadDto(obj.getId(), obj.getName());
    }
}

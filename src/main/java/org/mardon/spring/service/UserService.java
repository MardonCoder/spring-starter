package org.mardon.spring.service;

import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import org.jooq.Condition;
import org.jooq.impl.DSL;
import org.mardon.generated.jooq.tables.Users;
import org.mardon.mapper.UserCreateEditMapper;
import org.mardon.mapper.UserReadMapper;
import org.mardon.spring.database.entity.Company;
import org.mardon.spring.database.entity.User;
import org.mardon.spring.database.repository.CompanyRepository;
import org.mardon.spring.database.repository.UserRepository;
import org.mardon.spring.dto.CompanyReadDto;
import org.mardon.spring.dto.UserCreateEditDto;
import org.mardon.spring.dto.UserFilter;
import org.mardon.spring.dto.UserReadDto;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

// UserDetailsService берёт роль пользователя из бд автоматически
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class UserService implements UserDetailsService {

    private final UserRepository userRepository;
    private final UserReadMapper userReadMapper;
    private final UserCreateEditMapper userCreateEditMapper;
    private final ImageService imageService;

    public Page<UserReadDto> findAll(UserFilter filter, Pageable pageable){
        Condition condition = DSL.noCondition();

        if (filter.firstname() != null) {
            condition = condition.and(Users.USERS.FIRSTNAME.containsIgnoreCase(filter.firstname()));
        }
        if (filter.lastname() != null) {
            condition = condition.and(Users.USERS.LASTNAME.containsIgnoreCase(filter.lastname()));
        }
        if (filter.birthDate() != null) {
            condition = condition.and(Users.USERS.BIRTH_DATE.lessThan(filter.birthDate()));
        }

        return userRepository.findAll(condition, pageable).map(userReadMapper::map);
    }

    public List<UserReadDto> findAll(){
        return userRepository.findAll().stream().map(userReadMapper::map).toList();
    }

    public Optional<UserReadDto> findById(Long id){
        return userRepository.findById(id).map(userReadMapper::map);
    }

    public Optional<byte[]> findAvatar(Long id){
        return userRepository.findById(id)
                .map(User::getImage)
                .filter(StringUtils::hasText)
                .flatMap(imageService::get);
    }

    @Transactional
    public UserReadDto create(UserCreateEditDto userDto){
        return Optional.of(userDto)
                .map(dto -> {
                    uploadImage(dto.getImage());
                    return userCreateEditMapper.map(dto);
                })
                .map(userRepository::save)
                .map(userReadMapper::map)
                .orElseThrow();
    }

    @SneakyThrows
    private void uploadImage(MultipartFile image) {
        if (!image.isEmpty()){
            imageService.upload(image.getOriginalFilename(), image.getInputStream());
        }
    }

    @Transactional
    public Optional<UserReadDto> update(Long id, UserCreateEditDto userDto){
        return userRepository.findById(id)
                .map(entity -> {
                    uploadImage(userDto.getImage());
                    return userCreateEditMapper.map(userDto, entity);
                })
                .map(userRepository::saveAndFlush)
                .map(userReadMapper::map);
    }

    @Transactional
    public boolean delete(Long id){
        return userRepository.findById(id)
                .map(entity -> {
                    userRepository.delete(entity);
                    userRepository.flush();
                    return true;
                })
                .orElse(false);
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        return userRepository.findByUsername(username)
                .map(user -> new org.springframework.security.core.userdetails.User(
                        user.getUsername(),
                        user.getPassword(),
                        Collections.singleton(user.getRole())
                ))
                .orElseThrow(() -> new UsernameNotFoundException("failed to retrieve user: "+username));
    }
}

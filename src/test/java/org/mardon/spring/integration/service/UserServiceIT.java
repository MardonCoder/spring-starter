package org.mardon.spring.integration.service;

import lombok.RequiredArgsConstructor;
import org.junit.jupiter.api.Test;
import org.mardon.spring.database.entity.Role;
import org.mardon.spring.dto.UserCreateEditDto;
import org.mardon.spring.dto.UserReadDto;
import org.mardon.spring.integration.IntegrationTestBase;
import org.mardon.spring.service.UserService;
import org.springframework.mock.web.MockMultipartFile;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.*;

@RequiredArgsConstructor
public class UserServiceIT extends IntegrationTestBase {

    private static final Long USER_1 = 1L;
    private static final Integer COMPANY_1 = 1;

    private final UserService userService;

    @Test
    void findAllTest(){
        var users = userService.findAll();
        assertThat(users).hasSize(5);
    }

    @Test
    void findByIdTest(){
        var maybeUser = userService.findById(USER_1);
        assertTrue(maybeUser.isPresent());
        maybeUser.ifPresent(user -> assertEquals("ivan@gmail.com", user.getUsername()));
    }

    @Test
    void createTest(){
        UserCreateEditDto userDto = new UserCreateEditDto(
                "Test@gmail.com",
                "test",
                LocalDate.now(),
                "TestFN",
                "TestLN",
                Role.USER,
                COMPANY_1,
                new MockMultipartFile("test", new byte[0])
        );

        UserReadDto userReadDto = userService.create(userDto);
        assertEquals(userReadDto.getUsername(), userDto.getUsername());
        assertEquals(userReadDto.getFirstname(), userDto.getFirstname());
        assertEquals(userReadDto.getLastname(), userDto.getLastname());
        assertEquals(userReadDto.getBirthDate(), userDto.getBirthDate());
        assertSame(userReadDto.getRole(), userDto.getRole());
        assertEquals(userReadDto.getCompany().id(), userDto.getCompanyId());
    }

    @Test
    void updateTest(){
        UserCreateEditDto userDto = new UserCreateEditDto(
                "Test@gmail.com",
                "test",
                LocalDate.now(),
                "TestFN",
                "TestLN",
                Role.USER, COMPANY_1,
                new MockMultipartFile("test", new byte[0])

        );
        var actualResult = userService.update(USER_1, userDto);

        assertTrue(actualResult.isPresent());
        actualResult.ifPresent(userReadDto -> {
            assertEquals(userReadDto.getUsername(), userDto.getUsername());
            assertEquals(userReadDto.getFirstname(), userDto.getFirstname());
            assertEquals(userReadDto.getLastname(), userDto.getLastname());
            assertEquals(userReadDto.getBirthDate(), userDto.getBirthDate());
            assertSame(userReadDto.getRole(), userDto.getRole());
            assertEquals(userReadDto.getCompany().id(), userDto.getCompanyId());
        });
    }

    @Test
    void deleteTest(){
        var backup = userService.findById(USER_1);

        assertFalse(userService.delete(-124L));
        assertTrue(userService.delete(USER_1));
//
//        backup.ifPresent(u -> {
//            userService.create(new UserCreateEditDto(u.getUsername(), u.getBirthDate(),
//                    u.getFirstName(), u.getLastName(), u.getRole(), u.getCompany().id()));
//        });
    }
}

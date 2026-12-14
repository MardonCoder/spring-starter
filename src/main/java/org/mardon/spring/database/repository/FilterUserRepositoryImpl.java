package org.mardon.spring.database.repository;

import jakarta.persistence.EntityManager;
import lombok.RequiredArgsConstructor;
import org.jooq.Condition;
import org.jooq.DSLContext;
import org.jooq.Field;
import org.jooq.SortField;
import org.jooq.impl.DSL;
import org.mardon.generated.jooq.tables.Users;
import org.mardon.spring.database.entity.Role;
import org.mardon.spring.database.entity.User;
import org.mardon.spring.dto.PersonalInfo;
import org.mardon.spring.dto.UserFilter;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.support.PageableExecutionUtils;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;

import java.time.LocalDate;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

@RequiredArgsConstructor
public class FilterUserRepositoryImpl implements FilterUserRepository {

    private static final String FIND_USER_BY_COMPANY_AND_ROLE = """
            SELECT firstname, 
                   lastname, 
                   birth_date 
            FROM users
            WHERE company_id = ? AND role = ?
            """;

    //language=PostgreSQL
    private static final String UPDATE_COMPANY_AND_ROLE = """
            UPDATE users
            SET company_id = ?,
                role = ?
            WHERE id = ?
            """;

    private static final String UPDATE_COMPANY_AND_ROLE_NAMED = """
            UPDATE users
            SET company_id = :companyId,
                role = :role
            WHERE id = :id
            """;

    private final DSLContext dslContext;
    private final EntityManager entityManager;
    private final JdbcTemplate jdbcTemplate;
    private final NamedParameterJdbcTemplate namedParameterJdbcTemplate;

    @Override
    public List<User> findAllByFilter(UserFilter filter) {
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

        List<Long> ids = dslContext.select(Users.USERS.ID)
                .from(Users.USERS)
                .where(condition)
                .orderBy(Users.USERS.FIRSTNAME.asc())
                .fetch(Users.USERS.ID);

        if (ids.isEmpty()) {
            return Collections.emptyList();
        }

        return entityManager.createQuery(
                        "SELECT u FROM User u WHERE u.id IN :ids ORDER BY u.firstname ASC", User.class)
                .setParameter("ids", ids)
                .getResultList();
    }

    @Override
    public List<PersonalInfo> findAllByCompanyIdAndRole(Integer companyId, Role role) {
        return jdbcTemplate.query(FIND_USER_BY_COMPANY_AND_ROLE,
                (rs, rowNum) -> new PersonalInfo(
                        rs.getString("firstname"),
                        rs.getString("lastname"),
                        rs.getObject("birth_date", LocalDate.class)
                ), companyId, role.name());
    }

    @Override
    public void updateCompanyAndRole(List<User> users) {
        var args = users.stream()
                .map(user -> new Object[]{user.getCompany().getId(), user.getRole().name(), user.getId()})
                .toList();
        jdbcTemplate.batchUpdate(UPDATE_COMPANY_AND_ROLE, args);
    }

    @Override
    public void updateCompanyAndRoleNamed(List<User> users) {
        var args = users.stream()
                .map(user -> Map.of(
                        "companyId", user.getCompany().getId(),
                        "role", user.getRole().name(),
                        "id", user.getId()
                )).map(MapSqlParameterSource::new).toArray(MapSqlParameterSource[]::new);
        namedParameterJdbcTemplate.batchUpdate(UPDATE_COMPANY_AND_ROLE_NAMED, args);
    }

    @Override
    public Page<User> findAll(Condition condition, Pageable pageable) {
        Condition effectiveCondition = condition != null ? condition : DSL.noCondition();

        List<SortField<?>> sortFields = new ArrayList<>(toSortFields(pageable.getSort()));
        sortFields.add(Users.USERS.ID.asc()); // детерминированный порядок при пагинации

        var idQuery = dslContext.select(Users.USERS.ID)
                .from(Users.USERS)
                .where(effectiveCondition)
                .orderBy(sortFields);

        List<Long> ids = pageable.isPaged()
                ? idQuery.limit(pageable.getPageSize())
                .offset(pageable.getOffset())
                .fetch(Users.USERS.ID)
                : idQuery.fetch(Users.USERS.ID);

        if (ids.isEmpty()) {
            return PageableExecutionUtils.getPage(
                    List.of(),
                    pageable,
                    () -> dslContext.fetchCount(Users.USERS, effectiveCondition)
            );
        }

        // Допущение: поле связи в User называется company (по user.getCompany() в этом же классе)
        List<User> users = entityManager.createQuery(
                        "SELECT u FROM User u LEFT JOIN FETCH u.company WHERE u.id IN :ids",
                        User.class)
                .setParameter("ids", ids)
                .getResultList();

        // WHERE id IN (...) не гарантирует порядок — восстанавливаем порядок из jOOQ
        Map<Long, User> byId = users.stream()
                .collect(Collectors.toMap(User::getId, Function.identity()));
        List<User> ordered = ids.stream()
                .map(byId::get)
                .filter(Objects::nonNull)
                .toList();

        return PageableExecutionUtils.getPage(
                ordered,
                pageable,
                () -> dslContext.fetchCount(Users.USERS, effectiveCondition)
        );
    }

    private List<SortField<?>> toSortFields(Sort sort) {
        if (sort.isUnsorted()) {
            return List.of();
        }

        List<SortField<?>> sortFields = new ArrayList<>();
        for (Sort.Order order : sort) {
            String columnName = toSnakeCase(order.getProperty());
            Field<?> field = Arrays.stream(Users.USERS.fields())
                    .filter(f -> f.getName().equalsIgnoreCase(columnName))
                    .findFirst()
                    .orElseThrow(() -> new IllegalArgumentException("Unknown sort property: " + order.getProperty()));

            SortField<?> sortField = order.isAscending() ? field.asc() : field.desc();
            if (order.getNullHandling() == Sort.NullHandling.NULLS_FIRST) {
                sortField = sortField.nullsFirst();
            } else if (order.getNullHandling() == Sort.NullHandling.NULLS_LAST) {
                sortField = sortField.nullsLast();
            }
            sortFields.add(sortField);
        }
        return sortFields;
    }

    private String toSnakeCase(String input) {
        return input.replaceAll("([a-z0-9])([A-Z])", "$1_$2").toLowerCase(Locale.ROOT);
    }
}








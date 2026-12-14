package org.mardon.spring.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;
import org.mardon.spring.validation.impl.UserInfoValidator;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Constraint(validatedBy = UserInfoValidator.class)
@Target(ElementType.TYPE )
@Retention(RetentionPolicy.RUNTIME)
public @interface UserInfo {
    String message() default "First or lastname should be field in";

    Class<?>[] groups() default { };

    Class<? extends Payload>[] payload() default { };
}

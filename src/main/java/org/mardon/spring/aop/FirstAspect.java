package org.mardon.spring.aop;

import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.mardon.spring.validation.UserInfo;
import org.springframework.data.repository.Repository;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Aspect
@Component
public class FirstAspect {

    /*
    @within - checks annotation on the class level
     */
    @Pointcut("@within(org.springframework.stereotype.Controller)")
    public void isControllerLayer() {}

    /*
    within - checks class type name
     */
    @Pointcut("within(org.mardon.spring.service.*Service)")
    public void isServiceLayer(){}

    /*
    this - checks AOP proxy class type
    target - checks target object class type
     */
    @Pointcut("this(org.springframework.data.repository.Repository)")
//    @Pointcut("target(org.springframework.data.repository.Repository)")
    public void isRepositoryLayer(){}

    /*
    @annotation - checks annotation on method level
     */
    @Pointcut("isControllerLayer() && @annotation(org.springframework.web.bind.annotation.GetMapping)")
    public void hasGetMapping(){}

    /*
    args - checks method param type
    * - any param type
    .. - O+ any params type
     */
    @Pointcut("isControllerLayer() && args(org.springframework.ui.Model,..)")
    public void hasModelParam(){}

    /*
    @args - checks annotation on the param type
     */
    @Pointcut("isControllerLayer() && @args(org.mardon.spring.validation.UserInfo,..)")
    public void hasUserInfoParamAnnotation(){}

    /*
    bean - checks bean name
     */
    @Pointcut("bean(*Service)")
    public void isServiceLayerBean(){}

    /*
    execution(modifiers-pattern? ret-type-pattern declaring-type-pattern?name-pattern(param-pattern)g throws-pattern?)
     */
    @Pointcut("execution(public Long org.mardon.spring.service.*Service.findById(*))")
    public void anyFindByIdServiceMethod(){}
}









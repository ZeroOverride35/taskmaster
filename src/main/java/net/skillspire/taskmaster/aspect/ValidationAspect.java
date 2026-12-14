package net.skillspire.taskmaster.aspect;

import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.stereotype.Component;

@Aspect
@Component
public class ValidationAspect {

    @Before(Pointcuts.SERVICE_METHODS)
    public void validateId(JoinPoint jp) {
        Object[] args = jp.getArgs();
        Class<?>[] paramTypes = ((MethodSignature) jp.getSignature()).getParameterTypes();

        for (int i = 0; i < args.length; i++) {
            if (paramTypes[i] == Long.class || paramTypes[i] == long.class) {
                Long id = (Long) args[i];
                if (id == null || id < 0) {
                    throw new IllegalArgumentException(
                        "Invalid ID in " + jp.getSignature().getName() + ": " + id + " (must not be null or negative)"
                    );
                }
            }
        }
    }
}

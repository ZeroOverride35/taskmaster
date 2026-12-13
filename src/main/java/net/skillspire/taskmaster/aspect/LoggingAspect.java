package net.skillspire.taskmaster.aspect;

import java.util.Arrays;

import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.AfterReturning;
import org.aspectj.lang.annotation.AfterThrowing;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.springframework.stereotype.Component;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;


@Aspect//marks a class as a container for cross-cutting behavior
@Component //generic label for any helper, utility, or general-purpose class
public class LoggingAspect { //security guard that monitors the Managers office (TaskService)

    // MOVED PointCuts to its own class
    //creates a single, constant Logger tied to loggingAspect to show where logs messages come from
    private static final Logger log = LoggerFactory.getLogger(LoggingAspect.class);

    //@Pointcut("execution(* net.skillspire.taskmaster.service.TaskService.*(..))") // Defines WHICH methods to target: all methods inside TaskService
    //private void serviceMethods() {} //security guards watch list

    //tells security guard to act before calls enter the managers office (TaskService)
   @Before(Pointcuts.SERVICE_METHODS) //@Before: run before the method starts and links this advice method to the @Pointcut named serviceMethods().
    public void logBefore(JoinPoint joinPoint) {  //Declares the advice method and accepts a JoinPoint object from Spring AOP.
        log.info(
            "Calling {} with {}",
            joinPoint.getSignature().getName(), //Extracts the exact name of the TaskService method being called
            Arrays.toString(joinPoint.getArgs()) //Grabs all inputs passed into that method (getArgs() returns an Object[] array) and converts them into a clean, readable string 
        );
    }
    @AfterReturning(pointcut = Pointcuts.SERVICE_METHODS, returning = "result")
    public void logAfterReturning(JoinPoint joinPoint, Object result) {
        log.info("{} returned {}", joinPoint.getSignature().getName(), result);
    }

     @AfterThrowing(pointcut = Pointcuts.SERVICE_METHODS, throwing = "ex")
    public void logAfterThrowing(JoinPoint joinPoint, Throwable ex) {
        log.error(
            "{} threw {}: {}",
            joinPoint.getSignature().getName(),
            ex.getClass().getSimpleName(),
            ex.getMessage()
        );
    }
}
package aspect;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

@Aspect
@Component
@Order(1)
public class JournalisationAspect {

    private static final Logger log =
            LoggerFactory.getLogger(JournalisationAspect.class);

    @Around("execution(* model..*.*(..))")
    public Object journaliser(ProceedingJoinPoint joinPoint)
            throws Throwable {

        String nomMethode =
                joinPoint.getSignature().getDeclaringType().getSimpleName()
                        + "." + joinPoint.getSignature().getName();

        try {

            Object resultat = joinPoint.proceed();

            log.info("{} : SUCCES", nomMethode);

            return resultat;

        } catch (Throwable exception) {

            log.error("{} : EXCEPTION - {}",
                    nomMethode, exception.getMessage());

            throw exception;
        }
    }
}
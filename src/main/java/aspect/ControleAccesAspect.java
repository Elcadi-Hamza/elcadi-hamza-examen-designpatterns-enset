package aspect;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import security.UtilisateurCourant;
import model.Expedition;

@Aspect
@Component
@Order(2)
public class ControleAccesAspect {

    @Around("execution(* model.Expedition.expedier(..))"
            + " || execution(* model.Expedition.confirmerLivraison(..))")
    public Object verifierAcces(ProceedingJoinPoint joinPoint) throws Throwable {
        if (!UtilisateurCourant.estAgent()) {
            throw new SecurityException(
                    "Accès refusé : seul un AGENT peut effectuer cette opération");
        }
        return joinPoint.proceed();
    }
}
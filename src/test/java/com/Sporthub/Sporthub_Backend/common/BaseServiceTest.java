package com.Sporthub.Sporthub_Backend.common;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * Classe de base pour les tests de services qui utilisent SecurityContextHolder.
 *
 * WHY : Les services récupèrent l'utilisateur connecté via SecurityContextHolder.getContext().
 * Dans les tests unitaires, il n'y a pas de contexte Spring, donc on doit injecter
 * manuellement un SecurityContext simulé. Cette méthode était dupliquée dans 5 classes
 * de test — on la centralise ici pour respecter le principe DRY.
 */
public abstract class BaseServiceTest {

    /**
     * Simule un utilisateur connecté avec l'email donné dans le SecurityContext.
     * À appeler dans les tests où le service appelle authentication.getName().
     */
    protected void mockSecurityContext(String email) {
        Authentication auth = mock(Authentication.class);
        SecurityContext ctx = mock(SecurityContext.class);
        when(auth.getName()).thenReturn(email);
        when(ctx.getAuthentication()).thenReturn(auth);
        SecurityContextHolder.setContext(ctx);
    }
}

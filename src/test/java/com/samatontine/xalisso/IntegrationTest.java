package com.samatontine.xalisso;

import com.samatontine.xalisso.config.AsyncSyncConfiguration;
import com.samatontine.xalisso.config.DatabaseTestcontainer;
import com.samatontine.xalisso.config.JacksonConfiguration;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.context.ImportTestcontainers;

/**
 * Base composite annotation for integration tests.
 */
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
@SpringBootTest(
    classes = {
        XalissoApp.class,
        JacksonConfiguration.class,
        AsyncSyncConfiguration.class,
        com.samatontine.xalisso.config.JacksonHibernateConfiguration.class,
    }
)
@ImportTestcontainers(DatabaseTestcontainer.class)
public @interface IntegrationTest {}

package io.github.xoage.steamtracker;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;

/** Полный контекст Spring с Postgres и Redis в Testcontainers.*/
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
@SpringBootTest(properties = {"steam.scheduler.enabled=false", "steam.telegram.enabled=false"})
@Import(TestcontainersConfiguration.class)
public @interface IntegrationTest {
}
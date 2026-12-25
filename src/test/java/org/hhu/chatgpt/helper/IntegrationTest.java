package org.hhu.chatgpt.helper;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.transaction.annotation.Transactional;

/** Startet die ganze Anwendung gegen eine PostgreSQL-Datenbank im Container (Docker nötig). */
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
@SpringBootTest(properties = {"CLIENT_ID=test", "CLIENT_SECRET=test"})
@AutoConfigureMockMvc
@Import(PostgresContainerConfig.class)
@Transactional
public @interface IntegrationTest {
}

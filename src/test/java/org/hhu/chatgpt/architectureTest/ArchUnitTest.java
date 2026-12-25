package org.hhu.chatgpt.architectureTest;

import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.lang.ArchRule;
import org.hhu.chatgpt.ChatGptApplication;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;
import static com.tngtech.archunit.library.Architectures.onionArchitecture;

@AnalyzeClasses(packagesOf = ChatGptApplication.class, importOptions = ImportOption.DoNotIncludeTests.class)
public class ArchUnitTest {

    // Abhängigkeiten zeigen nur von außen nach innen, Adapter kennen sich nicht gegenseitig.
    // withOptionalLayers(true), weil es keine eigene Schicht für Domain Services gibt.
    @ArchTest
    static final ArchRule onion = onionArchitecture().withOptionalLayers(true)
            .domainModels("..domain.model..")
            .applicationServices("..application.applicationservice..")
            .adapter("web", "..web..")
            .adapter("persistence", "..persistence..")
            .adapter("config", "..config..");

    // onionArchitecture() prüft nur eigene Klassen, daher wird die Framework-Freiheit separat geprüft.
    @ArchTest
    static final ArchRule domaeneIstFrameworkfrei = classes()
            .that().resideInAPackage("..domain..")
            .should().onlyDependOnClassesThat().resideInAnyPackage("java..", "..domain..");

    // Von Spring kennt die Anwendungsschicht nur @Service.
    @ArchTest
    static final ArchRule anwendungsschichtKenntKeineTechnik = classes()
            .that().resideInAPackage("..application..")
            .should().onlyDependOnClassesThat().resideInAnyPackage(
                    "java..", "..domain..", "..application..", "org.springframework.stereotype..");

    @ArchTest
    static final ArchRule webGreiftNichtDirektAufRepositoriesZu = noClasses()
            .that().resideInAPackage("..web..")
            .should().dependOnClassesThat().resideInAPackage("..repository..");
}

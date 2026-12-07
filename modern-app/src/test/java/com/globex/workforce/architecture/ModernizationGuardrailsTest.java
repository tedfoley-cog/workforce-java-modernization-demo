package com.globex.workforce.architecture;

import com.tngtech.archunit.core.domain.JavaClass;
import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.lang.ArchCondition;
import com.tngtech.archunit.lang.ArchRule;
import com.tngtech.archunit.lang.ConditionEvents;
import com.tngtech.archunit.lang.SimpleConditionEvent;
import org.springframework.boot.context.properties.ConfigurationProperties;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;
import static com.tngtech.archunit.library.GeneralCodingRules.NO_CLASSES_SHOULD_USE_FIELD_INJECTION;

/** Locks in the modernization so legacy idioms cannot creep back in. */
@AnalyzeClasses(packages = "com.globex.workforce", importOptions = ImportOption.DoNotIncludeTests.class)
class ModernizationGuardrailsTest {

    @ArchTest
    static final ArchRule noJavaxNamespace = noClasses().should().dependOnClassesThat()
            .resideInAnyPackage("javax.persistence..", "javax.validation..", "javax.servlet..")
            .because("Spring Boot 3 runs on Jakarta EE 10");

    @ArchTest
    static final ArchRule noLegacyDateTime = noClasses().should().dependOnClassesThat()
            .haveFullyQualifiedName(java.util.Date.class.getName())
            .orShould().dependOnClassesThat().haveFullyQualifiedName(java.util.Calendar.class.getName())
            .orShould().dependOnClassesThat().haveFullyQualifiedName(java.text.SimpleDateFormat.class.getName())
            .because("java.time replaces mutable, non-thread-safe Date/Calendar/SimpleDateFormat");

    @ArchTest
    static final ArchRule constructorInjectionOnly = NO_CLASSES_SHOULD_USE_FIELD_INJECTION;

    @ArchTest
    static final ArchRule controllersDoNotTouchRepositories = noClasses().that().resideInAPackage("..controller..")
            .should().dependOnClassesThat().resideInAPackage("..repository..")
            .because("controllers go through the service layer");

    @ArchTest
    static final ArchRule controllersDoNotExposeEntities = noClasses().that().resideInAPackage("..controller..")
            .should().dependOnClassesThat().resideInAPackage("..model..")
            .because("the HTTP contract is defined by DTO records, not JPA entities");

    @ArchTest
    static final ArchRule dtosAreRecords = classes().that().resideInAPackage("..dto..").and().areTopLevelClasses()
            .should(beRecords());

    @ArchTest
    static final ArchRule configurationIsTypedRecords = classes().that().areAnnotatedWith(ConfigurationProperties.class)
            .should(beRecords());

    private static ArchCondition<JavaClass> beRecords() {
        return new ArchCondition<>("be records") {
            @Override
            public void check(JavaClass item, ConditionEvents events) {
                boolean record = item.reflect().isRecord();
                events.add(new SimpleConditionEvent(item, record, item.getName() + (record ? " is" : " is not") + " a record"));
            }
        };
    }
}

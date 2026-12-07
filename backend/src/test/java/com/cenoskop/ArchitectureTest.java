package com.cenoskop;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;
import static com.tngtech.archunit.library.dependencies.SlicesRuleDefinition.slices;

import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.lang.ArchRule;

/**
 * Architecture rules (docs/plan.md, step 12). Dependencies go modules -> core -> shared, never back.
 *
 * <p>This is a unit test (*Test): ArchUnit only reads compiled classes, so it needs no Spring and no Docker.
 *
 * <p>How it works: {@code @AnalyzeClasses} tells ArchUnit which classes to load. Every {@code @ArchTest} field is
 * one rule, written as a sentence: "no classes that reside in X should depend on classes that reside in Y".
 */
@AnalyzeClasses(packages = "com.cenoskop")
class ArchitectureTest {

    /** First example: shared is the lowest layer, so it may not know about core or modules. */
    @ArchTest
    static final ArchRule shared_does_not_depend_on_core_or_modules = noClasses()
            .that()
            .resideInAPackage("com.cenoskop.shared..")
            .should()
            .dependOnClassesThat()
            .resideInAnyPackage("com.cenoskop.core..", "com.cenoskop.modules..")
            // The packages are still empty. Without this, ArchUnit fails because the rule matched no classes.
            // Remove it once the packages contain real classes.
            .allowEmptyShould(true);

    // TODO (Ivo): rule 2 - core must not depend on modules.
    @ArchTest
    static final ArchRule core_must_not_depend_on_modules = noClasses()
            .that()
            .resideInAPackage("com.cenoskop.core..")
            .should()
            .dependOnClassesThat()
            .resideInAnyPackage("com.cenoskop.modules..")
            // The packages are still empty. Without this, ArchUnit fails because the rule matched no classes.
            // Remove it once the packages contain real classes.
            .allowEmptyShould(true);

    // TODO (Ivo): rule 3 - modules must not depend on other modules' internals (later: only through the Facade).

    /**
     * Each module is one "slice" (catalog, receipts, ...). Slices must not depend on each other. Classes inside the
     * same module may use each other freely. Temporary: later, modules will be allowed to use each other through
     * their Facade.
     */
    @ArchTest
    static final ArchRule modules_do_not_depend_on_each_other = slices().matching("com.cenoskop.modules.(*)..")
            .should()
            .notDependOnEachOther()
            .allowEmptyShould(true);
}

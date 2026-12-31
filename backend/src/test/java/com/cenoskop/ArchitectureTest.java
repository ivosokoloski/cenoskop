package com.cenoskop;

import static com.tngtech.archunit.base.DescribedPredicate.alwaysTrue;
import static com.tngtech.archunit.core.domain.properties.HasName.Predicates.nameMatching;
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
            .resideInAnyPackage("com.cenoskop.core..", "com.cenoskop.modules..");

    @ArchTest
    static final ArchRule core_must_not_depend_on_modules = noClasses()
            .that()
            .resideInAPackage("com.cenoskop.core..")
            .should()
            .dependOnClassesThat()
            .resideInAnyPackage("com.cenoskop.modules..");

    /**
     * Each module is one "slice" (catalog, receipts, ...). A module may use another one only through its Facade, and
     * the records declared inside the Facade. Classes inside the same module may use each other freely.
     */
    @ArchTest
    static final ArchRule modules_use_each_other_only_through_a_facade = slices().matching("com.cenoskop.modules.(*)..")
            .should()
            .notDependOnEachOther()
            .ignoreDependency(alwaysTrue(), nameMatching(".*Facade(\\$.*)?"));

    /** Without this, two modules could use each other's Facade and could never be understood separately. */
    @ArchTest
    static final ArchRule modules_have_no_cycles =
            slices().matching("com.cenoskop.modules.(*)..").should().beFreeOfCycles();
}

package ch.vaudoise;

import com.tngtech.archunit.base.DescribedPredicate;
import com.tngtech.archunit.core.domain.JavaClass;
import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.lang.ArchRule;
import com.tngtech.archunit.library.dependencies.SlicesRuleDefinition;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import static com.tngtech.archunit.lang.conditions.ArchConditions.beAnnotatedWith;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.*;


class ArchUnitTest {

    public static final String PACKAGE_BASE = "ch.vaudoise";
    private static final String NOM_DOMAIN = "..domain..";
    private static final String NOM_CONTROLLER = "..controller..";
    private static final String NOM_GATEWAY = "..gateway..";
    private static final String NOM_OPENAPI = "..openapi..";

    @Test
    void domain_ne_doit_pas_avoir_de_dependances_vers_controller_gateway_openapi() {
        JavaClasses classesImportees = new ClassFileImporter().importPackages(PACKAGE_BASE);
        ArchRule regle = noClasses().that()
                .resideInAPackage(NOM_DOMAIN)
                .should()
                .dependOnClassesThat()
                .resideInAnyPackage(NOM_CONTROLLER, NOM_GATEWAY, NOM_OPENAPI);
        regle.check(classesImportees);
    }

    @Test
    void un_domain_ne_doit_pas_avoir_de_dependances_vers_un_autre() {
        JavaClasses classesImportees = new ClassFileImporter().importPackages("ch.vaudoise.domain");

        SlicesRuleDefinition.slices()
                .matching("ch.vaudoise.domain.(*)..")
                .should()
                .notDependOnEachOther()
                .check(classesImportees);
    }

    @Test
    void pas_d_injection_avec_annotations_dans_l_application() {
        JavaClasses classesImportees = new ClassFileImporter()
                .withImportOption(ImportOption.Predefined.DO_NOT_INCLUDE_TESTS)
                .importPackages(PACKAGE_BASE)
                .that(new DescribedPredicate<>("Suppression des classes générées pour l'Openapi") {
                    @Override
                    public boolean test(JavaClass javaClass) {
                        return !javaClass.getFullName().startsWith(PACKAGE_BASE + ".openapi");
                    }
                });

        noFields()
                .should(beAnnotatedWith(Autowired.class))
                .check(classesImportees);

        noConstructors()
                .should(beAnnotatedWith(Autowired.class))
                .check(classesImportees);

        noMethods()
                .should(beAnnotatedWith(Autowired.class))
                .check(classesImportees);
    }
}

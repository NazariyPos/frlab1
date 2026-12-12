package sumdu.edu.ua.arch;

import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import org.junit.jupiter.api.Test;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes;

public class ControllerLocationTest {

    @Test
    void controllersShouldResideOnlyInWeb() {
        JavaClasses imported = new ClassFileImporter().importPackages("sumdu.edu.ua");

        classes()
                .that().haveSimpleNameEndingWith("Controller") // <-- було "Servlet"
                .should().resideInAPackage("..web..")
                .check(imported);
    }
}
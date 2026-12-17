package io.github.trysac.hex_orders_agent.tests.architecture;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;

import com.tngtech.archunit.core.domain.JavaClass;
import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.lang.ArchCondition;
import com.tngtech.archunit.lang.ArchRule;
import com.tngtech.archunit.lang.ConditionEvents;
import com.tngtech.archunit.lang.SimpleConditionEvent;
import org.springframework.ai.tool.annotation.Tool;

/**
 * Layer rules of the hexagonal architecture; they run in every CI gate.
 *
 * <p>The rules mirror the rule set of u1327-archunit-hexagonal-ddd-rules: the domain is free of
 * frameworks, dependencies point inward, ports are interfaces and tool classes never import
 * adapters or repositories.
 */
@AnalyzeClasses(packages = "io.github.trysac.hex_orders_agent")
class HexagonalArchitectureTest {

  private static final String DOMAIN = "io.github.trysac.hex_orders_agent.domain..";
  private static final String APPLICATION = "io.github.trysac.hex_orders_agent.application..";
  private static final String ADAPTERS = "io.github.trysac.hex_orders_agent.adapters..";
  private static final String BOOTSTRAP = "io.github.trysac.hex_orders_agent.bootstrap..";

  @ArchTest
  static final ArchRule domainIsFrameworkFree =
      noClasses()
          .that()
          .resideInAPackage(DOMAIN)
          .should()
          .dependOnClassesThat()
          .resideInAnyPackage("org.springframework..", APPLICATION, ADAPTERS, BOOTSTRAP);

  @ArchTest
  static final ArchRule applicationPointsInward =
      classes()
          .that()
          .resideInAPackage(APPLICATION)
          .should()
          .onlyDependOnClassesThat()
          .resideInAnyPackage(DOMAIN, APPLICATION, "java..");

  @ArchTest
  static final ArchRule adaptersAreNeverCalledByDomainOrApplication =
      noClasses()
          .that()
          .resideInAnyPackage(DOMAIN, APPLICATION)
          .should()
          .dependOnClassesThat()
          .resideInAnyPackage(ADAPTERS, BOOTSTRAP);

  @ArchTest
  static final ArchRule portsAreInterfaces =
      classes()
          .that()
          .resideInAnyPackage(
              "io.github.trysac.hex_orders_agent.domain.repository..",
              "io.github.trysac.hex_orders_agent.application.port..")
          .should(onlyTopLevelClassesAreInterfaces());

  @ArchTest
  static final ArchRule toolsNeverImportAdaptersOrRepositories =
      noClasses().should(notImportAdaptersOrRepositoriesWhenDeclaringAToolMethod());

  private static ArchCondition<JavaClass>
      notImportAdaptersOrRepositoriesWhenDeclaringAToolMethod() {
    return new ArchCondition<JavaClass>("not import adapters or repositories") {
      @Override
      public void check(JavaClass clazz, ConditionEvents events) {
        if (clazz.getMethods().stream().noneMatch(m -> m.isAnnotatedWith(Tool.class))) {
          return;
        }
        clazz.getDirectDependenciesFromSelf().stream()
            .filter(
                dependency ->
                    dependency
                            .getTargetClass()
                            .getPackageName()
                            .startsWith("io.github.trysac.hex_orders_agent.adapters.persistence")
                        || dependency
                            .getTargetClass()
                            .getPackageName()
                            .startsWith("io.github.trysac.hex_orders_agent.domain.repository"))
            .forEach(
                dependency ->
                    events.add(
                        SimpleConditionEvent.violated(
                            clazz,
                            clazz.getDescription()
                                + " declares a @Tool method but imports "
                                + dependency.getTargetClass().getName())));
      }
    };
  }

  private static ArchCondition<JavaClass> onlyTopLevelClassesAreInterfaces() {
    return new ArchCondition<>("be interfaces unless they are nested value types") {
      @Override
      public void check(JavaClass clazz, ConditionEvents events) {
        if (!clazz.isInterface() && clazz.getEnclosingClass().isEmpty()) {
          events.add(
              SimpleConditionEvent.violated(
                  clazz, clazz.getDescription() + " is not an interface"));
        }
      }
    };
  }
}

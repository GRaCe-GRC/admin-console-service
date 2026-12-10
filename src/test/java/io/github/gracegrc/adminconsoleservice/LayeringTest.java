package io.github.gracegrc.adminconsoleservice;

import static com.tngtech.archunit.base.DescribedPredicate.alwaysTrue;
import static com.tngtech.archunit.core.domain.JavaClass.Predicates.resideInAPackage;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;
import static com.tngtech.archunit.library.dependencies.SlicesRuleDefinition.slices;

import com.tngtech.archunit.core.domain.Dependency;
import com.tngtech.archunit.core.domain.JavaClass;
import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.lang.ArchCondition;
import com.tngtech.archunit.lang.ArchRule;
import com.tngtech.archunit.lang.ConditionEvents;
import com.tngtech.archunit.lang.SimpleConditionEvent;

@AnalyzeClasses(packages = "io.github.gracegrc.adminconsoleservice",
		importOptions = ImportOption.DoNotIncludeTests.class)
class LayeringTest {

	private static final String BASE = "io.github.gracegrc.adminconsoleservice";

	@ArchTest
	static final ArchRule serviceClassesDoNotUseTheDomain = noClasses().that()
		.resideInAPackage(BASE + ".service..")
		.should()
		.dependOnClassesThat()
		.resideInAPackage(BASE + ".domain..");

	@ArchTest
	static final ArchRule serviceAreasDoNotUseEachOther = slices().matching(BASE + ".service.(*)..")
		.should()
		.notDependOnEachOther()
		.ignoreDependency(alwaysTrue(), resideInAPackage(BASE + ".service.model.."));

	@ArchTest
	static final ArchRule serviceClassesDoNotUseOtherServiceClasses = classes().that()
		.resideInAPackage(BASE + ".service..")
		.and()
		.resideOutsideOfPackage(BASE + ".service.model..")
		.should(onlyUseTheirOwnInterfacesInTheServicePackage());

	@ArchTest
	static final ArchRule controllersOnlyCallDomainServices = noClasses().that()
		.resideInAPackage(BASE + ".domain.controller..")
		.should()
		.dependOnClassesThat()
		.resideInAPackage(BASE + ".service..");

	private static ArchCondition<JavaClass> onlyUseTheirOwnInterfacesInTheServicePackage() {
		return new ArchCondition<>("only use their own interfaces and service models in the service package") {

			@Override
			public void check(JavaClass javaClass, ConditionEvents events) {
				for (Dependency dependency : javaClass.getDirectDependenciesFromSelf()) {
					JavaClass target = dependency.getTargetClass();
					boolean otherServiceClass = target.getPackageName().startsWith(BASE + ".service.")
							&& !target.getPackageName().startsWith(BASE + ".service.model")
							&& !target.equals(javaClass) && !javaClass.getAllRawInterfaces().contains(target);
					if (otherServiceClass) {
						events.add(SimpleConditionEvent.violated(dependency, dependency.getDescription()));
					}
				}
			}

		};
	}

}

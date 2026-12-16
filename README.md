# Workshop Registration - EX3 (Spring Evolution)

The workshop registration system, built by the Spring container (Spring Framework 6, core only - no Spring Boot).
The objects of the system are no longer created with `new` and wired by hand: they are beans that the container
creates and connects through their constructors.

**Bonuses implemented:**
- **8.1 Override a setting from the command line** - see [Overriding a setting](#overriding-a-setting-bonus-81).
- **8.2 Know when the container closes** - the repository logs what the system held when the container closes (`@PreDestroy`).
- **8.3 CSV import** - `importStudentDataFromFile` with commons-csv (done in EX2); the application takes its students from a CSV file.

Earlier exercises are kept in the history under the tags `EX1-Vanilla` and `EX2-Maven-Evolution`.

## Setup: installing the API jars and the tester into the local repository

The API jars (`model-2.0.jar`, `logic-2.0.jar`) and the tester (`workshop-tester-3.0.jar`) are not on Maven Central,
so they have to be installed into the local repository (`.m2`) once on every computer the project is built on.
The jars are in the `lib` folder. Run these commands from the root folder of the project:

```
mvn install:install-file -Dfile=lib/model-2.0.jar -DgroupId=patmal.workshops -DartifactId=model -Dversion=2.0 -Dpackaging=jar -DgeneratePom=true
mvn install:install-file -Dfile=lib/logic-2.0.jar -DgroupId=patmal.workshops -DartifactId=logic -Dversion=2.0 -Dpackaging=jar -DgeneratePom=true
mvn install:install-file -Dfile=lib/workshop-tester-3.0.jar -DgroupId=patmal.workshops -DartifactId=workshop-tester -Dversion=3.0 -Dpackaging=jar -DgeneratePom=true
```

(In PowerShell, put every `-D...` argument in quotes, for example `"-Dfile=lib/model-2.0.jar"`.)

`-DgeneratePom=true` matters: every jar holds a `pom.xml` of its own (under `META-INF/maven`) whose parent,
`patmal.workshops:workshops-aggregator:1.0-SNAPSHOT`, does not exist anywhere. Without the flag Maven installs
that pom, and every build that depends on the jar fails with
`Could not find artifact patmal.workshops:workshops-aggregator:pom:1.0-SNAPSHOT`.
With the flag Maven writes a new minimal pom with only the coordinates above.

## Project structure

```
root                  pom: aggregator of core and app, top parent
|-- core              pom: aggregator of model-impl and logic-impl, their parent (its parent is root)
|   |-- model-impl    jar: implementation of the model interfaces (plain objects, not beans)
|   `-- logic-impl    jar: the system - facade, managers, repository, Spring configuration, the bridge
`-- app               jar: the runnable application, builds the uber jar (depends on logic-impl)
```

All the versions (Java, the API jars, the tester, the libraries, the plugins, our own modules) are declared once
in the root `pom.xml`: as properties, in `dependencyManagement` and in `pluginManagement`.
The child poms list their dependencies and plugins without a version.

## Layers inside logic-impl

```
WorkshopSystemImpl (facade)          @Component - only delegates, no rules and no data
        |
   managers                          @Component - the rules: validation, the limits, building the model objects
        |                            InstructorManager, WorkshopManager, StudentManager, TeamManager,
        |                            ExportManager (JSON), ImportManager (CSV)
   WorkshopRepository (interface)    the only place that stores and finds data, and hands out the workshop and team ids
   InMemoryWorkshopRepository        @Repository - the data lives in maps
```

The managers depend on the `WorkshopRepository` interface only, so the in-memory implementation can be replaced
(by a database) without changing them.

| Package | Content |
|---|---|
| `patmal.workshops.student.impl` | `WorkshopSystemFactory` - the bridge |
| `...logic` | `WorkshopSystemImpl` - the facade |
| `...logic.config` | `WorkshopConfig` - the Spring configuration |
| `...logic.manager` | the managers and `InputValidator` |
| `...logic.repository` | `WorkshopRepository`, `InMemoryWorkshopRepository` |
| `...logic.json` | small classes shaped exactly like the exported JSON trees (no object points back to an ancestor) |

Unknown ids are not treated as errors: `getX(id)` returns `null` and `getStudentsOfX(id)` returns an empty list.

## Spring

- **Configuration:** `WorkshopConfig` is a `@Configuration` class. `@ComponentScan("patmal.workshops.student.impl.logic")`
  finds the facade, the managers and the repository; `@PropertySource("classpath:application.properties")` loads the settings.
- **Injection:** every bean receives what it needs through its constructor, marked `@Autowired`. Nothing creates a bean with `new`.
  The model classes (`StudentImpl`, `TeamImpl`, ...) are plain objects created by the managers, not beans.
- **The application** (`app/Main`) starts the container itself (`AnnotationConfigApplicationContext` in try-with-resources,
  so it is closed at the end) and takes the `WorkshopSystem` bean from it.
- **The bridge** `patmal.workshops.student.impl.WorkshopSystemFactory.create()` is for code that knows nothing about Spring,
  like the tester: every call starts a new container and returns its `WorkshopSystem` bean, so every system is new,
  empty and independent. Nothing is kept in a static field.
- The log of the application shows the beans being created (the Spring bean factory logs at debug level)
  and the settings that were read.

## Settings

The limits of the system are kept in `core/logic-impl/src/main/resources/application.properties`:

```
team.min-students=1
team.max-students=3
instructor.max-students=5
```

`TeamManager` receives them with `@Value`; the numbers are not written anywhere in the code.
A `@PostConstruct` method checks that they make sense (for example, a minimum larger than the maximum), and when they do not,
the container fails to start.

The rules checked in `createTeam`: a team has between `team.min-students` and `team.max-students` students; the students of
one instructor, counted over all their workshops, are at most `instructor.max-students`; and a team can register only to a
workshop that already has an instructor.

## Overriding a setting (bonus 8.1)

```
java -Dteam.max-students=2 -jar app/target/workshop-cli.jar
```

The demo team Alpha has 3 students, so with this setting it is rejected (`The team Alpha was not created: A team can have
at most 2 students, not 3`), without changing any file.

Why it works: `@Value` does not read the properties file directly. It asks the container's `Environment`, which is a list of
property sources searched in order. The JVM system properties (`-D...`) are one of the default sources of the environment,
and they are searched before the sources added with `@PropertySource`. So when the same key is in both places,
the value given on the command line wins. Note that `-D` must come before `-jar`, otherwise it is passed to `main` as a
program argument and not to the JVM.

## Libraries and plugins

| Library / plugin | Version | Module | Scope | Used for |
|---|---|---|---|---|
| Spring Framework (`spring-context`) | 6.2.19 | logic-impl, app | compile | the container, the annotations |
| jakarta.annotation-api | 2.1.1 | logic-impl | compile | `@PostConstruct`, `@PreDestroy` |
| Log4j 2 (`log4j-api`) | 2.26.1 | logic-impl | compile | logging in the code |
| Log4j 2 (`log4j-core`) | 2.26.1 | app | runtime | the logging implementation; configured by `app/src/main/resources/log4j2.xml` |
| commons-validator | 1.11.0 | logic-impl | compile | e-mail validation (`commons-logging` is excluded: Spring's `spring-jcl` provides the same classes) |
| Gson | 2.15.0 | logic-impl | compile | JSON export |
| commons-csv | 1.14.1 | logic-impl | compile | CSV import |
| workshop-tester | 3.0 | app | test | run by the build; never packed into the uber jar |
| maven-assembly-plugin | 3.8.0 | app | - | builds `workshop-cli.jar` (`jar-with-dependencies`) in the `package` phase |
| exec-maven-plugin | 3.7.0 | app | - | runs the tester in the `verify` phase |

Spring and Log4j are imported into `dependencyManagement` as BOMs (`spring-framework-bom`, `log4j-bom`),
so one property controls the versions of all the artifacts of each family.

## Build

From the root folder:

```
mvn clean install
```

The build compiles all the modules in the right order, creates the uber jar `app/target/workshop-cli.jar`, and in the
`verify` phase runs the tester (through the bridge) against the implementation. The build fails if the tester finds a problem -
for example when `team.max-students` is changed to 4.

## Running the application

```
java -jar app/target/workshop-cli.jar
java -jar app/target/workshop-cli.jar app/src/main/resources/students.csv
```

The application starts the container, creates instructors, workshops and teams, takes the students from the CSV file given as
an argument (without an argument it uses the `students.csv` inside the jar), writes `instructors.json`, `students.json` and
`teams.json` into the current folder, and closes the container. At the end the repository logs what the system held.

## Running the tester by hand

```
java -cp "lib/workshop-tester-3.0.jar;app/target/workshop-cli.jar" patmal.workshops.main.Main
```

(On Linux / macOS use `:` instead of `;`.)

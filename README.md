# Fish Care: Aquarium Management System
 
Final project (Spring Boot, OOP, JDBC, Thymeleaf).
 
**Author:** Dariia Ulukmatova, group COMSE25-A
**GitHub repository:** https://github.com/cloudd-tch/fish-care-system
 
## 1. Domain description
 
Fish Care is a web application for managing aquariums and the fish that live in them.
There are two roles:
 
- **Owner (Customer UI)** owns aquariums. The owner creates and deletes aquariums, assigns aquarists to them,
  looks at the list of aquarists and receives notifications about the work that was done.
- **Aquarist (Admin Panel)** takes care of the aquariums assigned to him. The aquarist feeds the fish,
  cleans the aquarium, changes the water and checks it for eggs and fry. Every operation creates a notification for the owner.
 
Both roles can add, edit and delete fish in the aquariums they have access to.
 
The system knows the needs of each fish species (allowed length and weight, salinity, predator or peaceful,
feeding interval, life span, spawning interval) and checks them when the user works with the data.
Every fish is drawn as a small pixel picture, and its color is chosen by the user when the fish is created.
The color of the water in the aquarium picture depends on how clean the aquarium is.
 
### Business rules
 
- A fish must fit its species: length, weight and age (not older than the maximum age of the species) are checked.
- The number of fish is limited by the size of the aquarium (SMALL, MEDIUM, LARGE).
- A fish can live only in water with suitable salinity; the same check is done when the water is changed.
- Predators and peaceful fish cannot share one aquarium.
- Feeding is possible only when the fish are hungry (the feeding interval depends on the species in the aquarium).
  Feeding increases the pollution; cleaning and changing the water decrease it.
- An aquarium can be checked for eggs and fry only if it has a mature male and female of the same species.
- Only the owner of an aquarium can delete it and assign aquarists; an aquarist can work only with the aquariums assigned to him.
- The owner gets a notification after every operation of the aquarist. A scheduled task (every 5 minutes) also creates
  reminders about hungry fish and possible eggs; the same reminder is not repeated until it is read or 6 hours have passed.
 
## 2. Technologies
 
- Java, Spring Boot (Web, JDBC, Thymeleaf), Maven
- H2 database (in memory) with `JdbcTemplate`
- HTML, CSS (Thymeleaf templates, pixel fish drawn as SVG)
 
## 3. Architecture
 
The project is divided into layers; dependencies are injected through constructors (IoC / DI).
 
![Project structure](docs/project-structure.png)
 
| Package / folder | Content |
|---|---|
| `model` | domain classes: abstract `User` with `Owner` and `Aquarist`, `Aquarium`, `Fish`, `Notification`; enums `Species`, `Size`, `Sex`, `Role` |
| `repository` | interfaces (`FishRepository`, `AquariumRepository`, `UserRepository`, `NotificationRepository`) and their `JdbcTemplate` implementations |
| `service` | business logic and validation: `UserService`, `AquariumService`, `FishService`, `NotificationService` |
| `controller` | web layer: `AuthController`, `OwnerController`, `AquaristController`, `FishController` |
| `exception` | custom exceptions (`NotFoundException`, `BusinessRuleException`, `ForbiddenActionException`) and `GlobalExceptionHandler` |
| `config` | login check for protected pages (`AuthInterceptor`, `WebConfig`) |
| `resources` | `application.properties`, `schema.sql`, `data.sql`, `templates` (Thymeleaf pages), `static` (css and pixel fish pictures) |
 
OOP used in the project: encapsulation (private fields, validation in setters, the list of fish is changed only through the
aquarium), inheritance and polymorphism (abstract `User` with `Owner` and `Aquarist`, abstract `getRole()`),
interfaces for the persistence layer, enums with data (`Species`), `equals` / `hashCode` / `toString`,
`Comparable` (`Aquarium`).
 
### Database
 
| Table | Description |
|---|---|
| `users` | owners and aquarists (column `role`) |
| `aquarium` | aquariums, each belongs to one owner (1:N) |
| `fish` | fish, each lives in one aquarium (1:N) |
| `aquarium_aquarist` | aquarists assigned to aquariums (N:M) |
| `notification` | notifications for owners (1:N) |
 
## 4. How to build and run
 
Requirements: JDK (the version from `pom.xml`) and Maven (or use the included Maven wrapper).
 
```bash
mvn spring-boot:run
```
 
or, without installed Maven:
 
```bash
./mvnw spring-boot:run        # Windows: mvnw.cmd spring-boot:run
```
 
Open http://localhost:8080 in the browser. The database is created in memory at every start:
tables from `schema.sql`, test data from `data.sql`.
 
H2 console: http://localhost:8080/h2-console (JDBC URL from `spring.datasource.url` in `application.properties`, user `testFish`, empty password).
 
### Test accounts
 
| Role | Username | Password |
|---|---|---|
| Owner | `owner` | `1234` |
| Aquarist | `alex` | `1234` |
| Aquarist | `maria` | `1234` |
 
New accounts can be created on the registration page.
 
### Demo scenario
 
1. Log in as `owner`, open an aquarium, assign an aquarist (or create a new aquarium).
2. Log out, log in as `alex`, open the aquarium and feed the fish / clean it / change the water.
3. Log in as `owner` again and open *Notifications*: the work of the aquarist is there.
 
## 5. Endpoints
 
All pages except login and registration need a logged-in user (session). Owner pages are available only to owners,
aquarist pages only to aquarists.
 
### Authentication
 
| Method | URL | Description |
|---|---|---|
| GET | `/` | redirect to the home page of the current role |
| GET, POST | `/login` | login form / login |
| GET, POST | `/register` | registration form / registration |
| POST | `/logout` | logout |
 
### Owner (Customer UI)
 
| Method | URL | Description |
|---|---|---|
| GET | `/owner` | my aquariums (home page) |
| GET | `/owner/aquariums/new` | form for a new aquarium |
| POST | `/owner/aquariums/save` | create an aquarium |
| GET | `/owner/aquariums/{id}` | aquarium page: fish, assigned aquarists |
| POST | `/owner/aquariums/{id}/assign` | assign an aquarist |
| POST | `/owner/aquariums/{id}/unassign` | unassign an aquarist |
| POST | `/owner/aquariums/{id}/delete` | delete the aquarium |
| GET | `/owner/aquarists` | list of all aquarists |
| GET | `/owner/notifications` | notifications |
| POST | `/owner/notifications/read/{id}` | mark a notification as read |
| POST | `/owner/notifications/read-all` | mark all notifications as read |
 
### Aquarist (Admin Panel)
 
| Method | URL | Description |
|---|---|---|
| GET | `/aquarist` | aquariums assigned to me (home page) |
| GET | `/aquarist/aquariums/{id}` | aquarium page with operations |
| POST | `/aquarist/aquariums/{id}/feed` | feed the fish |
| POST | `/aquarist/aquariums/{id}/clean` | clean the aquarium |
| POST | `/aquarist/aquariums/{id}/change-water` | change the water (new salinity) |
| POST | `/aquarist/aquariums/{id}/check-spawn` | mark the aquarium as checked for eggs and fry |
 
### Fish (owner and aquarist)
 
| Method | URL | Description |
|---|---|---|
| GET | `/fish/new?aquariumId={id}` | form for a new fish |
| POST | `/fish/save` | add a fish to the aquarium |
| GET | `/fish/edit/{id}` | edit form |
| POST | `/fish/update/{id}` | update the fish |
| POST | `/fish/delete/{id}` | delete the fish |
 
## 6. Simplifications
 
- Passwords are stored as plain text (educational project); hashing can be added in `UserService`.
- Login is implemented with `HttpSession` and an interceptor, without Spring Security.
- The H2 database is in memory: data created while the application works disappears after a restart.
 

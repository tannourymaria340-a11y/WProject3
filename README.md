# WorkShop1 Project (Maven)

JavaFX desktop application: Login -> Home -> Employee / Clients management pages.

## Run in VS Code
1. Install "Extension Pack for Java" (Microsoft).
2. File > Open Folder > select this folder (the one that contains `pom.xml`).
3. Wait until the bottom bar shows "Java: Ready" (Maven downloads JavaFX the first time).
4. Open `src/main/java/application/Launcher.java` and click Run above `main`.

Or in a terminal (needs Maven installed): `mvn javafx:run`

## Structure
- `src/main/java/application/` - Main, Launcher
- `src/main/java/application/controller/` - Login, Home, Employee, Clients controllers
- `src/main/java/application/models/` - Employee, Client and their stores
- `src/main/resources/resources/` - FXML pages and images

Clients and Employee data is stored in memory in the *Store classes. When the database is added, only the stores change.
Products and Orders pages are not built yet; the Home buttons show a "not available yet" message.

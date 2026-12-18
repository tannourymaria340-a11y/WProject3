# WorkShop1 Project (Maven)

JavaFX desktop application: Login -> Home -> Employee / Clients / Products management pages.

## Run in VS Code
1. Install "Extension Pack for Java" (Microsoft).
2. File > Open Folder > select this folder (the one that contains `pom.xml`).
3. Wait until the bottom bar shows "Java: Ready" (Maven downloads JavaFX the first time).
4. Open `src/main/java/application/Launcher.java` and click Run above `main`.

Or in a terminal (needs Maven installed): `mvn javafx:run`

## Structure
- `src/main/java/application/` - Main, Launcher
- `src/main/java/application/controller/` - Login, Home, Employee, Clients, Products controllers
- `src/main/java/application/models/` - Employee, Client, Product and their stores
- `src/main/resources/resources/` - FXML pages and images
- `database/products.sql` - creates the MySQL `categories` and `products` tables and a `low_stock_products` view (with sample data)

Clients and Employee data is stored in memory in the *Store classes. When the database is added, only the stores change.
Products are stored in MySQL: run `database/products.sql` once before opening the Products page.
The Products page has a category drop-down (from the `categories` table), unit radio buttons (Piece/Box/Pack),
an "Available for sale" checkbox, live filters, sortable columns, low-stock highlighting and a stock-value summary.
The Orders page is not built yet; its Home button shows a "not available yet" message.

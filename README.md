# Recola Utility Manager

An offline-first Android app that helps landlords manage rental properties, tenants and utility bills in one place. Built with Kotlin and Jetpack Compose as a university team project.

The aim was to reflect how a landlord really keeps track of properties, shared bills, payment deadlines and tenants, without relying on a constant internet connection.

## What it does

- Keeps properties, tenants and utility bills in one place.
- Splits shared bills between tenants.
- Tracks payment deadlines and overdue bills.
- Stores everything on the device, so it works offline.

## Architecture

The app follows the MVVM (Model, View, ViewModel) pattern.

| Layer | Choice |
|---|---|
| UI | Jetpack Compose |
| State and business logic | ViewModels |
| Local database | Room (SQLite), the single source of truth |
| Async work | Kotlin Coroutines and Flow |

The structure leaves room for later additions such as cloud sync or authentication without major refactoring.

## Run the app

1. Clone the repository:
   ```bash
   git clone https://github.com/sudeepsureshh/recola-utility-manager.git
   ```
2. Open the project in Android Studio.
3. Let Gradle sync.
4. Run the app.

### Before the first run

1. Set the initial version of the database to 1 in `app/src/main/java/com/example/recolautilitymanager/AppDatabase.kt`. The version must be increased each time an entity changes.
2. Add a sample landlord to the `landlords` table using the App Inspection tool in Android Studio:
   ```sql
   INSERT INTO landlords (name, email, phoneNumber, address)
   VALUES ('Jake Paul', 'jake.paul@example.com', 1234567890, '123 Maple Street, Springfield');
   ```

### Note

Images attached in the app should be smaller than 50 KB, because they are stored in the Room (SQLite) database.

## Authors

1. Rohan Singamsetty
2. Sudeep Suresh
3. Yuefei Tian
4. Longzhi Qui
5. Zixi Li
6. Zizhuo Liang

## License

This project was developed for academic purposes as part of a university module. It is not intended for commercial use.

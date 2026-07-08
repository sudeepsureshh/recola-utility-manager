Recola Utility Manager

Recola Utility Manager is an Android application built to help landlords manage rental properties, tenants, and utility bills in one place.
The app was designed as part of a university project with a strong focus on clean architecture, offline usability, and real-world practicality.

The goal of this project was not just to build an app that works, but to design something that reflects how a landlord would realistically keep track of properties, shared bills, payment deadlines, and tenants — all without relying on a constant internet connection.


Project Overview :

1. Managing multiple rental properties often involves tracking tenants, utility bills, payment deadlines, and shared costs. Recola Utility Manager simplifies this process by providing a centralised property management solution with intelligent bill splitting, overdue tracking, and offline data storage.

2. The application is built using modern Android development practices and follows a clean MVVM architecture to ensure scalability and maintainability.

Architecture Overview:

1. This project follows the MVVM (Model–View–ViewModel) architecture pattern, which keeps the codebase clean and maintainable.

2. Room (SQLite) is used as the local database and acts as the single source of truth.

3. ViewModels handle business logic and state management.

4. Jetpack Compose is used for building modern, reactive UI screens.

5. Kotlin Coroutines & Flow are used for asynchronous operations.

6. The app was structured to make future improvements (such as cloud sync or authentication) possible without major refactoring.



How to Run the App:

1. Clone the repository
git clone https://github.com/your-username/recola-utility-manager.git

2. Open the project in Android Studio

3. Let Gradle sync

4. Run the app

Prerequisites:

1. The inital version of the AppDatabase needs to be set to 1, this file is located in the below path
java/com/example/recolautilitymanager/AppDatabase.kt line number 35
as it is a new database setup for the user it needs to be updated each and everytime when the entity changes.

2. Add a sample landlord into the landlord entity in the room database, this can be done using the app inspection tool, you can use the below query to perfom this action. 
INSERT INTO landlords (name, email, phoneNumber, address) VALUES('Jake Paul', 'jake.paul@example.com', 1234567890, '123 Maple Street, Springfield');

To be Noted:

1. Images attached in the application should be less than 50kb, this is due to the room database using SQLite as it cannot handle of pictures of larger data size.

Authors
1. Rohan Singamsetty
2. Sudeep Suresh
3. Yuefei Tian
4. Longzhi Qui
5. Zixi Li
6. Zizhuo Liang


License

This project was developed for academic purposes as part of a university module.
It is not intended for commercial use.




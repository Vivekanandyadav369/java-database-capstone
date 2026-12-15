# Smart Clinic Application Architecture

## Section 1: Architecture Summary

The Smart Clinic application is developed using Spring Boot and follows a three-tier architecture, which consists of the Presentation Layer, Application Layer, and Data Layer. The application uses both MVC controllers and REST controllers to handle user requests. Thymeleaf is used to display the Admin and Doctor dashboards, while REST APIs are used to handle requests for the other modules.

The application works with two databases, MySQL and MongoDB. MySQL is used to store information about patients, doctors, appointments, and admins, whereas MongoDB is used to store prescription details. The controllers receive requests and pass them to the service layer, where the main business logic is handled. The service layer then communicates with the appropriate repositories to perform database operations. JPA is used to interact with MySQL, while Spring Data MongoDB is used to work with MongoDB. This separation keeps the application organized and makes it easier to maintain.

## Section 2: Numbered Flow of Data and Control

1. **User Interaction:** The process starts when a user accesses the application and performs an action, such as opening the Admin Dashboard, Doctor Dashboard, or Appointment module.

2. **Request Handling:** The request is received by the appropriate MVC controller or REST controller. MVC controllers handle requests for the Admin and Doctor dashboards, while REST controllers handle requests for the other modules.

3. **Controller to Service Layer:** After receiving the request, the controller calls the required method in the service layer to process the user's action.

4. **Business Logic:** The service layer handles the business logic and decides which data needs to be retrieved, saved, or updated.

5. **Repository Interaction:** The service layer communicates with the appropriate repository to perform the required database operation. It uses JPA repositories for MySQL and Spring Data MongoDB repositories for MongoDB.

6. **Database Operation:** The repository interacts with the respective database. MySQL handles patient, doctor, appointment, and admin information, while MongoDB stores prescription details.

7. **Response to User:** Once the database operation is completed, the result is returned through the repository and service layers to the controller. The controller then sends the response back to the user, either as a Thymeleaf page or a REST API response.

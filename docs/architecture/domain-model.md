# Class Diagram

```mermaid

classDiagram
    class User {
        -long id
        -String username
        -String passwordHash
        -UserRole role
        -boolean active
    }

    class Customer {
        <<abstract>>
        -long id
        -long userId
        -String name
        -String email
        -String phone
        -String address
        +getCustomerType() CustomerType
    }

    class Individual {
        +getCustomerType() CustomerType
    }

    class Company {
        +getCustomerType() CustomerType
    }

    class Classroom {
        -long id
        -String name
        -int capacity
        -Set~Equipment~ equipment
        -boolean isAccessible
        -boolean active
    }

    class Booking {
        -long id
        -long classroomId
        -long customerId
        -long createdBy
        -LocalDateTime startTime
        -LocalDateTime endTime
        -String comments
        -BookingStatus status
    }

    class Equipment {
        <<enumeration>>
        PROJECTOR
        WHITEBOARD
        COMPUTER
        MICROPHONE
        SPEAKERS
        VIDEO_CONFERENCING
    }

    class BookingStatus {
        <<enumeration>>
        CONFIRMED
        CANCELLED
    }

    class UserRole {
        <<enumeration>>
        SUPER_ADMIN
        ADMIN
        CUSTOMER
    }

    class CustomerType {
        <<enumeration>>
        COMPANY
        INDIVIDUAL
    }

    Customer <|-- Individual
    Customer <|-- Company

    User "1" <-- "0..1" Customer : account
    Customer "1" <-- "0..*" Booking : makes
    Classroom "1" <-- "0..*" Booking : reserved in
    User "1" <-- "0..*" Booking : created by

    Classroom "0..*" --> "0..*" Equipment : equipped with
    Booking --> BookingStatus : has status
    User --> UserRole : has role
    Customer --> CustomerType : has type

```
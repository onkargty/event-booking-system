# Database ER Diagram

```mermaid
erDiagram
    USERS ||--o{ BOOKINGS : makes
    EVENTS ||--o{ BOOKINGS : has
    EVENT_CATEGORIES ||--o{ EVENTS : contains

    USERS {
        bigint id PK
        varchar name
        varchar email UK
        varchar password
        varchar role
    }
    EVENT_CATEGORIES {
        bigint id PK
        varchar name UK
    }
    EVENTS {
        bigint id PK
        varchar name
        varchar description
        varchar venue
        datetime event_date
        int capacity
        int available_tickets
        decimal ticket_price
        varchar image_url
        boolean active
        bigint category_id FK
    }
    BOOKINGS {
        bigint id PK
        varchar booking_reference UK
        bigint user_id FK
        bigint event_id FK
        int ticket_quantity
        decimal total_amount
        varchar status
        datetime booking_time
    }
```

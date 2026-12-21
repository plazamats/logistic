# LOGISTIQ — Database Entity-Relationship Diagram

```mermaid
erDiagram
    ORGANISATIONS ||--o{ USERS : employs
    ROLES ||--o{ USERS : assigns
    ROLES ||--o{ ROLE_PERMISSIONS : grants
    PERMISSIONS ||--o{ ROLE_PERMISSIONS : included_in
    USERS ||--o{ REFRESH_TOKENS : owns

    ORGANISATIONS ||--o{ VEHICLES : owns
    ORGANISATIONS ||--o{ DRIVERS : employs
    ORGANISATIONS ||--o{ SHIPMENTS : manages
    ORGANISATIONS ||--o{ ROUTES : saves
    ORGANISATIONS ||--o{ DISPATCH_ASSIGNMENTS : schedules
    ORGANISATIONS ||--o{ MAINTENANCE_RECORDS : tracks
    ORGANISATIONS ||--o{ EXPENSES : records
    ORGANISATIONS ||--o{ NOTIFICATIONS : receives
    ORGANISATIONS ||--o{ AUDIT_LOGS : logs

    ROUTES ||--o{ ROUTE_STOPS : contains
    SHIPMENTS ||--o{ SHIPMENT_STATUS_HISTORY : tracks
    SHIPMENTS ||--o{ DELIVERY_PROOFS : confirms
    SHIPMENTS ||--o{ DISPATCH_ASSIGNMENTS : allocated_via
    DRIVERS ||--o{ DISPATCH_ASSIGNMENTS : assigned_to
    VEHICLES ||--o{ DISPATCH_ASSIGNMENTS : assigned_to
    VEHICLES ||--o{ VEHICLE_LOCATIONS : emits
    VEHICLES ||--o{ MAINTENANCE_RECORDS : serviced_in
    VEHICLES ||--o{ FUEL_RECORDS : refuelled_in
    VEHICLES ||--o{ EXPENSES : incurs
```

# Reservation Skeleton Project

This is a practice-ready Spring Boot skeleton for the **concurrency-safe inventory reservation** assignment.

## Included
- Domain entities
- DTOs
- Service interface
- Repository interfaces with TODO methods
- Controller class stub
- Exception classes
- Mapper utility stub
- Global exception handler skeleton
- H2 configuration
- Basic package structure

## Intentionally left incomplete
- Controller endpoint implementation
- Service business logic
- Repository locking query implementation
- Exception handling details
- Integration test logic

## Suggested practice order
1. Implement `InventoryRepository.findBySkuForUpdate(...)`
2. Implement `ReservationServiceImpl.reserve(...)`
3. Implement `ReservationController.reserve(...)`
4. Complete `GlobalExceptionHandler`
5. Add concurrency integration test

## Target endpoint
`POST /api/reservations/reserve`

## Sample request
```json
{
  "sku": "ABC",
  "quantity": 1,
  "customerId": 123
}
```

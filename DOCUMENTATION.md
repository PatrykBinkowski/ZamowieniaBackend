# API Documentation

This document describes the entities, endpoints, and request/response objects for the ZamowieniaBackend application.

## Table of Contents
1. [Entities](#entities)
2. [Endpoints](#endpoints)
   - [Auth Controller](#auth-controller)
   - [Client Controller](#client-controller)
   - [OrderItem Controller](#orderitem-controller)
   - [OrderRecord Controller](#orderrecord-controller)
   - [Product Controller](#product-controller)
   - [Report Controller](#report-controller)
   - [User Controller](#user-controller)
3. [Objects & DTOs](#objects--dtos)
   - [Requests](#requests)
   - [DTOs & Summaries](#dtos--summaries)
4. [Enums](#enums)

---

## Entities

### Client
- `id`: Long
- `companyName`: String
- `email`: String
- `phone`: String
- `street`: String
- `buildingNumber`: String
- `city`: String
- `zipCode`: String
- `nip`: String

### OrderItem
- `id`: Long
- `quantity`: Double
- `price`: Double
- `product`: Product
- `orderRecord`: OrderRecord

### OrderRecord
- `id`: Long
- `orderDate`: Date
- `deliveryDate`: Date
- `status`: OrderStatus
- `orderItemList`: List<OrderItem>
- `client`: Client

### Product
- `id`: Long
- `name`: String
- `quantity`: Double
- `purchasePrice`: Double
- `salePrice`: Double

### User
- `id`: Long
- `username`: String
- `password`: String
- `temporaryPassword`: boolean
- `role`: Role

---

## Endpoints

### Auth Controller
Base path: `/api/auth`

| Method | Endpoint | Request Body | Response | Description |
|--------|----------|--------------|----------|-------------|
| POST | `/signin` | `LoginRequest` | JWT Response (Map) | Authenticate user and return token. |
| POST | `/signup` | `SignupRequest` | Message Response (Map) | Register a new user (Admin only). |

### Client Controller
Base path: `/api/clients`

| Method | Endpoint | Request Body | Response | Description |
|--------|----------|--------------|----------|-------------|
| GET | `/` | - | `List<Client>` | Get all clients. |
| GET | `/{id}` | - | `Client` | Get client by ID. |
| POST | `/` | `Client` | `Client` | Create new client. |
| PUT | `/{id}` | `Client` | `Client` | Update existing client. |
| DELETE | `/{id}` | - | - | Delete client. |
| GET | `/summary` | - | `List<ClientSummary>` | Get summaries of all clients. |
| GET | `/{clientId}/orders` | - | `ClientOrdersDTO` | Get client details with their orders. |

### OrderItem Controller
Base path: `/api/orderItems`

| Method | Endpoint | Request Body | Response | Description |
|--------|----------|--------------|----------|-------------|
| GET | `/` | - | `List<OrderItem>` | Get all order items. |
| GET | `/summary` | - | `List<OrderItemSummary>` | Get summaries of all order items. |
| GET | `/orderRecord/{orderRecordId}` | - | `List<OrderItem>` | Get items for a specific order. |

### OrderRecord Controller
Base path: `/api/orderRecords`

| Method | Endpoint | Request Body | Response | Description |
|--------|----------|--------------|----------|-------------|
| GET | `/` | - | `List<OrderRecordDto>` | Get all orders. |
| GET | `/{id}` | - | `OrderRecordDto` | Get order by ID. |
| POST | `/` | `UpsertOrderRecordRequest` | `OrderRecord` | Create new order. |
| PUT | `/{id}` | `UpsertOrderRecordRequest` | `OrderRecord` | Update existing order. |
| DELETE | `/{id}` | - | - | Delete order. |
| PATCH | `/{id}/status` | `OrderStatus` (String) | `OrderRecord` | Change order status. |
| GET | `/summary` | - | `List<OrderRecordSummary>` | Get summaries of all orders. |

### Product Controller
Base path: `/api/products`

| Method | Endpoint | Request Body | Response | Description |
|--------|----------|--------------|----------|-------------|
| GET | `/` | - | `List<Product>` | Get all products. |
| GET | `/{id}` | - | `Product` | Get product by ID. |
| POST | `/` | `Product` | `Product` | Create new product. |
| PUT | `/{id}` | `Product` | `Product` | Update existing product. |
| DELETE | `/{id}` | - | - | Delete product. |
| GET | `/sales/summary` | - | `List<ProductSalesSummary>` | Get product sales summaries. |
| GET | `/daily-sales/{productId}` | - | `List<ProductDailySalesSummary>` | Get daily sales for a product. |

### Report Controller
Base path: `/api/reports`

| Method | Endpoint | Request Body | Response | Description |
|--------|----------|--------------|----------|-------------|
| GET | `/summary` | Params: `startDate`, `endDate` | `ReportSummaryDTO` | Get report summary for a date range. |
| GET | `/dashboard` | Params: `startDate`, `endDate` | `ReportDashboardDTO` | Get dashboard report data. |
| GET | `/daily-sales` | Params: `startDate`, `endDate` | `List<DailySalesReportDTO>` | Get sales by day. |
| GET | `/daily-profit` | Params: `startDate`, `endDate` | `List<DailyProfitReportDTO>` | Get profit by day. |
| GET | `/product-profit` | Params: `startDate`, `endDate` | `List<ProductProfitSummary>` | Get profit by product. |

### User Controller
Base path: `/api/users`

| Method | Endpoint | Request Body | Response | Description |
|--------|----------|--------------|----------|-------------|
| GET | `/` | - | `List<User>` | Get all users. |
| GET | `/me` | - | `User` | Get current authenticated user info. |
| POST | `/change-password` | `ChangePasswordRequest` | Message Response (Map) | Change user password. |
| DELETE | `/{id}` | - | - | Delete user. |

---

## Objects & DTOs

### Requests

#### LoginRequest
- `username`: String
- `password`: String

#### SignupRequest
- `username`: String
- `password`: String
- `role`: Role

#### ChangePasswordRequest
- `username`: String
- `oldPassword`: String
- `newPassword`: String
- `confirmPassword`: String

#### UpsertOrderRecordRequest
- `deliveryDate`: Date (sql)
- `clientId`: Long
- `orderItemList`: List<UpsertOrderItemRequest>

#### UpsertOrderItemRequest
- `orderItemId`: Long (Optional)
- `productId`: Long
- `quantity`: Double
- `price`: Double

### DTOs & Summaries

#### OrderRecordDto
- `id`: Long
- `orderDate`: Date (sql)
- `deliveryDate`: Date (sql)
- `status`: OrderStatus
- `orderItemList`: List<OrderItem>
- `clientId`: Long
- `clientName`: String

#### ClientOrdersDTO
- `client`: Client
- `orders`: List<OrderRecord>

#### ClientSummary (Interface)
- `id`: Long
- `companyName`: String
- `email`: String
- `phone`: String
- `street`: String
- `buildingNumber`: String
- `city`: String
- `zipCode`: String
- `nip`: String

#### OrderItemSummary (Record)
- `id`: long
- `orderRecordId`: long
- `productId`: long
- `quantity`: double
- `price`: double

#### OrderRecordSummary (Record)
- `id`: Long
- `clientId`: Long
- `orderDate`: Date
- `deliveryDate`: Date
- `status`: OrderStatus

#### ProductSalesSummary (Record)
- `id`: Long
- `name`: String
- `soldQuantitySum`: Double
- `salePriceSum`: Double
- `purchasePriceSum`: Double

#### ProductDailySalesSummary (Record)
- `date`: Date (sql)
- `quantity`: Double
- `price`: Double

#### ReportSummaryDTO
- `dateFrom`: Date
- `dateTo`: Date
- `totalSales`: BigDecimal
- `totalProfit`: BigDecimal
- `orderCount`: int

#### ReportDashboardDTO
- `dateFrom`: Date
- `dateTo`: Date
- `totalSales`: BigDecimal
- `totalProfit`: BigDecimal
- `orderCount`: int
- `salesByDay`: List<DailySalesReportDTO>
- `mostProfitableProducts`: List<ProductProfitReportDTO>

#### DailySalesReportDTO
- `date`: LocalDate
- `sales`: BigDecimal
- `orderCount`: int

#### DailyProfitReportDTO
- `date`: LocalDate
- `profit`: BigDecimal

#### ProductProfitReportDTO
- `productId`: int
- `productName`: String
- `quantitySold`: int
- `revenue`: BigDecimal
- `cost`: BigDecimal
- `profit`: BigDecimal

#### ProductProfitSummary (Record)
- `productId`: Long
- `productName`: String
- `quantitySold`: Double
- `revenue`: Double
- `cost`: Double
- `profit`: Double

---

## Enums

### OrderStatus
- `OPEN`
- `CONFIRMED`
- `DELIVERED`
- `CANCELLED`

### Role
- `ROLE_TRADER`
- `ROLE_ACCOUNTANT`
- `ROLE_WAREHOUSEMAN`
- `ROLE_ADMIN`

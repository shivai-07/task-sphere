# Task Sphere Documentation

## Objective

Task Sphere is a task management backend built to support a frontend application where users can:

- create an account
- log in with JWT-based authentication
- manage their personal tasks
- view their profile
- optionally access admin-only user data when logged in as an admin

The project is organized as microservices behind an API gateway so the frontend can call a single base URL.

## Core Functionalities

- User registration
- User login
- JWT-based session handling
- Fetch current logged-in user profile
- Create tasks
- View all tasks for the logged-in user
- View a single task by id
- Update a task
- Update only task status
- Delete a task
- Admin-only user endpoint

## High-Level Architecture

### Modules

- `api-gateway`
  Routes frontend requests to the correct service.
- `users-service`
  Handles authentication, user profile, and admin-only user endpoint.
- `task-service`
  Handles task CRUD for the authenticated user.
- `common-utility`
  Shared JWT, security, audit, and error response code.

### Local Ports

- Gateway: `http://localhost:8080`
- User service: `http://localhost:8081`
- Task service: `http://localhost:8082`

For frontend development, use the gateway base URL:

```text
http://localhost:8080
```

## Authentication Flow

1. Frontend calls `POST /auth/register` or `POST /auth/login`.
2. Backend returns a JWT token in the response body.
3. Frontend stores the token securely.
4. Frontend sends the token on protected requests:

```http
Authorization: Bearer <jwt-token>
```

5. Gateway forwards the request to the target service.
6. Protected endpoints identify the user from the token.

## User Roles

- `USER`
- `ADMIN`

Most frontend users will be `USER`.

## Task Status Values

- `IN_PROGRESS`
- `COMPLETED`
- `CANCELLED`
- `ON_HOLD`

These values should be used exactly as-is in the frontend.

## API Base URL

All frontend API requests should go through:

```text
http://localhost:8080
```

## Endpoints

### 1. Register User

**Endpoint**

```http
POST /auth/register
```

**Auth Required**

`No`

**Request Body**

```json
{
  "name": "John Doe",
  "email": "john@example.com",
  "password": "password123"
}
```

**Validation Rules**

- `name`: required, 2 to 100 characters
- `email`: required, must be valid
- `password`: required, minimum 8 characters

**Success Response**

Status: `201 Created`

```json
{
  "token": "jwt-token",
  "tokenType": "Bearer",
  "email": "john@example.com",
  "role": "USER",
  "message": "User registered successfully"
}
```

**Frontend Use**

- register form
- auto-login after signup

### 2. Login User

**Endpoint**

```http
POST /auth/login
```

**Auth Required**

`No`

**Request Body**

```json
{
  "email": "john@example.com",
  "password": "password123"
}
```

**Success Response**

Status: `200 OK`

```json
{
  "token": "jwt-token",
  "tokenType": "Bearer",
  "email": "john@example.com",
  "role": "USER",
  "message": "Login successful"
}
```

**Frontend Use**

- login screen
- save token
- redirect to dashboard after login

### 3. Get Current User Profile

**Endpoint**

```http
GET /api/users/me
```

**Auth Required**

`Yes`

**Headers**

```http
Authorization: Bearer <jwt-token>
```

**Success Response**

Status: `200 OK`

```json
{
  "id": 1,
  "username": "John Doe",
  "email": "john@example.com",
  "role": "USER",
  "message": "User profile loaded successful."
}
```

**Frontend Use**

- profile page
- top navbar user info
- role-aware UI rendering

### 4. Get Admin Panel User Info

**Endpoint**

```http
GET /api/users/admin/all
```

**Auth Required**

`Yes`

**Role Required**

`ADMIN`

**Success Response**

Status: `200 OK`

```json
{
  "id": 1,
  "username": "Admin User",
  "email": "admin@example.com",
  "role": "ADMIN",
  "message": "Welcome to Admin Panel"
}
```

**Frontend Use**

- admin-only dashboard section

### 5. Create Task

**Endpoint**

```http
POST /api/tasks
```

**Auth Required**

`Yes`

**Headers**

```http
Authorization: Bearer <jwt-token>
```

**Request Body**

```json
{
  "title": "Prepare sprint board",
  "description": "Create tasks for next sprint",
  "status": "IN_PROGRESS",
  "startDate": "2026-04-09",
  "endDate": "2026-04-12"
}
```

**Notes**

- `assignedUserId` is set by backend from JWT
- `status` defaults to `IN_PROGRESS` if not provided

**Success Response**

Status: `200 OK`

```json
{
  "id": 1,
  "title": "Prepare sprint board",
  "description": "Create tasks for next sprint",
  "status": "IN_PROGRESS",
  "startDate": "2026-04-09",
  "endDate": "2026-04-12",
  "assignedUserId": 1,
  "createdAt": "2026-04-09T21:30:00",
  "updatedAt": "2026-04-09T21:30:00"
}
```

**Frontend Use**

- create task modal
- new task form

### 6. Get All Tasks for Current User

**Endpoint**

```http
GET /api/tasks
```

**Auth Required**

`Yes`

**Success Response**

Status: `200 OK`

```json
[
  {
    "id": 1,
    "title": "Prepare sprint board",
    "description": "Create tasks for next sprint",
    "status": "IN_PROGRESS",
    "startDate": "2026-04-09",
    "endDate": "2026-04-12",
    "assignedUserId": 1,
    "createdAt": "2026-04-09T21:30:00",
    "updatedAt": "2026-04-09T21:30:00"
  }
]
```

**Frontend Use**

- dashboard task list
- kanban board
- calendar view
- task table

### 7. Get Task By Id

**Endpoint**

```http
GET /api/tasks/{id}
```

**Auth Required**

`Yes`

**Success Response**

Status: `200 OK`

```json
{
  "id": 1,
  "title": "Prepare sprint board",
  "description": "Create tasks for next sprint",
  "status": "IN_PROGRESS",
  "startDate": "2026-04-09",
  "endDate": "2026-04-12",
  "assignedUserId": 1,
  "createdAt": "2026-04-09T21:30:00",
  "updatedAt": "2026-04-09T21:30:00"
}
```

**Frontend Use**

- task details panel
- edit task screen

### 8. Update Task

**Endpoint**

```http
PUT /api/tasks/{id}
```

**Auth Required**

`Yes`

**Request Body**

```json
{
  "title": "Prepare sprint board updated",
  "description": "Updated description",
  "status": "ON_HOLD",
  "startDate": "2026-04-09",
  "endDate": "2026-04-15"
}
```

**Success Response**

Status: `200 OK`

Returns the updated task object.

**Frontend Use**

- edit task form

### 9. Update Only Task Status

**Endpoint**

```http
PATCH /api/tasks/{id}/status?status=COMPLETED
```

**Auth Required**

`Yes`

**Success Response**

Status: `200 OK`

Returns the updated task object.

**Frontend Use**

- quick status change from list
- drag and drop board status update

### 10. Delete Task

**Endpoint**

```http
DELETE /api/tasks/{id}
```

**Auth Required**

`Yes`

**Success Response**

Status: `204 No Content`

**Frontend Use**

- delete button
- remove task from local UI state after success

## Common Error Responses

### Validation Error

Status: `400 Bad Request`

```json
{
  "timestamp": "2026-04-09T21:00:00",
  "status": 400,
  "error": "Bad Request",
  "message": "Validation failed. Check the 'fieldErrors' for details.",
  "fieldErrors": {
    "email": "Provide a valid email address",
    "password": "Password must be at least 8 characters"
  }
}
```

### Unauthorized

Status: `401 Unauthorized`

```json
{
  "timestamp": "2026-04-09T21:00:00",
  "status": 401,
  "error": "Unauthorized",
  "message": "Invalid email or password."
}
```

### Forbidden

Status: `403 Forbidden`

```json
{
  "timestamp": "2026-04-09T21:00:00",
  "status": 403,
  "error": "Forbidden",
  "message": "You don't have permission to access this resource."
}
```

### Not Found

Status: `404 Not Found`

```json
{
  "timestamp": "2026-04-09T21:00:00",
  "status": 404,
  "error": "Not Found",
  "message": "Task not found or access denied"
}
```

### Conflict

Status: `409 Conflict`

```json
{
  "timestamp": "2026-04-09T21:00:00",
  "status": 409,
  "error": "Conflict",
  "message": "Task already exists for given title and date range"
}
```

## Frontend Data Models

### Auth Response

```ts
type AuthResponse = {
  token: string;
  tokenType: "Bearer";
  email: string;
  role: "USER" | "ADMIN";
  message: string;
};
```

### User Profile

```ts
type UserProfile = {
  id: number;
  username: string;
  email: string;
  role: "USER" | "ADMIN";
  message: string;
};
```

### Task

```ts
type TaskStatus = "IN_PROGRESS" | "COMPLETED" | "CANCELLED" | "ON_HOLD";

type Task = {
  id: number;
  title: string;
  description: string | null;
  status: TaskStatus;
  startDate: string | null;
  endDate: string | null;
  assignedUserId: number;
  createdAt: string;
  updatedAt: string;
};
```

### Create Task Payload

```ts
type CreateTaskPayload = {
  title: string;
  description?: string;
  status?: TaskStatus;
  startDate?: string;
  endDate?: string;
};
```

## Recommended Frontend Pages

- Login page
- Registration page
- Dashboard page
- Task list page
- Task details drawer or modal
- Create task modal
- Edit task page or modal
- User profile page
- Optional admin page

## Suggested Frontend User Flows

### Public Flow

- open app
- register or login
- receive token
- redirect to dashboard

### Authenticated User Flow

- load current user via `/api/users/me`
- load tasks via `/api/tasks`
- create, edit, update status, delete tasks

### Admin Flow

- login as admin
- show admin-only navigation
- call `/api/users/admin/all`

## Frontend Integration Notes

- Use gateway URL only, not service ports directly.
- Attach JWT to every protected request.
- On `401`, clear auth state and redirect to login.
- On `403`, show permission error UI.
- On `400`, map `fieldErrors` to form validation messages.
- On `204`, remove deleted item from UI without expecting response body.
- For task status dropdowns, use fixed enum values from backend.
- For date inputs, use `YYYY-MM-DD`.

## Swagger / API Exploration

These are useful during frontend development:

- User service Swagger:
  `http://localhost:8081/swagger-ui.html`
- Task service Swagger:
  `http://localhost:8082/swagger-ui.html`

## Current Backend Constraints Important for Frontend

- Tasks are always user-scoped. A user can only read and modify their own tasks.
- Duplicate tasks are rejected if the same user creates the same title with the same date range.
- `startDate` cannot be after `endDate`.
- Protected routes require `Authorization: Bearer <token>`.
- The admin endpoint requires an `ADMIN` token.

## Recommended Frontend Environment Variable

```env
VITE_API_BASE_URL=http://localhost:8080
```

or

```env
NEXT_PUBLIC_API_BASE_URL=http://localhost:8080
```

## Source References

- Gateway routes: [api-gateway/src/main/java/com/shashank/example/tasksphere/apigateway/config/GatewayRoutesConfig.java](/C:/Users/Shashank%20Mundaye/IdeaProjects/FSD/task-sphere/api-gateway/src/main/java/com/shashank/example/tasksphere/apigateway/config/GatewayRoutesConfig.java)
- Auth controller: [users-service/src/main/java/com/shashank/example/tasksphere/usersservice/controller/AuthController.java](/C:/Users/Shashank%20Mundaye/IdeaProjects/FSD/task-sphere/users-service/src/main/java/com/shashank/example/tasksphere/usersservice/controller/AuthController.java)
- User controller: [users-service/src/main/java/com/shashank/example/tasksphere/usersservice/controller/UserController.java](/C:/Users/Shashank%20Mundaye/IdeaProjects/FSD/task-sphere/users-service/src/main/java/com/shashank/example/tasksphere/usersservice/controller/UserController.java)
- Task controller: [task-service/src/main/java/com/shashank/example/tasksphere/taskservice/controller/TaskController.java](/C:/Users/Shashank%20Mundaye/IdeaProjects/FSD/task-sphere/task-service/src/main/java/com/shashank/example/tasksphere/taskservice/controller/TaskController.java)
- Task entity: [task-service/src/main/java/com/shashank/example/tasksphere/taskservice/entity/Task.java](/C:/Users/Shashank%20Mundaye/IdeaProjects/FSD/task-sphere/task-service/src/main/java/com/shashank/example/tasksphere/taskservice/entity/Task.java)

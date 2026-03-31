# GC²B Backend

Spring Boot backend for the Global Campus Commute Buddy platform.
Provides REST APIs and WebSocket support for activities, travel planning, chat, notifications, and user management.

**Deployed at:** `https://thankful-wave-0c40bab03.1.azurestaticapps.net/`

---

## Documentation

| Document | Description |
|----------|-------------|
| [Deployment Guide](https://drive.google.com/file/d/1DL5-mdtfu38jn55xJeatL2QRBxmtQknZ/view?usp=sharing) | How to deploy the application to Azure |
| [Organization Onboarding Guide](https://drive.google.com/file/d/1A-wkB_Ad-dEd8WMN9BDEbf-71gcW8bi2/view?usp=sharing) | How to enable GC2B for your organization's Azure Entra users |

---

## Tech Stack

- **Java 21 + Spring Boot 4**
- **Spring Security** — Azure Entra External ID (CIAM) OAuth2
- **Spring WebSocket** — STOMP broker for real-time chat
- **Spring Modulith** — modular monolith architecture
- **PostgreSQL** — Azure PostgreSQL
- **Azure Blob Storage** — profile pictures and activity images
- **Flyway** — database migrations
- **Azure Container Registry + Azure App Service** — CI/CD via GitLab

---

## Authentication

Authentication is handled via **Azure Entra External ID (CIAM)**.

- Provider: `https://gc2borg.ciamlogin.com/{tenant-id}`
- Flow: OAuth2 Authorization Code
- Scopes: `openid`, `profile`, `email`
- Redirect URI (prod): `https://gc2b-backend-gve6bmd6hsbmb8ck.northeurope-01.azurewebsites.net/login/oauth2/code/azure`

New users are provisioned automatically on first login via the OAuth2 success handler.
Users requiring approval must complete registration via `POST /api/auth/complete-registration`.

---

## Environment Variables

These must be set on the Azure App Service (or locally in `.env` for dev). 

| Variable                          | Description                                                  |
|-----------------------------------|--------------------------------------------------------------|
| `AZURE_CLIENT_ID`                 | Azure Entra app registration client ID                       |
| `AZURE_CLIENT_SECRET`             | Azure Entra app registration client secret                   |
| `AZURE_REDIRECT_URI`              | Azure URI for login redirecting                              |
| `AZURE_TENANT_ID`                 | Azure Entra tenant ID                                        |
| `DB_HOST`                         | Azure PostgreSQL server hostname                             |
| `DB_USERNAME`                     | Database username                                            |
| `DB_PASSWORD`                     | Database password                                            |
| `AZURE_STORAGE_CONNECTION_STRING` | Azure Blob Storage connection string                         |
| `AZURE_STORAGE_CONTAINER_NAME`    | Blob container name for images (default: `profile-pictures`) |
| `FRONTEND_URL`                    | Frontend origin URL — used for CORS and post-logout redirect |
| `WEBSITE_PORT`                    | Default port 8080                                            |

---

## Authorization

All `/api/**` endpoints require authentication. Public routes: `/`, `/actuator/health`.

Roles are assigned in Azure Entra External ID and mapped from the `roles` claim in the ID token.

| Role | Description                                                                                                                              |
|------|------------------------------------------------------------------------------------------------------------------------------------------|
| `student` | Default role. Access to own data, activities, travel plans, chat, and notifications.                                                     |
| `admin` | All student access plus `/api/admin/**` — can manage activities, view all users, approve/reject/ban/unban students. Admins cannot be banned. |
| `superadmin` | All admin access.                                                                                                                        |


---

## Testing

The project has unit tests and integration tests. They are not run in CI to keep the pipeline fast.

To run locally:

```bash
./gradlew test
```

---

## CI/CD

Pushes to `main` automatically:
1. Build a fat JAR via Gradle (`./gradlew clean bootJar`)
2. Build and push a Docker image to `gc2bregistry.azurecr.io`
3. Restart the Azure App Service (`gc2b-backend`)

---

## API Overview

Base URL: `https://gc2b-backend-gve6bmd6hsbmb8ck.northeurope-01.azurewebsites.net`

### Auth
| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/user` | Current authenticated user |
| POST | `/api/auth/complete-registration` | Complete new user registration |

### Activities
| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/activities` | All activities |
| GET | `/api/activities/{id}` | Activity by ID |
| GET | `/api/activities/my` | Activities created by current user |
| GET | `/api/activities/my-participated` | Activities current user joined |
| POST | `/api/activities` | Create activity |
| PUT | `/api/activities/{id}` | Update activity |
| POST | `/api/activities/{id}/image` | Upload activity image |
| POST | `/api/activities/{id}/reactivate` | Reactivate a closed activity |
| DELETE | `/api/activities/{id}` | Delete activity |

### Admin — Activities
| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/admin/activity` | All activities |
| GET | `/api/admin/activity/pending` | Pending approval |
| GET | `/api/admin/activity/completed` | Completed activities |
| POST | `/api/admin/activity/{id}/approve` | Approve activity |
| POST | `/api/admin/activity/{id}/reject` | Reject activity |

### Travel Plans
| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/travel-plans` | All travel plans |
| GET | `/api/travel-plans/{id}` | Travel plan by ID |
| GET | `/api/travel-plans/activity/{activityId}` | Travel plans for an activity |
| GET | `/api/travel-plans/my-joined` | Travel plans current user joined |
| POST | `/api/travel-plans` | Create travel plan |
| PUT | `/api/travel-plans/{id}` | Update travel plan |
| POST | `/api/travel-plans/{id}/join` | Join a travel plan |
| POST | `/api/travel-plans/{id}/leave` | Leave a travel plan |
| DELETE | `/api/travel-plans/{id}` | Delete travel plan |

### Chat
| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/chats` | My chats |
| GET | `/api/chats/admin` | All chats (admin) |
| GET | `/api/chats/{chatId}` | Chat by ID |
| GET | `/api/chats/by-travel-plan/{travelPlanId}` | Chat for a travel plan |
| GET | `/api/chats/{chatId}/messages` | Chat message history |
| POST | `/api/chats/{chatId}/leave` | Leave a chat |
| PATCH | `/api/chats/{chatId}/extend` | Extend chat deletion date |
| DELETE | `/api/chats/{chatId}/messages/{messageId}` | Delete a message |

WebSocket endpoint: `wss://gc2b-backend-gve6bmd6hsbmb8ck.northeurope-01.azurewebsites.net/ws` (SockJS)
- Subscribe: `/topic/chat/{chatId}`
- Publish: `/app/chat/{chatId}/send`

### Notifications
| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/notifications` | All notifications for current user |
| GET | `/api/notifications/unread-count` | Unread notification count |
| PUT | `/api/notifications/{id}/read` | Mark notification as read |
| PUT | `/api/notifications/read-all` | Mark all notifications as read |

### Users
| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/users/profile` | Current user profile |
| GET | `/api/users/profile/{id}` | User profile by ID |
| PUT | `/api/users/profile` | Update current user profile |
| POST | `/api/users/profile/picture` | Upload profile picture |

### Admin — Users
| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/admin/users` | All users |
| GET | `/api/admin/users/{id}` | User by ID |
| DELETE | `/api/admin/users/{id}` | Delete user |
| POST | `/api/admin/users/{id}/approve` | Approve user |
| POST | `/api/admin/users/{id}/reject` | Reject user |
| POST | `/api/admin/users/{id}/ban` | Ban user |
| POST | `/api/admin/users/{id}/unban` | Unban user |
| POST | `/api/admin/users/import` | Bulk import users |
| GET | `/api/admin/users/import/template` | Download import template |

---

## Database Migrations

Flyway migrations run automatically on startup (prod profile).

| Migration | Description |
|-----------|-------------|
| `V1__init_schema.sql` | Users, institutions, activities, travel plans, chat tables |
| `V2__add_coordinates.sql` | Adds `location_lat/lng` to activities, `departure_lat/lng` to travel plans |
| `V3__user_management.sql` | Seed test users |
| `V4__update_admin_users.sql` | Seed admin institution assignments |
| `V5__add_completed_activity_status.sql` | Adds `COMPLETED` to activity status constraint |
| `V6__add_profile_picture.sql` | Adds profile picture support to users |
| `V7__add_cost_sharing.sql` | Adds cost sharing fields to travel plans |
| `V8__add_custom_activity_type.sql` | Adds custom activity type support |
| `V9__add_activity_image.sql` | Adds image support to activities |
| `V10__add_chat_deletion_date.sql` | Adds scheduled deletion date to chats |
| `V11__create_notifications.sql` | Creates notifications table |

---

## Module Structure

```
be.kdg.gc2bbackend/
├── shared/             # CurrentUser, UserQueryService, domain records (open module)
├── usermanagement/     # User/Institution domain, OAuth2 provisioning, registration
├── activitymanagement/ # Activity domain, admin approval flow
├── travelcoordination/ # Travel plan domain, events
├── messaging/          # Chat domain, WebSocket, scheduled cleanup
├── notification/       # Notification domain
└── configuration/      # SecurityConfig, WebSocketConfig, OAuth2 handlers (FlywayConfig as a backup for manual Flyway enabeling)
```

---

## Health Check

```
GET https://gc2b-backend-gve6bmd6hsbmb8ck.northeurope-01.azurewebsites.net/actuator/health
```

# Team 7 Bandit Games Project

## Team Members: 
- Belmans Lucas
- Dobišová Viktória
- Ibrahim Wajhudin
- Nang Cherry Naw
- Ozen Deren

# Keycloak Setup

## 1. Open the Keycloak Admin Console
- Navigate to: **http://localhost:8181/**
- Click **Administration Console**
- Log in with:
    - **Username:** `admin`
    - **Password:** `admin`

---

## 2. Create the Realm
1. In the top-left realm selector, click **Add realm**.
2. Set **Realm name** to: `bandit-games-realm`
3. Click **Save**.

---

## 3. Enable Realm Login Options
Navigate to: **Realm Settings → Login**

Enable the following toggles:

- **User registration:** ON
- **Forgot Password:** ON
- **Remember Me:** ON

Click **Save**.

---

## 4. Create the Client
Navigate to: **Clients → Create client**

Fill in:

- **Client ID:** `banditgames-platform`
- **Client Protocol:** `openid-connect` (default)

Click **Save**.

---

## 5. Configure Client Access Settings
After saving, go to the **Settings** tab for the client.

### Access Settings Fields
Set these values:

| Field                                | Value                        |
|-------------------------------------|------------------------------|
| **Root URL**                        | *(leave blank)*              |
| **Home URL**                        | *(leave blank)*              |
| **Valid Redirect URIs**             | `http://localhost:5173/*`    |
| **Valid Post Logout Redirect URIs** | *(leave blank)*              |
| **Web Origins**                     | `+`                          |
| **Admin URL**                       | *(leave blank)*              |

> **Note:** Using `+` for Web Origins allows CORS for any origin in certain Keycloak UI modes.

---

## 6. Configure Login / Flow Settings
Still in the client **Settings** tab:

Ensure the following flow settings:

### Enabled
- **Standard Flow Enabled** = ON

### Disabled
- **Direct Access Grants Enabled** = OFF
- **Implicit Flow Enabled** = OFF
- **Service Accounts Enabled** = OFF
- **Authorization Enabled** = OFF

Click **Save**.

---

# Running the Application with Docker Compose

## Prerequisites

Before running the application, ensure you have:
- **Docker** installed
- **Docker Compose** installed
- **GitLab** project access
- **Ports available**: 3308, 5000, 5173, 5443, 5445, 5672, 8000, 8080, 8081, 8181, 15672, 3333

## Quick Start

### Step 1: Login to GitLab Container Registry

Before running docker-compose, authenticate with the GitLab Container Registry:

```bash
docker login registry.gitlab.com
```

Enter your GitLab username and password (or Personal Access Token) when prompted.

### Step 2: Navigate to the Infrastructure Directory

The `docker-compose.yaml` file is located in:

```bash
cd /path/to/integration5-team7-backend/infrastructure
```

### Step 3: Start All Services

Run the following command to start all services:

```bash
docker-compose up -d
```

This will start:
- **Frontend** (React/Vite) - `http://localhost:5173`
- **Backend** (Spring Boot) - `http://localhost:8081`
- **AI Components** (Python/Flask) - `http://localhost:8000` and `http://localhost:5000`
- **Keycloak** (Authentication) - `http://localhost:8181`
- **RabbitMQ** (Message Queue) - `http://localhost:15672` (Management UI)
- **PostgreSQL** (App Database) - `localhost:5445`
- **PostgreSQL** (Chess Database) - `localhost:5443`
- **MySQL** (Keycloak Database) - `localhost:3308`
- **Chess Game** (External) - `http://localhost:3333` and `http://localhost:8080`

### Step 4: Check Service Status

```bash
docker-compose ps
```

All services should show "Up" status.

### Step 5: View Logs

To view logs for all services:
```bash
docker-compose logs -f
```

To view logs for a specific service:
```bash
docker-compose logs -f backend
docker-compose logs -f frontend
docker-compose logs -f tic-tac-toe-python-backend
```

## Accessing the Application

Once all services are running:

1. **Frontend Application**: Open `http://localhost:5173`
2. **Keycloak Admin Console**: `http://localhost:8181` (admin/admin)
3. **RabbitMQ Management**: `http://localhost:15672` (admin/admin)

## Stopping the Application

To stop all services:
```bash
docker-compose down
```

To stop and remove all data (databases, volumes):
```bash
docker-compose down -v
```

---

# External Chess Game Setup

## 1. Prerequisites
Ensure the following Docker services are running:
- `chess_postgres`
- `app_chessgame_back`
- `app_chessgame_front`

## 2. Register Game to Platform
1. Navigate to: **http://localhost:3333**
2. Click the **Register to Gaming Platform** button.

> **Note:** If you receive an alert error during registration, restart the services mentioned in the prerequisites.

## 3. Playing the Game
1. Click on **Settings** in the chess game interface.
2. Enter valid **Player IDs** for Player 1 and Player 2 (retrieve these from the database).
3. Click **Save Players**.
4. Play the game.
5. Upon completion, check your **Achievements** and **Stats** on the main platform.

---
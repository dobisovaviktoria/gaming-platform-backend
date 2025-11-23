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



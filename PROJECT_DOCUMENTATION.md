# Synera Lite + MY-FIRST-API Documentation

This document explains the full project: the Android frontend in `D:\SyneraLite`, the Spring Boot backend in `D:\my-first-api`, how networking works, how login/session handling works, and how real-time chat is delivered.

## Project Summary

Synera Lite is a full-stack mobile chat project. It has:

- Android frontend written in Java.
- Spring Boot backend written in Java.
- MySQL database persistence.
- REST APIs for users, profiles, contacts, and chat history.
- STOMP over WebSocket for live messaging and typing events.
- Local session persistence on Android.
- Physical-device testing through `adb reverse`.

## Architecture

```text
Android phone
  SyneraLite app
    Retrofit REST calls
    STOMP WebSocket client
        |
        | adb reverse tcp:8081 tcp:8081
        v
Windows laptop
  Spring Boot backend on 127.0.0.1:8081
    REST controllers
    WebSocket/STOMP controller
    JPA repositories
        |
        v
MySQL database: apidb
```

The app uses REST for normal request-response work and WebSocket/STOMP for real-time work.

## Folders

Frontend:

```text
D:\SyneraLite
```

Backend:

```text
D:\my-first-api
```

Do not edit generated backend files under:

```text
D:\my-first-api\target\classes
```

Edit source files under:

```text
D:\my-first-api\src\main
```

## Frontend Technology

- Java
- Android SDK
- Gradle
- AppCompat
- Material Components
- ConstraintLayout
- Retrofit
- Gson
- OkHttp
- STOMP WebSocket client
- RxJava/RxAndroid
- SharedPreferences

## Backend Technology

- Java 25
- Spring Boot 4.0.4
- Spring Web MVC
- Spring Data JPA
- Hibernate
- MySQL
- Spring WebSocket
- STOMP
- Maven Wrapper
- Springdoc OpenAPI

## Frontend Screens

### Splash

File:

```text
app\src\main\java\com\example\syneralite\SplashActivity.java
```

Purpose:

- Opens first when the app launches.
- Checks `AppSession`.
- If a user ID is saved, opens Chat.
- If no user ID is saved, opens Login.

### Login

File:

```text
app\src\main\java\com\example\syneralite\LoginActivity.java
```

Purpose:

- Login with username.
- Create account with username.
- Validate username before API calls.
- Save successful user ID into `AppSession`.

Login API:

```http
POST /api/users/login?username={username}
```

Register APIs:

```http
POST /api/users/register?username={username}
POST /api/users/signup?username={username}
POST /api/users?username={username}
```

### Chat

File:

```text
app\src\main\java\com\example\syneralite\MainActivity.java
```

Purpose:

- Shows messages.
- Loads contacts from backend.
- Lets user choose a contact from the `To` picker.
- Loads message history.
- Connects to WebSocket.
- Sends and receives messages in real time.
- Shows typing events.

Contact API:

```http
GET /api/users
```

History API:

```http
GET /api/messages/{user1}/{user2}
```

WebSocket send destination:

```text
/app/chat
```

WebSocket receive queue:

```text
/queue/messages/user/{currentUserId}
```

### Profile

File:

```text
app\src\main\java\com\example\syneralite\ProfileActivity.java
```

Purpose:

- Loads profile from backend.
- Shows username, email, and user ID.
- Provides logout.

Profile API:

```http
GET /api/users/{id}
```

## Android Session Handling

File:

```text
app\src\main\java\com\example\syneralite\AppSession.java
```

The Android app stores the logged-in user ID using `SharedPreferences`.

Saved preference:

```text
synera_session -> user_id
```

Flow:

1. Login/register succeeds.
2. App saves returned user ID.
3. Splash reads saved user ID next launch.
4. Splash opens Chat directly.
5. Logout clears saved user ID.

This is local app session handling. It is not JWT authentication.

## Current Authentication Model

Current auth is username-based for demo scope.

What exists:

- Username validation on Android.
- Username validation on backend.
- Register by username.
- Login by username.
- Saved local Android session.
- Password field hidden from API responses.

What does not exist yet:

- Password verification.
- BCrypt hashing.
- JWT token authentication.
- Refresh tokens.
- Spring Security authorization filters.

Good explanation for demo:

```text
This version focuses on full-stack mobile networking and real-time chat. Authentication is a simple username-based session for demo scope. A production version would add password hashing and JWT.
```

## Backend REST APIs

Backend base URL:

```text
http://127.0.0.1:8081
```

### Health

```http
GET /api/health
GET /
```

### Register

```http
POST /api/users/register?username={username}
POST /api/users/signup?username={username}
POST /api/users?username={username}
```

Username rule:

```text
[A-Za-z0-9_]{3,24}
```

### Login

```http
POST /api/users/login?username={username}
```

### List Users

```http
GET /api/users
```

Used by Android contact picker.

### User Profile

```http
GET /api/users/{id}
```

Used by Android profile screen.

### Save Message

```http
POST /api/messages
```

Example body:

```json
{
  "senderId": 1,
  "receiverId": 2,
  "content": "Hello"
}
```

### Chat History

```http
GET /api/messages/{user1}/{user2}
```

Returns all messages between two users.

### Inbox

```http
GET /api/messages/inbox/{userId}?page=0&size=5
```

## Backend WebSocket/STOMP

Backend WebSocket config:

```text
D:\my-first-api\src\main\java\com\raj\my_first_api\WebSocketConfig.java
```

Endpoint:

```text
/ws
```

Android debug WebSocket URL:

```text
ws://127.0.0.1:8081/ws/websocket
```

The `/websocket` suffix is used because SockJS is enabled.

Application destination prefix:

```text
/app
```

Simple broker prefixes:

```text
/topic
/queue
```

### Live Message Flow

1. Android creates payload with `ChatPayloadFactory`.
2. Android sends payload to `/app/chat`.
3. Backend `ChatController.processMessage()` receives it.
4. Backend validates sender and receiver.
5. Backend saves message to MySQL.
6. Backend sends saved message response to `/queue/messages/user/{receiverId}`.
7. Receiver Android app is subscribed to its queue.
8. Receiver app appends message to chat UI.

### Typing Flow

1. Android sends typing payload to `/app/typing`.
2. Backend forwards event to `/queue/typing/user/{receiverId}`.
3. Receiver app shows or hides typing indicator.
4. Typing events are not saved in database.

## Networking With Physical Phones

The backend runs on the laptop:

```text
127.0.0.1:8081
```

The Android debug app also uses:

```text
http://127.0.0.1:8081/
ws://127.0.0.1:8081/ws/websocket
```

On a physical phone, `127.0.0.1` means the phone itself. To forward phone traffic to the laptop backend, use:

```powershell
adb reverse tcp:8081 tcp:8081
```

For a specific phone:

```powershell
adb -s DEVICE_SERIAL reverse tcp:8081 tcp:8081
```

This is why physical-device testing works without deploying the backend online.

## Backend Database Config

Backend config file:

```text
D:\my-first-api\src\main\resources\application.properties
```

Current safe config:

```properties
server.port=8081
spring.datasource.url=${SYNERA_DB_URL:jdbc:mysql://localhost:3306/apidb}
spring.datasource.username=${SYNERA_DB_USERNAME:root}
spring.datasource.password=${SYNERA_DB_PASSWORD:}
spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true
spring.jpa.open-in-view=false
```

Set your local MySQL password before running:

```powershell
$env:SYNERA_DB_PASSWORD="your_mysql_password"
```

## Run Backend

```powershell
cd D:\my-first-api
$env:SYNERA_DB_PASSWORD="your_mysql_password"
.\mvnw.cmd spring-boot:run
```

Health check:

```powershell
Invoke-RestMethod http://127.0.0.1:8081/api/health
```

## Build Android

```powershell
cd D:\SyneraLite
.\gradlew.bat testDebugUnitTest assembleDebug
```

## Install Android On Phone

```powershell
cd D:\SyneraLite
$adb = "C:\Users\ASUS\AppData\Local\Android\Sdk\platform-tools\adb.exe"

& $adb devices -l
& $adb reverse tcp:8081 tcp:8081
& $adb install -r ".\app\build\outputs\apk\debug\app-debug.apk"
& $adb shell am start -n com.example.syneralite/.SplashActivity
```

## Two-Phone Demo

1. Start MySQL.
2. Start backend.
3. Connect both phones.
4. Confirm both appear in `adb devices -l`.
5. Run `adb reverse tcp:8081 tcp:8081` for both phones.
6. Install the APK on both phones.
7. Create/login as one user on phone A.
8. Create/login as another user on phone B.
9. On phone A, choose phone B's user from `To`.
10. On phone B, choose phone A's user from `To`.
11. Send messages both ways.
12. Open Profile to show backend-loaded details.

## Troubleshooting

### Cannot Reach Server

Check backend:

```powershell
Invoke-RestMethod http://127.0.0.1:8081/api/health
```

Check port:

```powershell
Get-NetTCPConnection -LocalPort 8081 -State Listen
```

Check phone reverse:

```powershell
adb reverse --list
```

Fix:

```powershell
adb reverse tcp:8081 tcp:8081
```

### Phone Not Showing In ADB

Try:

- Unlock phone.
- Enable USB debugging.
- Use File Transfer mode.
- Accept USB debugging popup.
- Try another cable or port.

Restart ADB:

```powershell
adb kill-server
adb start-server
adb devices -l
```

## Future Improvements

Recommended upgrades:

1. Add password-based registration/login.
2. Hash passwords with BCrypt.
3. Add JWT authentication.
4. Add Spring Security.
5. Add unread counts.
6. Add contact search.
7. Add image/file messages.
8. Dockerize backend + MySQL.
9. Deploy backend with HTTPS/WSS.
10. Add integration tests.

## Resume/Internship Explanation

```text
Synera Lite is a Java Android chat app connected to a Spring Boot backend. It uses Retrofit for REST APIs, STOMP over WebSocket for real-time messaging, SharedPreferences for local session storage, and MySQL through Spring Data JPA for persistence. It supports login, account creation, profile loading, contact selection, chat history, and live two-device messaging.
```

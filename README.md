# Synera Lite

Synera Lite is a simple Android chat app built in Java. It uses a Spring Boot backend for users, profiles, message history, and real-time chat.

Full project documentation is available in `PROJECT_DOCUMENTATION.md`.

## Features

- Splash screen
- Login and account creation
- Saved login session
- Profile screen with backend-loaded user details
- Contact picker from backend users
- One-to-one chat history over REST
- Real-time messaging and typing events over STOMP WebSocket
- Physical Android phone testing over USB with `adb reverse`

## Project Paths

- Android app: `D:\SyneraLite`
- Spring Boot backend: `D:\my-first-api`
- Backend config source: `D:\my-first-api\src\main\resources\application.properties`

Do not edit backend files under `target/classes`; those are generated build outputs.

## Backend Setup

The backend runs on port `8081` and expects MySQL database `apidb`.

Default local database values are in `D:\my-first-api\src\main\resources\application.properties`:

```properties
server.port=8081
spring.datasource.url=${SYNERA_DB_URL:jdbc:mysql://localhost:3306/apidb}
spring.datasource.username=${SYNERA_DB_USERNAME:root}
spring.datasource.password=${SYNERA_DB_PASSWORD:}
```

Set your local MySQL password before running the backend:

```powershell
$env:SYNERA_DB_PASSWORD="your_mysql_password"
```

Start the backend:

```powershell
cd D:\my-first-api
.\mvnw.cmd spring-boot:run
```

Check health:

```powershell
Invoke-RestMethod http://127.0.0.1:8081/api/health
```

Expected result:

```json
{
  "status": "UP",
  "service": "Synera API"
}
```

## Android Setup

Debug builds are configured for physical devices over USB:

```properties
SYNERA_DEBUG_API_BASE_URL=http://127.0.0.1:8081/
SYNERA_DEBUG_WS_BASE_URL=ws://127.0.0.1:8081/ws/websocket
```

Build and test:

```powershell
cd D:\SyneraLite
.\gradlew.bat testDebugUnitTest assembleDebug
```

Install on one connected phone:

```powershell
$adb = "C:\Users\ASUS\AppData\Local\Android\Sdk\platform-tools\adb.exe"

& $adb devices -l
& $adb reverse tcp:8081 tcp:8081
& $adb install -r ".\app\build\outputs\apk\debug\app-debug.apk"
& $adb shell am start -n com.example.syneralite/.SplashActivity
```

Install on a specific phone:

```powershell
$adb = "C:\Users\ASUS\AppData\Local\Android\Sdk\platform-tools\adb.exe"

& $adb -s DEVICE_SERIAL reverse tcp:8081 tcp:8081
& $adb -s DEVICE_SERIAL install -r ".\app\build\outputs\apk\debug\app-debug.apk"
& $adb -s DEVICE_SERIAL shell am start -n com.example.syneralite/.SplashActivity
```

## Two-Device Chat Demo

1. Start the backend.
2. Connect both phones with USB debugging enabled.
3. Run `adb devices -l` and confirm both show `device`.
4. Run `adb reverse tcp:8081 tcp:8081` for each phone.
5. Install and launch the app on both phones.
6. Create or login with a different username on each phone.
7. On each chat screen, choose the other user from the `To` contact picker.
8. Send messages both ways.
9. Open Profile to show backend-loaded username, email, and user ID.

## API Summary

- `GET /api/health`
- `GET /api/users`
- `GET /api/users/{id}`
- `POST /api/users/register?username={username}`
- `POST /api/users/login?username={username}`
- `GET /api/messages/{user1}/{user2}`
- `POST /api/messages`
- WebSocket endpoint: `/ws/websocket`
- STOMP send destination: `/app/chat`
- STOMP user queue: `/queue/messages/user/{userId}`

## Demo Talking Points

- The Android app uses Retrofit for REST and STOMP over WebSocket for real-time chat.
- The backend returns safe user responses without exposing passwords.
- The app stores the logged-in user locally and clears the session on logout.
- The contact picker comes from the backend user API, so the chat is no longer hardcoded to two fixed users.

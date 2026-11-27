# Alpha Chat

Android client for Alpha Spaces — encrypted chat (groups, channels), voice, attachments.

Alpha = private Drive + Mail + Chat on your domain. Chat wire today: **Chatmail / Delta Chat core**; long-term identity via MNS; files/state via cryptree (alpha-drive).

Formerly **polli-chat**.

## Stack

| Layer | Tech |
|-------|------|
| App | Kotlin / Android |
| Messaging | Delta Chat core (`jni/deltachat-core-rust`) — Chatmail relays |
| Identity | DNS domains now; MNS later |
| Files / archive | Cryptree (Space Drive) — chat tips mirrored for Admin |
| Branding | Migrating `com.polli.*` → `com.alpha.chat` |

## Layout (agents)

```
app/                 # Android application module
jni/deltachat-core-rust/  # core submodule / upstream
docs/spaces/         # Space model notes
```

Home tabs: Posts · Chats · Mail (Mail placeholder). Shared Drive + full Space inboxes still landing.

## Build

Open in Android Studio / standard Gradle assemble. See upstream Delta Chat Android docs for NDK/core build needs.

Related repos: `alpha-admin` (web Space UI), `alpha-drive`, `alpha-api`, `alpha-ui`.

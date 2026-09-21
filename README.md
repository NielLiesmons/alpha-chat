# Alpha Chat

![Alpha Chat](assets/branding/readme-hero.png)

Formerly **polli-chat**. Part of the [Alpha](../README.md) product family (Drive · Mail · Chat).

## Why Alpha Chat

- **Private-first spaces** — Personal, group, or community drives on their own domain; ACLs per file and folder; nothing leaves a space unless you allow it.
- **Chat-first** — Talk in the same place as files, tasks, and posts — without a cluttered dashboard.
- **Standards, not a walled garden** — [Chatmail](https://github.com/chatmail/core) / Delta Chat core for messaging, [MNS](https://github.com/mlkut/mns) for long-term identity, [Cryptree](https://github.com/mlkut/cryptree) for files and state, classic email so anyone can reach a space from a normal mail client.
- **DNS first, MNS later** — Ship on normal domains and mail today; MNS becomes the portable fallback / replacement for ICANN-centric naming when ready.
- **Cheap to run** — Small VPS, home box, or a provider you trust; no megascale cloud required.

## Current status

Android app with encrypted chat (groups, channels), voice, attachments, and MNS sigils. Home tabs: **Posts · Chats · Mail** (Mail placeholder). Shared drive and full space inboxes are in progress — see [docs/spaces](./docs/spaces/).

Kotlin packages still use `com.polli.*` in places; user-facing name and `applicationId` are migrating to Alpha (`com.alpha.chat`).

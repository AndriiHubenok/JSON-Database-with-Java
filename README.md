# 🗄️ JSON Database with Java

A multithreaded client–server JSON database written in Java.  
Implements `set`, `get`, `delete`, and `exit` commands using sockets, Gson, and concurrent access protection.

---

## 🚀 Features
- **Client–server architecture** (TCP sockets)
- **Thread-safe database** with `ReentrantReadWriteLock`
- **JSON file storage** using Gson
- **ExecutorService** for concurrent client handling
- **JUnit 5** tests for multithreading and integration

---

## 🧠 Architecture Overview
Client ──► Server ──► DatabaseService ──► db.json

---

## ⚙️ Commands
| Type    | Description                   | Example |
|----------|------------------------------|----------|
| `set`    | Set value for key            | `{ "type": "set", "key": "1", "value": "Hello" }` |
| `get`    | Get value by key             | `{ "type": "get", "key": "1" }` |
| `delete` | Delete key from database     | `{ "type": "delete", "key": "1" }` |
| `exit`   | Shutdown the server safely   | `{ "type": "exit" }` |
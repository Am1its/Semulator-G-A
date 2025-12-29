# 🧪 S‑Emulator – Multi‑Stage Java Project

> A full Java ecosystem built around the minimalist **S language**: from a core emulator, through rich JavaFX tools, to a multi‑user server and modern Web client.

![Java](https://img.shields.io/badge/Java-17%2B-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white)
![JavaFX](https://img.shields.io/badge/JavaFX-Desktop-007396?style=for-the-badge&logo=java&logoColor=white)
![React](https://img.shields.io/badge/React-Web_Client-61DAFB?style=for-the-badge&logo=react&logoColor=black)
![Vite](https://img.shields.io/badge/Vite-Frontend-646CFF?style=for-the-badge&logo=vite&logoColor=white)

---

## 📖 Overview

This repository contains **four main stages** (course exercises), each adding a new architectural layer on top of the previous one. The project simulates an execution environment for the S Language, evolving from a console application to a distributed web system.

---

## 📂 Repository Structure & Stages

### 🔹 Stage 1: Engine & Console (`exercise1-engine-console`)
**Core S Emulator & Console Interface**

Implements the execution engine including variables, labels, program model, and flow control.

* **Core Logic:** XML programs are parsed, validated, and translated into instruction objects (`Increase`, `Decrease`, `Jumps`, `Assignments`, `Quote`, etc.).
* **Console UI:** Wraps the engine to expose operations: load, display, expand, execute, and statistics.



---

### 🔹 Stage 2: Desktop GUI (`exercise2-javafx`)
**JavaFX GUI & Local Debugger**

Builds a visual layer on top of the core engine to make S programs interactive.

* **MVC Architecture:** Controllers (`AppController`, `InstructionsController`, `DebuggerExecutionController`) coordinate the view and logic.
* **Features:**
    * Step‑by‑step debugging & breakpoints.
    * Instruction highlighting.
    * Theming via `ThemeManager` & animations via `AnimationManager`.


<details>
<summary>📸 Screenshots (Click to expand)</summary>

* <img width="1600" height="1431" alt="image" src="https://github.com/user-attachments/assets/0eaaeeac-96fa-4100-8f4c-277da91f5ad8" />

* <img width="1600" height="1438" alt="image" src="https://github.com/user-attachments/assets/ceeef034-bc40-4ced-a9e9-c256d632201a" />

* <img width="919" height="558" alt="image" src="https://github.com/user-attachments/assets/e6b14912-e4dc-4591-9215-a87316c64fbb" />

</details>

---

### 🔹 Stage 3: Multi‑User Server (`exercise3-server-client`)
**Servlet Backend & Remote JavaFX Client**

Transforms the emulator into a multi-user system where users can log in, upload programs, and debug remotely.

#### Server Side (Java Servlets)
* **Managers:** `UserManager`, `ExecutionSessionManager`, `ProgramManager`.
* **Endpoints:** `LoginServlet`, `UploadServlet`, `ExecuteServlet`, `DebugServlet`.
* **Infrastructure:** Uses `ServletUtils` and `CORSFilter` for shared context and access control.

#### Client Side (JavaFX)
* **UI Components:** `DashboardController`, `ExecuteScreenController`, `LoginController`.
* **Networking:** Uses a **DTO layer** (`UserData`, `LoginResponse`, `ProgramDTO`) to communicate with the server.


<details>
<summary>📸 Screenshots (Click to expand)</summary>

* <img width="1334" height="1360" alt="image" src="https://github.com/user-attachments/assets/56baa77b-bce9-4a1a-b133-5f4e038f6fe0" />

* <img width="1600" height="582" alt="image" src="https://github.com/user-attachments/assets/b5d73ec1-20b0-4b9f-997d-1bea4d75881c" />

* <img width="1600" height="923" alt="image" src="https://github.com/user-attachments/assets/05724fe1-9706-4e45-afc0-f447a84cc1de" />

</details>

---

### 🔹 Stage 4: Web Client (`exercise4-webclient`)
**React + Vite Frontend**

A modern Single Page Application (SPA) consuming the existing HTTP API.

* **Tech Stack:** React, Vite (`main.jsx`, `App.jsx`).
* **Key Screens:**
    * `LoginScreen.jsx` – User bootstrap.
    * `DashboardScreen.jsx` – Program management.
    * `ExecutionScreen.jsx` – Live execution visualization.
* **Integration:** `HttpClientUtil` and `CookieManager` handle API calls and session persistence.


<details>
<summary>📸 Screenshots (Click to expand)</summary>

* <img width="785" height="646" alt="image" src="https://github.com/user-attachments/assets/96210bbc-388e-4fe2-94f1-bb86a5c64df6" />

* <img width="1600" height="498" alt="image" src="https://github.com/user-attachments/assets/4c5d1cb0-fd7b-45b5-80fa-846443afe4e7" />

* <img width="689" height="383" alt="image" src="https://github.com/user-attachments/assets/e9580242-ba24-442c-8e1f-0194a90aff30" />

</details>

---

## 🧱 Core Concepts

Across all exercises, the following architectural principles are maintained:

1.  **Single Core Engine:** All clients (Console, JavaFX Desktop, Web) share the exact same instruction set and execution pipeline.
2.  **Synthetic vs. Base Instructions:** High-level constructs (macros) are compiled down to a minimal base instruction set.
3.  **DTO‑Driven APIs:** Internal models remain encapsulated. External communication happens strictly via Data Transfer Objects (DTOs).
4.  **Observability:** Execution history, statistics, and credit usage are explicitly tracked for debugging and analysis.

---

## 🧑‍💻 How to Run & Explore

We recommend exploring the repository in the order of development:

1.  Start with **`exercise1-engine-console`** to understand the S language model.
2.  Move to **`exercise2-javafx`** to see the local GUI implementation.
3.  Inspect **`exercise3-server-client`** to learn about the Client-Server architecture.
4.  Finish with **`exercise4-webclient`** to see the React integration.

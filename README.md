# Clinic

A project for the **Object-Oriented Technologies** course: a clinic management system (patients, doctors, offices).
It consists of a Spring Boot REST backend and a web panel for calling the endpoints.

## Running the application

The only requirement is **JDK 25** (`JAVA_HOME` must point to it, or `java` must be on the `PATH`).
Node.js is not needed: Gradle downloads it automatically and builds the frontend.

Run all commands from the project's root directory.

**Linux / macOS** (bash, zsh):

```bash
./gradlew bootRun
```

**Windows: Command Prompt (cmd)**:

```bat
gradlew.bat bootRun
```

**Windows: PowerShell**. The `.\` prefix is required, because PowerShell does not run scripts from the current directory without a path:

```powershell
.\gradlew.bat bootRun
```

**IntelliJ IDEA**: in the top-right corner select the **Clinic: bootRun (Windows / Linux / macOS)** run configuration and click ▶.
The configuration is stored in the repository (`.run/`), so it shows up automatically when the project is opened. It works on every operating system, because IntelliJ runs Gradle directly rather than through `gradlew` / `gradlew.bat`.

Then open **http://localhost:8080**. Stop the application with `Ctrl+C` (in IntelliJ, with the red ■ button).

> The first run takes longer (Node.js and npm dependencies are downloaded). Subsequent runs use the cache.

| URL | What it is |
|---|---|
| http://localhost:8080 | Web panel (frontend) |
| http://localhost:8080/swagger-ui/index.html | API documentation (Swagger UI) |
| http://localhost:8080/h2-console | H2 database console (JDBC URL: `jdbc:h2:./clinic`) |

## Domain model

![Domain model UML class diagram](docs/domain-model.png)

A doctor's specialization is not free text: it is one of the values of the `Specialization` enumeration (e.g. `SURGEON`, `PSYCHIATRIST`, `GENERAL_PRACTITIONER`).

The diagram source is [`docs/domain-model.puml`](docs/domain-model.puml) (PlantUML). To regenerate the image, paste it into https://www.plantuml.com/plantuml/uml/ and download the PNG.

## API

Each resource (`/patients`, `/doctors`, `/offices`) exposes the same set of endpoints:

| Method | Path | Description | Possible errors |
|---|---|---|---|
| `GET` | `/{resource}?{filter}=` | list, optionally filtered (`pesel` / `pwz` / `number`); returns the short form of each record (see below) | |
| `GET` | `/{resource}/{id}` | details: the full form of the record (see below) | 404 |
| `POST` | `/{resource}` | create a record; returns the short form | 400 (PESEL/PWZ validation, missing field, unknown specialization), 409 (duplicate) |
| `DELETE` | `/{resource}/{id}` | delete a record | 404 |

The list and the details return different data (DTOs), exactly as described in Swagger UI:

| Resource | List / create (`…Response`) | Details (`…DetailsResponse`) |
|---|---|---|
| Patient | `id`, `firstName`, `lastName`, `pesel` | the same + `birthDate`, `age`, `gender` (derived from PESEL) |
| Doctor | `id`, `firstName`, `lastName`, `specialization` (no PWZ) | the same + `pwz` |
| Office | `id`, `number` | `id`, `number` |

`specialization` is sent and returned as an enum value, e.g. `"SURGEON"`. The panel shows it in a readable form ("Surgeon").

## Use cases

All use cases are performed in the web panel at http://localhost:8080.
On the screenshots, **the red circle with the arrow marks where the user clicks**.
The **request log** on the right side lists every API call made by the step (method, URL, HTTP status); clicking an entry shows the request and response bodies.

Use cases are grouped by the endpoint they call. Each group ends with the basic error handling for that endpoint.

### `GET /{resource}`: list

**Patients.** Click the **Patients** tab. The table shows all patients returned by `GET /patients`, and the request log shows the call with `200 OK`.

<img src="docs/screenshots/01-patients-list.png" alt="Patients: list" width="50%">

**Patients: filter by PESEL.** Type a PESEL into the search field and click **Filter**. This calls `GET /patients?pesel=02310345613`.

<img src="docs/screenshots/02-patients-list-filter-click.png" alt="Patients: filter the list" width="50%">

Only the patient with the given PESEL is shown.

<img src="docs/screenshots/03-patients-list-filter-result.png" alt="Patients: filtered list" width="50%">

**Doctors.** Click the **Doctors** tab. The table shows all doctors returned by `GET /doctors`: ID, name and specialization. The list response does not contain the PWZ number (it is shown in the details). The list can still be filtered by PWZ number in the same way (`GET /doctors?pwz=`).

<img src="docs/screenshots/11-doctors-list.png" alt="Doctors: list" width="50%">

**Offices.** Click the **Offices** tab. The table shows all offices returned by `GET /offices`. The list can be filtered by office number (`GET /offices?number=`).

<img src="docs/screenshots/19-offices-list.png" alt="Offices: list" width="50%">

**Error handling.** Listing never fails: a filter that matches nothing returns `200 OK` with an empty list, and the table shows *"No results for this filter"*.

### `GET /{resource}/{id}`: details

**Patients.** Click the eye icon in a row (or anywhere on the row). The tooltip shows the endpoint that will be called.

<img src="docs/screenshots/06-patients-details-click.png" alt="Patients: open details" width="50%">

The details panel shows the data from `GET /patients/{id}`. Date of birth, age and gender are derived from the PESEL number. Below is the raw JSON response.

<img src="docs/screenshots/07-patients-details.png" alt="Patients: details" width="50%">

**Doctors.** The same for `GET /doctors/{id}`. The details contain the PWZ number, which the list does not show, and the specialization.

<img src="docs/screenshots/14-doctors-details-click.png" alt="Doctors: open details" width="50%">

<img src="docs/screenshots/15-doctors-details.png" alt="Doctors: details" width="50%">

**Offices.** The same for `GET /offices/{id}`: the office number.

<img src="docs/screenshots/22-offices-details-click.png" alt="Offices: open details" width="50%">

<img src="docs/screenshots/23-offices-details.png" alt="Offices: details" width="50%">

**Error handling: non-existent resource (`404 Not Found`).** Type an ID that does not exist (e.g. `9999`) in the **ID** field and click **Get**. This calls `GET /patients/9999`.

<img src="docs/screenshots/30-error-404-not-found.png" alt="404: get a non-existent patient" width="50%">

The backend answers `404 Not Found` with the message *"Patient not found"*, shown in a red notification.

<img src="docs/screenshots/31-error-404-not-found-result.png" alt="404: result" width="50%">

### `POST /{resource}`: create

**Patients.** Click **Add patient**, fill in the form and click **Save**. The form sends `POST /patients`. The **Fill with sample data** button generates valid data (including a correct PESEL).

<img src="docs/screenshots/04-patients-add-form.png" alt="Patients: add form" width="50%">

The backend answers `201 Created`. A green notification confirms the operation, the list refreshes automatically and the new row is highlighted.

<img src="docs/screenshots/05-patients-add-result.png" alt="Patients: patient added" width="50%">

**Doctors.** Click **Add doctor**, fill in the form and click **Save**. The PWZ number must be valid. The specialization is chosen from a drop-down list with the values of the backend's `Specialization` enum, so only an accepted value can be sent. The form sends `POST /doctors` with e.g. `"specialization": "CARDIOLOGIST"`.

<img src="docs/screenshots/12-doctors-add-form.png" alt="Doctors: add form" width="50%">

<img src="docs/screenshots/13-doctors-add-result.png" alt="Doctors: doctor added" width="50%">

**Offices.** Click **Add office**, enter the office number and click **Save**. The form sends `POST /offices`.

<img src="docs/screenshots/20-offices-add-form.png" alt="Offices: add form" width="50%">

<img src="docs/screenshots/21-offices-add-result.png" alt="Offices: office added" width="50%">

**Error handling: invalid data (`400 Bad Request`).** Try to add a patient with an invalid PESEL (wrong checksum) and click **Save**.

<img src="docs/screenshots/27-error-400-invalid-pesel-form.png" alt="400: invalid PESEL, form" width="50%">

The backend rejects the request with `400 Bad Request`. A red notification shows the status and the backend's message; the dialog stays open so the data can be corrected. Empty required fields are blocked already in the form ("This field is required").

<img src="docs/screenshots/28-error-400-invalid-pesel.png" alt="400: invalid PESEL, result" width="50%">

**Error handling: business rule violation (`409 Conflict`).** Try to add a patient with a PESEL that already exists (`02310345613`). The backend answers `409 Conflict` with the message *"Patient with this pesel already exists"* and nothing is saved. A duplicate PWZ number or office number behaves the same way.

<img src="docs/screenshots/29-error-409-duplicate-pesel.png" alt="409: duplicate PESEL" width="50%">

### `DELETE /{resource}/{id}`: delete

**Patients.** Click the trash icon in the row of the patient to delete. The tooltip shows the endpoint that will be called.

<img src="docs/screenshots/08-patients-delete-click.png" alt="Patients: delete" width="50%">

A confirmation dialog shows which patient will be deleted and which endpoint is called. Click **Delete** to confirm.

<img src="docs/screenshots/09-patients-delete-confirm.png" alt="Patients: confirm deletion" width="50%">

The backend answers `204 No Content`. A green notification confirms the deletion and the row disappears from the list.

<img src="docs/screenshots/10-patients-delete-result.png" alt="Patients: patient deleted" width="50%">

**Doctors.** The same for `DELETE /doctors/{id}`.

<img src="docs/screenshots/16-doctors-delete-click.png" alt="Doctors: delete" width="50%">

<img src="docs/screenshots/17-doctors-delete-confirm.png" alt="Doctors: confirm deletion" width="50%">

<img src="docs/screenshots/18-doctors-delete-result.png" alt="Doctors: doctor deleted" width="50%">

**Offices.** The same for `DELETE /offices/{id}`.

<img src="docs/screenshots/24-offices-delete-click.png" alt="Offices: delete" width="50%">

<img src="docs/screenshots/25-offices-delete-confirm.png" alt="Offices: confirm deletion" width="50%">

<img src="docs/screenshots/26-offices-delete-result.png" alt="Offices: office deleted" width="50%">

**Error handling: non-existent resource (`404 Not Found`).** Type an ID that does not exist (e.g. `9999`) in the **ID** field, click **Delete** and confirm. This calls `DELETE /patients/9999`.

<img src="docs/screenshots/32-error-404-delete-not-found.png" alt="404: delete a non-existent patient" width="50%">

The backend answers `404 Not Found` with the message *"Patient not found"* and nothing is deleted.

<img src="docs/screenshots/33-error-404-delete-not-found-result.png" alt="404: delete result" width="50%">

## Frontend

React + TypeScript + Vite + Tailwind + shadcn/ui, located in [`frontend/`](frontend).
The built frontend is copied to `classpath:/static`, so Spring serves it itself.

What the panel offers:
- **tabs** Patients / Doctors / Offices; every action shows which endpoint it calls,
- a **table** with a filter (`GET`) and **details** after clicking a row (`GET /{id}`),
- an **add form** (`POST`) with a "Fill with sample data" button (generates a valid PESEL or PWZ and picks a specialization); enum fields (doctor's specialization) are drop-down lists,
- **deletion** with confirmation (`DELETE`) and operations on any ID (e.g. to show a 404),
- **toasts**: green on success, red on error (HTTP status and the backend's message),
- a **request log**: history of all calls with request and response bodies.

A new resource is added with a single entry in [`frontend/src/lib/resources.tsx`](frontend/src/lib/resources.tsx).

### Development mode (hot reload)

Requires a local Node.js 20.19+ / 22.12+. You need two terminals: the backend in the first one (as above), the frontend in the second.
The frontend then runs on **http://localhost:5173** and forwards API requests to the backend on `:8080`.

**Linux / macOS** (bash, zsh):

```bash
cd frontend && npm install && npm run dev
```

**Windows: Command Prompt (cmd)**:

```bat
cd frontend && npm install && npm run dev
```

**Windows: PowerShell**. The default Windows PowerShell 5.1 does not support `&&`, so the commands are separated with semicolons:

```powershell
cd frontend; npm install; npm run dev
```

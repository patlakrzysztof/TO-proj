# Clinic

A project for the **Object-Oriented Technologies** course: a clinic management system (patients, doctors, offices and doctors' shifts).
It consists of a Spring Boot REST backend and a web panel for calling the endpoints.

Milestone 2 adds **shifts**: a shift is a time slot in which a specific doctor works in a specific office.
Shifts can be added, viewed, listed in a doctor's and an office's details, and deleted. A doctor or an office with at least one shift cannot be deleted.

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

### Database from milestone 1

The data is stored in the H2 file `clinic.mv.db` in the project's root directory. The new version runs on the database created in milestone 1 without any manual steps.
Hibernate (`spring.jpa.hibernate.ddl-auto=update`) only adds the new `shift` table on startup; the existing tables and their data (patients, doctors, offices) are kept.

On startup the application adds sample data only to empty tables: sample patients, doctors and offices, and three sample shifts for the next day (only when the sample doctors and offices exist).

### Running the tests

```bash
./gradlew test
```

On Windows use `gradlew.bat test` (cmd) or `.\gradlew.bat test` (PowerShell). The tests cover the controllers (MockMvc), the services (Mockito) and the repositories (`@DataJpaTest`) of every resource, including all business rules of shifts.

## Domain model

![Domain model UML class diagram](docs/domain-model.png)

A doctor's specialization is not free text: it is one of the values of the `Specialization` enumeration (e.g. `SURGEON`, `PSYCHIATRIST`, `GENERAL_PRACTITIONER`).

A `Shift` belongs to exactly one `Doctor` and one `Office`; a doctor and an office can each have any number of shifts.
A shift is stored as a day (`date`) and a start and end time (`startTime`, `endTime`), so it always starts and ends on the same day.

The diagram source is [`docs/domain-model.puml`](docs/domain-model.puml) (PlantUML). To regenerate the image, paste it into https://www.plantuml.com/plantuml/uml/ and download the PNG.

## API

Each resource (`/patients`, `/doctors`, `/offices`, `/shifts`) exposes the same set of endpoints:

| Method | Path | Description | Possible errors |
|---|---|---|---|
| `GET` | `/{resource}?{filter}=` | list, optionally filtered (`pesel` / `pwz` / `number`; shifts have no filter); returns the short form of each record (see below) | |
| `GET` | `/{resource}/{id}` | details: the full form of the record (see below) | 404 |
| `POST` | `/{resource}` | create a record; returns the short form (a shift: the full form) | 400, 404, 409 (see below) |
| `DELETE` | `/{resource}/{id}` | delete a record | 404, 409 (doctor or office with shifts) |

The list and the details return different data (DTOs), exactly as described in Swagger UI:

| Resource | List / create (`…Response`) | Details (`…DetailsResponse`) |
|---|---|---|
| Patient | `id`, `firstName`, `lastName`, `pesel` | the same + `birthDate`, `age`, `gender` (derived from PESEL) |
| Doctor | `id`, `firstName`, `lastName`, `specialization` (no PWZ) | the same + `pwz` + `shifts` (each with `id`, `office`, `date`, `startTime`, `endTime`) |
| Office | `id`, `number` | the same + `shifts` (each with `id`, `doctor`, `date`, `startTime`, `endTime`) |
| Shift | `id`, `doctor`, `office`, `date`, `startTime`, `endTime` | the same |

`specialization` is sent and returned as an enum value, e.g. `"SURGEON"`. The panel shows it in a readable form ("Surgeon").

A shift is created with `POST /shifts` and the body:

```json
{ "doctorId": 1, "officeId": 2, "date": "2026-12-21", "startTime": "14:00", "endTime": "18:00" }
```

### Errors

Every error is returned with an HTTP status and a message explaining the reason (the panel shows both in a red notification). A failed operation changes nothing in the database.

| Operation | Status | Message |
|---|---|---|
| any `POST` with a missing field or a wrong format | 400 | validation message |
| `POST /patients`, `POST /doctors`, `POST /offices` with a duplicate PESEL / PWZ / number | 409 | e.g. *"Patient with this pesel already exists"* |
| `POST /shifts` with `startTime` not before `endTime` | 400 | *"Shift start time must be before end time"* |
| `POST /shifts` for a doctor that does not exist | 404 | *"Doctor not found"* |
| `POST /shifts` for an office that does not exist | 404 | *"Office not found"* |
| `POST /shifts` overlapping another shift of the doctor (in any office) | 409 | *"Doctor already has a shift at this time"* |
| `POST /shifts` overlapping another shift in the office (of any doctor) | 409 | *"There is a shift in this office at this time"* |
| `DELETE /doctors/{id}` of a doctor with at least one shift | 409 | *"Cannot delete doctor with assigned shifts"* |
| `DELETE /offices/{id}` of an office with at least one shift | 409 | *"Cannot delete office with existing shifts"* |
| `GET` or `DELETE` of a record that does not exist | 404 | e.g. *"Shift not found"* |

### Shift rules

- The doctor and the office must exist.
- The start time must be earlier than the end time; a shift starts and ends on the same day.
- A doctor cannot have two shifts at the same time, regardless of the office.
- An office cannot host two shifts at the same time, regardless of the doctor.
- A shift may start exactly when another one ends (e.g. 07:00–14:00 and 14:00–18:00 in the same office).
- Deleting a shift frees its time slot for the doctor and for the office.

## Use cases

All use cases are performed in the web panel at http://localhost:8080.
On the screenshots, **the red circle with the arrow marks where the user clicks**.
The **request log** on the right side lists every API call made by the step (method, URL, HTTP status); clicking an entry shows the request and response bodies.

Use cases are grouped by the endpoint they call. Each group ends with the error handling for that endpoint.

### `GET /{resource}`: list

**Patients.** Click the **Patients** tab. The table shows all patients returned by `GET /patients`, and the request log shows the call with `200 OK`.

<img src="docs/screenshots/01-patients-list.png" alt="Patients: list" width="50%">

**Patients: filter by PESEL.** Type a PESEL into the search field and click **Filter**. This calls `GET /patients?pesel=02310345613`.

<img src="docs/screenshots/02-patients-list-filter-click.png" alt="Patients: filter the list" width="50%">

Only the patient with the given PESEL is shown.

<img src="docs/screenshots/03-patients-list-filter-result.png" alt="Patients: filtered list" width="50%">

**Doctors.** Click the **Doctors** tab. The table shows all doctors returned by `GET /doctors`: ID, name and specialization. The list response does not contain the PWZ number (it is shown in the details). The list can still be filtered by PWZ number in the same way (`GET /doctors?pwz=`).

<img src="docs/screenshots/04-doctors-list.png" alt="Doctors: list" width="50%">

**Offices.** Click the **Offices** tab. The table shows all offices returned by `GET /offices`. The list can be filtered by office number (`GET /offices?number=`).

<img src="docs/screenshots/05-offices-list.png" alt="Offices: list" width="50%">

**Shifts.** Click the **Shifts** tab. The table shows all shifts returned by `GET /shifts`, in chronological order: day, start and end time, doctor and office.

<img src="docs/screenshots/06-shifts-list.png" alt="Shifts: list" width="50%">

**Error handling.** Listing never fails: a filter that matches nothing returns `200 OK` with an empty list, and the table shows *"No results for this filter"*.

### `GET /{resource}/{id}`: details

**Patients.** Click the eye icon in a row (or anywhere on the row). The tooltip shows the endpoint that will be called.

<img src="docs/screenshots/07-patients-details-click.png" alt="Patients: open details" width="50%">

The details panel shows the data from `GET /patients/{id}`. Date of birth, age and gender are derived from the PESEL number. Below is the raw JSON response.

<img src="docs/screenshots/08-patients-details.png" alt="Patients: details" width="50%">

**Doctors: details with shifts.** The same for `GET /doctors/{id}`.

<img src="docs/screenshots/09-doctors-details-click.png" alt="Doctors: open details" width="50%">

The details contain the PWZ number, which the list does not show, the specialization and the **Shifts** section: every shift of the doctor with its ID, day, hours and the office it takes place in.

<img src="docs/screenshots/10-doctors-details.png" alt="Doctors: details with shifts" width="50%">

**Offices: details with shifts.** The same for `GET /offices/{id}`.

<img src="docs/screenshots/11-offices-details-click.png" alt="Offices: open details" width="50%">

The details contain the office number and the **Shifts** section: every shift held in the office with its ID, day, hours and the doctor on duty.

<img src="docs/screenshots/12-offices-details.png" alt="Offices: details with shifts" width="50%">

**Shifts.** The same for `GET /shifts/{id}`.

<img src="docs/screenshots/13-shifts-details-click.png" alt="Shifts: open details" width="50%">

The details identify the shift unambiguously: the doctor (name and specialization), the office number, the day, and the start and end time. The raw JSON also contains the IDs of the doctor and the office.

<img src="docs/screenshots/14-shifts-details.png" alt="Shifts: details" width="50%">

**Error handling: non-existent resource (`404 Not Found`).** Type an ID that does not exist (e.g. `9999`) in the **ID** field and click **Get**. This calls `GET /patients/9999`.

<img src="docs/screenshots/15-error-404-not-found.png" alt="404: get a non-existent patient" width="50%">

The backend answers `404 Not Found` with the message *"Patient not found"*, shown in a red notification. The other tabs behave the same way (e.g. *"Shift not found"*).

<img src="docs/screenshots/16-error-404-not-found-result.png" alt="404: result" width="50%">

### `POST /{resource}`: create

**Patients.** Click **Add patient**, fill in the form and click **Save**. The form sends `POST /patients`. The **Fill with sample data** button generates valid data (including a correct PESEL).

<img src="docs/screenshots/17-patients-add-form.png" alt="Patients: add form" width="50%">

The backend answers `201 Created`. A green notification confirms the operation, the list refreshes automatically and the new row is highlighted.

<img src="docs/screenshots/18-patients-add-result.png" alt="Patients: patient added" width="50%">

**Doctors.** Click **Add doctor**, fill in the form and click **Save**. The PWZ number must be valid. The specialization is chosen from a drop-down list with the values of the backend's `Specialization` enum, so only an accepted value can be sent. The form sends `POST /doctors` with e.g. `"specialization": "DERMATOLOGIST"`.

<img src="docs/screenshots/19-doctors-add-form.png" alt="Doctors: add form" width="50%">

<img src="docs/screenshots/20-doctors-add-result.png" alt="Doctors: doctor added" width="50%">

**Offices.** Click **Add office**, enter the office number and click **Save**. The form sends `POST /offices`.

<img src="docs/screenshots/21-offices-add-form.png" alt="Offices: add form" width="50%">

<img src="docs/screenshots/22-offices-add-result.png" alt="Offices: office added" width="50%">

**Shifts.** Click **Add shift**. Choose the doctor and the office from the drop-down lists (they contain the doctors and offices existing in the system), pick the day, the start time and the end time, and click **Save**. The form sends `POST /shifts` with `doctorId`, `officeId`, `date`, `startTime` and `endTime`.
In the example, Mietek Partyczny gets office 0-2 from 14:00 to 18:00, exactly when Patryk Pochwalony's shift in that office (07:00–14:00) ends. This is allowed.

<img src="docs/screenshots/23-shifts-add-form.png" alt="Shifts: add form" width="50%">

The backend answers `201 Created`, the list refreshes and the new shift is highlighted. The shift also appears in the details of the doctor and of the office.

<img src="docs/screenshots/24-shifts-add-result.png" alt="Shifts: shift added" width="50%">

**Error handling: invalid data (`400 Bad Request`).** Try to add a patient with an invalid PESEL (wrong checksum) and click **Save**.

<img src="docs/screenshots/25-error-400-invalid-pesel-form.png" alt="400: invalid PESEL, form" width="50%">

The backend rejects the request with `400 Bad Request`. A red notification shows the status and the backend's message; the dialog stays open so the data can be corrected. Empty required fields are blocked already in the form ("This field is required").

<img src="docs/screenshots/26-error-400-invalid-pesel.png" alt="400: invalid PESEL, result" width="50%">

**Error handling: business rule violation (`409 Conflict`).** Try to add a patient with a PESEL that already exists (`02310345613`). The backend answers `409 Conflict` with the message *"Patient with this pesel already exists"* and nothing is saved. A duplicate PWZ number or office number behaves the same way.

<img src="docs/screenshots/27-error-409-duplicate-pesel.png" alt="409: duplicate PESEL" width="50%">

**Error handling: invalid time range of a shift (`400 Bad Request`).** Add a shift whose end time is not later than its start time (here 12:00–10:00). The backend answers `400 Bad Request` with *"Shift start time must be before end time"*. A shift of zero length (e.g. 10:00–10:00) is rejected the same way.

<img src="docs/screenshots/28-error-400-shift-time-range.png" alt="400: shift ends before it starts" width="50%">

**Error handling: the doctor is busy (`409 Conflict`).** Add a shift for a doctor who already has a shift overlapping that time, in any office. Here Patryk Pochwalony works 07:00–14:00 in office 0-2, so a shift 10:00–12:00 in office 0-1 is rejected with *"Doctor already has a shift at this time"*.

<img src="docs/screenshots/29-error-409-shift-doctor-busy.png" alt="409: the doctor already has a shift" width="50%">

**Error handling: the office is taken (`409 Conflict`).** Add a shift in an office that already hosts another shift at that time, of any doctor. Here office 0-2 is taken 07:00–14:00, so a shift of Mietek Partyczny 13:00–14:00 in that office is rejected with *"There is a shift in this office at this time"*, although the doctor himself is free then.

<img src="docs/screenshots/30-error-409-shift-office-busy.png" alt="409: the office is taken" width="50%">

**Error handling: the doctor or the office does not exist (`404 Not Found`).** The form only offers existing doctors and offices, but one of them may be deleted after the form was opened (e.g. by another user). Saving the shift then returns `404 Not Found` with *"Doctor not found"* (or *"Office not found"*) and nothing is saved. In Swagger UI the same error is returned for any non-existent `doctorId` or `officeId`.

<img src="docs/screenshots/31-error-404-shift-doctor-not-found.png" alt="404: the doctor of the shift does not exist" width="50%">

### `DELETE /{resource}/{id}`: delete

**Patients.** Click the trash icon in the row of the patient to delete. The tooltip shows the endpoint that will be called.

<img src="docs/screenshots/32-patients-delete-click.png" alt="Patients: delete" width="50%">

A confirmation dialog shows which patient will be deleted and which endpoint is called. Click **Delete** to confirm.

<img src="docs/screenshots/33-patients-delete-confirm.png" alt="Patients: confirm deletion" width="50%">

The backend answers `204 No Content`. A green notification confirms the deletion and the row disappears from the list.

<img src="docs/screenshots/34-patients-delete-result.png" alt="Patients: patient deleted" width="50%">

**Doctors.** The same for `DELETE /doctors/{id}`. Only a doctor without shifts can be deleted.

<img src="docs/screenshots/35-doctors-delete-click.png" alt="Doctors: delete" width="50%">

<img src="docs/screenshots/36-doctors-delete-confirm.png" alt="Doctors: confirm deletion" width="50%">

<img src="docs/screenshots/37-doctors-delete-result.png" alt="Doctors: doctor deleted" width="50%">

**Offices.** The same for `DELETE /offices/{id}`. Only an office without shifts can be deleted.

<img src="docs/screenshots/38-offices-delete-click.png" alt="Offices: delete" width="50%">

<img src="docs/screenshots/39-offices-delete-confirm.png" alt="Offices: confirm deletion" width="50%">

<img src="docs/screenshots/40-offices-delete-result.png" alt="Offices: office deleted" width="50%">

**Shifts.** The same for `DELETE /shifts/{id}` in the **Shifts** tab.

<img src="docs/screenshots/41-shifts-delete-click.png" alt="Shifts: delete" width="50%">

<img src="docs/screenshots/42-shifts-delete-confirm.png" alt="Shifts: confirm deletion" width="50%">

The shift disappears from the list and from the details of its doctor and office. Its time slot is free again: the doctor and the office can get another shift at that time.

<img src="docs/screenshots/43-shifts-delete-result.png" alt="Shifts: shift deleted" width="50%">

**Shifts: deleting from the details of a doctor or an office.** A shift can also be deleted directly in the **Shifts** section of a doctor's or an office's details: click the trash icon next to the shift.

<img src="docs/screenshots/44-shifts-delete-from-details-click.png" alt="Shifts: delete from the doctor's details" width="50%">

The confirmation dialog shows the term and the office of the shift, and reminds that the doctor and the office become available at that time again.

<img src="docs/screenshots/45-shifts-delete-from-details-confirm.png" alt="Shifts: confirm deletion from the doctor's details" width="50%">

After `204 No Content` the shift disappears from the details right away.

<img src="docs/screenshots/46-shifts-delete-from-details-result.png" alt="Shifts: shift deleted from the doctor's details" width="50%">

**Error handling: a doctor with shifts (`409 Conflict`).** Try to delete a doctor who has at least one shift (here Mietek Partyczny).

<img src="docs/screenshots/47-error-409-delete-doctor-confirm.png" alt="409: delete a doctor with shifts" width="50%">

The backend answers `409 Conflict` with *"Cannot delete doctor with assigned shifts"*; the doctor and the shifts stay unchanged. Delete the doctor's shifts first.

<img src="docs/screenshots/48-error-409-delete-doctor-result.png" alt="409: doctor with shifts, result" width="50%">

**Error handling: an office with shifts (`409 Conflict`).** The same for an office that hosts at least one shift (here 0-1).

<img src="docs/screenshots/49-error-409-delete-office-confirm.png" alt="409: delete an office with shifts" width="50%">

The backend answers `409 Conflict` with *"Cannot delete office with existing shifts"* and nothing is deleted.

<img src="docs/screenshots/50-error-409-delete-office-result.png" alt="409: office with shifts, result" width="50%">

**Error handling: non-existent resource (`404 Not Found`).** Type an ID that does not exist (e.g. `9999`) in the **ID** field, click **Delete** and confirm. This calls `DELETE /patients/9999`.

<img src="docs/screenshots/51-error-404-delete-not-found.png" alt="404: delete a non-existent patient" width="50%">

The backend answers `404 Not Found` with the message *"Patient not found"* and nothing is deleted.

<img src="docs/screenshots/52-error-404-delete-not-found-result.png" alt="404: delete result" width="50%">

## Frontend

React + TypeScript + Vite + Tailwind + shadcn/ui, located in [`frontend/`](frontend).
The built frontend is copied to `classpath:/static`, so Spring serves it itself.

What the panel offers:
- **tabs** Patients / Doctors / Offices / Shifts; every action shows which endpoint it calls,
- a **table** with a filter (`GET`) and **details** after clicking a row (`GET /{id}`); shifts are listed chronologically,
- **shifts in the details** of a doctor (with the office) and of an office (with the doctor), each with a delete button,
- an **add form** (`POST`) with a "Fill with sample data" button (generates a valid PESEL or PWZ, picks a specialization, or picks an existing doctor, office and a term for a shift); enum fields (doctor's specialization) and references (doctor and office of a shift) are drop-down lists,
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

# Clinic

Projekt na przedmiot **Technologie Obiektowe**: system przychodni (pacjenci, lekarze, gabinety).
Backend REST w Spring Boot oraz webowy panel do wywoływania endpointów.

## Uruchomienie

Wymagany jest tylko **JDK 25**. Node.js nie jest potrzebny, bo Gradle pobiera go sam i buduje frontend.

```bash
./gradlew bootRun        # Linux / macOS
gradlew.bat bootRun      # Windows cmd
```

Następnie otwórz **http://localhost:8080**.

> Pierwsze uruchomienie trwa dłużej (pobranie Node.js i zależności npm). Kolejne korzystają z cache.

| Adres | Co to jest |
|---|---|
| http://localhost:8080 | Panel webowy (frontend) |
| http://localhost:8080/swagger-ui/index.html | Dokumentacja API (Swagger UI) |
| http://localhost:8080/h2-console | Konsola bazy H2 (JDBC URL: `jdbc:h2:./clinic`) |

## API

Każdy zasób (`/patients`, `/doctors`, `/offices`) udostępnia ten sam zestaw endpointów:

| Metoda | Ścieżka | Opis | Możliwe błędy |
|---|---|---|---|
| `GET` | `/{zasób}?{filtr}=` | lista, opcjonalnie filtrowana (`pesel` / `pwz` / `number`) | |
| `GET` | `/{zasób}/{id}` | szczegóły (pacjent: data urodzenia, wiek i płeć z PESEL) | 404 |
| `POST` | `/{zasób}` | utworzenie rekordu | 400 (walidacja PESEL/PWZ), 409 (duplikat) |
| `DELETE` | `/{zasób}/{id}` | usunięcie rekordu | 404 |

## Frontend

React + TypeScript + Vite + Tailwind + shadcn/ui, w katalogu [`frontend/`](frontend).
Zbudowany frontend trafia do `classpath:/static`, więc serwuje go sam Spring.

Co jest w panelu:
- **zakładki** Pacjenci / Lekarze / Gabinety; przy każdej akcji widać, który endpoint jest wywoływany,
- **tabela** z filtrem (`GET`), **szczegóły** po kliknięciu wiersza (`GET /{id}`),
- **formularz dodawania** (`POST`) z przyciskiem „Wypełnij przykładem” (generuje poprawny PESEL lub PWZ),
- **usuwanie** z potwierdzeniem (`DELETE`) oraz operacje po dowolnym ID (np. żeby pokazać 404),
- **toasty**: zielony przy sukcesie, czerwony przy błędzie (status HTTP i komunikat z backendu),
- **log zapytań**: historia wszystkich wywołań z body żądania i odpowiedzi.

Nowy zasób dodaje się jednym wpisem w [`frontend/src/lib/resources.tsx`](frontend/src/lib/resources.tsx).

### Tryb deweloperski (hot reload)

Wymaga lokalnego Node.js 20.19+ / 22.12+.

```bash
./gradlew bootRun              # backend na :8080
cd frontend && npm install && npm run dev   # frontend na :5173 (proxy do :8080)
```

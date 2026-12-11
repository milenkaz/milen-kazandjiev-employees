# Employees pair finder

Finds the pair of employees who have worked together on common projects
for the longest total time. Flutter UI + Spring Boot (Java) backend.

## How it works

1. The user picks a CSV file in the Flutter app.
2. The app uploads it to the backend (`POST /api/employees/upload`).
3. The backend returns the best pair and all their common projects.
4. The app shows them in a data grid: Employee ID #1, Employee ID #2,
   Project ID, Days worked.

## Input format

```
EmpID, ProjectID, DateFrom, DateTo
143, 12, 2013-11-01, 2014-01-05
218, 10, 2012-05-16, NULL
```

`DateTo` can be `NULL` (or empty), which means today.

## Running

### Backend

    cd employee_service
    ./mvnw spring-boot:run

Runs on `http://localhost:8080`. Quick check:

    curl -F "file=@data.csv" http://localhost:8080/api/employees/upload

### Flutter app

    cd flutter_app
    flutter pub get
    flutter run

On the Android emulator the backend is reachable at `http://10.0.2.2:8080`
instead of `localhost`.

## API

`POST /api/employees/upload` (multipart, field `file`)

    {
      "empId1": 143,
      "empId2": 218,
      "totalDays": 214,
      "commonProjects": [{ "projectId": 12, "daysWorked": 214 }]
    }

## Notes

- A common project is one where both employees worked in overlapping periods.
- The best pair is the one with the largest sum of overlapping days across
  all their common projects.
- Overlapping intervals of one employee in the same project are merged first,
  so days are not counted twice.
- Several date formats are supported: `yyyy-MM-dd`, `yyyy/MM/dd`,
  `dd.MM.yyyy`, `dd/MM/yyyy`, `MM/dd/yyyy`, `dd-MM-yyyy`, ISO date-time.
  Formats are tried in this order, so an ambiguous date like `03/04/2013`
  is read as 3 April.
- If no pair has any overlap, the app shows "no common projects".

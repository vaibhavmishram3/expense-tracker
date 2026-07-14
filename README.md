# ExpenseTrackerProMax

ExpenseTrackerProMax is a Java Swing desktop app for tracking personal expenses, budgets, reports, and account settings.

## Features

- Sign in and register users
- Add, edit, delete, and filter expenses
- Set category-based or overall budgets
- View spending statistics and charts
- Export expense data to CSV and PDF
- Switch between dark and light themes

## Requirements

- JDK 17 or newer recommended
- Windows, macOS, or Linux with a Java runtime available on `PATH`

## Run Locally

From the project root in PowerShell:

```powershell
Set-Location 'd:\Resume Projects\expense-tracker'
$sources = Get-ChildItem -Recurse src -Filter *.java | ForEach-Object { $_.FullName }
javac -d bin $sources
java -cp bin Main
```

## Project Structure

- `src/Main.java` - application entry point
- `src/dao/` - file-backed data access objects
- `src/model/` - expense, budget, and user models
- `src/theme/` - theme and color helpers
- `src/ui/` - Swing panels and frames
- `src/utils/` - charting and export utilities
- `data/` - text files used for persistence
- `exports/` - generated CSV, PDF, and chart files
- `bin/` - compiled `.class` files

## Data Files

The app stores local data in the `data/` folder and creates missing directories automatically on startup.

## Notes

- The first launch may create sample output files in `exports/`.
- If you change the source code, recompile before running the app again.
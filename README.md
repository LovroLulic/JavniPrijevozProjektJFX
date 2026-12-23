# Public Transport Tracker

A JavaFX desktop app for managing public transport vehicles and routes.
I made it for my Java course at TVZ. The app itself is in Croatian.

<!-- screenshots go here -->

## What it does

- login screen, only the admin can add new data
- add buses, trams and routes, with input checks
- search routes by vehicle registration or station
- see all vehicles, electric ones and which are free
- shortest/longest route and newest/oldest vehicle
- backup and restore

## Run it

You need Java 25 and Maven.

```bash
git clone https://github.com/LovroLulic/JavniPrijevozProjektJFX.git
cd JavniPrijevozProjektJFX
mvn clean javafx:run
```

Or open it in IntelliJ and run `Launcher`.

## Login

For now the password field takes the user's email. These are demo users:

| Role | Username | Password |
| --- | --- | --- |
| admin | `llulic` | `llulic@tvz.hr` |
| user | `marko` | `marko.markovic@email.com` |

## How it's built

- `controllers` - JavaFX screens (layouts are in FXML)
- `services` - vehicles, routes, users, saving and backup
- `entities` - vehicles, routes, ticket prices, users
- `utils` - input checks and dialogs

Data is saved in JSON files using Jackson.

## TODO

- [ ] real passwords instead of email login
- [ ] save the bus engine type
- [ ] move the data to a database
- [ ] tests

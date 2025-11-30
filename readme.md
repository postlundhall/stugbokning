# Stugbokningssystem

Ett enkelt REST API för att boka stugor, byggt med Maven, Spring Boot och Java.

## Funktioner
- Autentisering
- Hämta alla stugor
- Hämta alla bokningar
- Boka en stuga 
- Prisberäkning
- Konflikthantering vid dubbelbokning med förslag på alternativt datum
- Datalagring (H2-databas)

## Projektstruktur

```
Stugbokning/
├── config/          # Säkerhetskonfiguration och datainitialering
├── controller/      # REST API endpoints
├── dto/            # Data Transfer Objects
├── model/          # Entitetsklasser (Cabin, Booking)
├── repository/     # JPA repositories
└── StugbokningApplication.java
```

## Teknisk stack
- Java 21+
- Spring Boot 4.x
- Spring Security med HTTP Basic Authentication
- Spring Data JPA
- H2 Database
- Maven
- Lombok

## Komma igång

### Installation och start
```bash
git clone https://github.com/postlundhall/stugbokning.git
cd Stugbokning
./mvnw spring-boot:run
```
Om `./mvnw` inte körs, kör först:
```bash
chmod +x mvnw
```
Applikationen startar på `http://localhost:8080`

## Testning

### Testanvändare
Systemet har två fördefinierade användare:

- **Admin:** `admin` / `admin123` (kan se alla bokningar)
- **Användare:** `user` / `user123`

### API Endpoints
- Get alla stugor: get till "/api/cabins".
- Get alla bokningar: get till "/api/bookings"
- Lägg till bokning: post till "/api/bookings"
### API-test
Http-fil finns för att testa API. 
Från projektroten i din IDE, navigera till <code>src/main/resources/api-tests.http</code>. 
Öppna filen och kör något av filens förberedda requests. 
Till exempel:
```bash
GET http://localhost:8080/api/cabins
Authorization: Basic user user123123
Accept: application/json
```
Det går också bra att skapa egna, eller att modifiera befintliga requests.


### H2 Databas

Data sparas i D<code>/data/</code>.

H2-Databaskonsolen är tillgänglig på:
```
http://localhost:8080/h2-console
```

Anslutning:
- **JDBC URL:** `jdbc:h2:file:./data/stugdb`
- **Username:** `sa`
- **Password:** *(lämna tomt)*

### Testa i webbläsare
Innehållet går också att beskåda i webbläsare.
1. Besök `http://localhost:8080/login` för att logga in
2. Logga in med `admin` / `admin123`, eller `user` / `user123`
3. Du omdirigeras till `/api/cabins`
4. Navigera till /api/bookings för att se alla bokningar med admininloggning.

## Validering och felhantering

Systemet hanterar:
- **Dubbelbokning:** Meddelar konflikt, med förslag på nästa lediga datum
- **Ogiltigt datumintervall:** Validerar att slutdatum är efter startdatum
- **För många gäster:** Kontrollerar att antal gäster inte överstiger stugutrymme
- **Obefintlig stuga:** HTTP 404 Not Found

## Kontakt

Vid frågor, kontakta patrik.ostlund.hall@gmail.com
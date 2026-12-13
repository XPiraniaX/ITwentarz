# ITwentarz

Aplikacja internetowa do ewidencji sprzętu IT, pracowników i działów oraz rejestrowania wydań i zwrotów.
Projekt na zlecenie ZLEC-5-2026 (temat 12), zespół Inf-Pol, przedmiot Projekt Biznesowy, Politechnika Krakowska.

## Co potrafi

- dodawanie, przeglądanie i edycja sprzętu (nazwa, kategoria, numer inwentarzowy, numer seryjny, data zakupu, koniec gwarancji)
- lista pracowników i działów
- wydanie wolnego urządzenia pracownikowi i jego zwrot ze stanem technicznym
- historia przekazań i zwrotów każdego urządzenia
- protokół przekazania w PDF
- blokada wydania jednego urządzenia dwóm osobom naraz (w aplikacji i w bazie danych)

## Technologia

Java 21, Spring Boot 3.4.1, Thymeleaf, PostgreSQL 16, Flyway, OpenPDF 2.0.3.

## Instrukcja uruchomienia

### Potrzebne programy

- Java 21 (JDK)
- Maven 3.9 albo nowszy
- PostgreSQL 16 albo Docker

### 1. Baza danych

**Wariant A, Docker.** W katalogu projektu:

```
docker compose up -d
```

**Wariant B, własny PostgreSQL.** Utwórz użytkownika i bazę:

```sql
CREATE USER ewidencja WITH PASSWORD 'ewidencja';
CREATE DATABASE ewidencja OWNER ewidencja;
```

Tabele i dane testowe tworzą się same przy pierwszym uruchomieniu aplikacji (Flyway, pliki w `src/main/resources/db/migration`).

### 2. Uruchomienie aplikacji

```
mvn spring-boot:run
```

albo zbudowanie pliku jar i uruchomienie:

```
mvn package
java -jar target/ewidencja-sprzetu-1.0.0.jar
```

Aplikacja działa pod adresem http://localhost:8080

### 3. Logowanie

| Login | Hasło |
| --- | --- |
| admin | admin123 |

To domyślne dane demonstracyjne. Login i hasło można zmienić zmiennymi `ADMIN_LOGIN` i `ADMIN_HASLO`.

### Ustawienia (opcjonalnie)

Domyślne wartości można zmienić zmiennymi środowiskowymi:

| Zmienna | Domyślnie |
| --- | --- |
| `DB_URL` | `jdbc:postgresql://localhost:5432/ewidencja` |
| `DB_USER` | `ewidencja` |
| `DB_PASSWORD` | `ewidencja` |
| `ADMIN_LOGIN` | `admin` |
| `ADMIN_HASLO` | `admin123` |

## Testy

Testy używają osobnej bazy `ewidencja_test`, którą czyszczą i budują od nowa. Nie wskazuj tu bazy z danymi, bo zostanie usunięta.

```sql
CREATE DATABASE ewidencja_test OWNER ewidencja;
```

Adres tej bazy można zmienić zmienną `DB_TEST_URL`.

```
mvn test
```

Sprawdzają między innymi: blokadę ponownego wydania (także dwa wydania w tej samej chwili), zwrot niewydanego urządzenia, wymagane pola, unikalność numeru inwentarzowego, generowanie PDF oraz czas wyszukiwania historii (poniżej 0,5 s dla każdego z 70 urządzeń).

## Dane testowe

4 działy, 35 pracowników, 70 urządzeń, około 130 przekazań w historii (z czego 40 aktywnych).

## Struktura bazy danych

| Tabela | Zawartość |
| --- | --- |
| `dzial` | działy firmy |
| `pracownik` | pracownicy, każdy należy do jednego działu |
| `sprzet` | urządzenia z unikalnym numerem inwentarzowym i seryjnym |
| `przekazanie` | wydania i zwroty; puste `data_zwrotu` oznacza, że urządzenie jest u pracownika |

Indeks `ux_przekazanie_aktywne_sprzet` (unikalny, tylko dla wierszy bez daty zwrotu) nie pozwala zapisać drugiego aktywnego przekazania tego samego urządzenia.

## Struktura kodu

```
src/main/java/pl/infpol/ewidencja
├── model          encje: Sprzet, Pracownik, Dzial, Przekazanie
├── repozytorium   zapytania do bazy
├── serwis         reguły wydawania i zwrotu, protokół PDF
├── kontroler      obsługa stron
└── konfiguracja   logowanie administratora
```

## Dokumentacja

- [Instrukcja użytkownika](docs/instrukcja-uzytkownika.md)
- [Przykładowy protokół przekazania](docs/przykladowy-protokol-przekazania.pdf)

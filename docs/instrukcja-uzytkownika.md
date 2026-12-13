# ITwentarz — instrukcja użytkownika

ITwentarz służy do ewidencjonowania sprzętu IT oraz rejestrowania jego wydań i zwrotów. Po zalogowaniu (domyślnie login `admin`, hasło `admin123`) po lewej stronie znajduje się menu z logo **ITwentarz**: Pulpit, Sprzęt, Pracownicy, Działy i Historia przekazań, a także przycisk **Wydaj sprzęt**.

## Pulpit

Pokazuje, ile urządzeń jest w ewidencji, ile jest wolnych, ile wydanych i ilu gwarancja kończy się w ciągu 60 dni. Niżej jest lista ostatnich wydań i zwrotów. Kliknięcie kafelka otwiera przefiltrowaną listę sprzętu.

![Pulpit](zrzuty/02_pulpit.png)

## Dodanie pracownika

1. Menu **Pracownicy**, przycisk **Dodaj pracownika**.
2. Wpisz imię i nazwisko, wybierz dział. Stanowisko i e-mail są opcjonalne.
3. Kliknij **Zapisz**.

Nowy dział dodasz w menu **Działy** (tam też zmienisz nazwę istniejącego).

![Nowy pracownik](zrzuty/03_nowy_pracownik.png)

## Dodanie sprzętu

1. Menu **Sprzęt**, przycisk **Dodaj sprzęt**.
2. Uzupełnij wszystkie pola oznaczone gwiazdką. Numer inwentarzowy i seryjny muszą być unikalne.
3. Kliknij **Zapisz**. Jeśli czegoś brakuje, system podświetli pole i napisze, co poprawić.

![Nowy sprzęt](zrzuty/05_nowy_sprzet.png)

## Wyszukiwanie sprzętu

Na liście sprzętu wpisz fragment nazwy, numeru inwentarzowego lub seryjnego, wybierz kategorię albo status (wolne lub wydane) i kliknij **Filtruj**. W kolumnie Status widać, kto ma urządzenie. Daty gwarancji, które już minęły, są na czerwono.

![Lista sprzętu](zrzuty/07_lista_wolne.png)

## Wydanie sprzętu

1. Kliknij **Wydaj sprzęt** w menu albo **Wydaj** przy urządzeniu na liście.
2. Wybierz wolne urządzenie (na liście są tylko wolne) i pracownika.
3. Kliknij **Wydaj i przygotuj protokół**.

![Wydanie](zrzuty/08_wydanie.png)

Po wydaniu otwiera się strona przekazania z przyciskiem **Pobierz protokół PDF**. Protokół zawiera dane urządzenia, pracownika, datę wydania i miejsca na podpisy.

![Wydano](zrzuty/09_wydano.png)

Jeśli ktoś w międzyczasie wydał to samo urządzenie (na przykład w drugiej karcie przeglądarki), system odmówi i pokaże komunikat.

![Blokada](zrzuty/10_blokada.png)

## Karta urządzenia i historia

Kliknij numer inwentarzowy, żeby zobaczyć kartę urządzenia: dane, aktualnego użytkownika i pełną historię przekazań z datami, stanem przy zwrocie i uwagami.

![Karta urządzenia](zrzuty/11_sprzet_wydany.png)

## Zwrot sprzętu

1. Na karcie urządzenia kliknij **Zarejestruj zwrot** (albo **Zwrot** na liście sprzętu).
2. Zaznacz stan: sprawne, uszkodzone albo do serwisu. W uwagach możesz opisać usterki.
3. Kliknij **Zapisz zwrot**. Urządzenie od razu jest znowu wolne.

![Zwrot](zrzuty/12_zwrot.png)

![Po zwrocie](zrzuty/13_po_zwrocie.png)

## Historia przekazań

Menu **Historia przekazań** pokazuje wszystkie wydania i zwroty od najnowszych. Z każdego wpisu można pobrać protokół PDF.

## Wylogowanie

Na dole menu kliknij **Wyloguj**.

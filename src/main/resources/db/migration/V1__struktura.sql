-- Struktura relacyjnej bazy danych systemu ewidencji sprzętu

CREATE TABLE dzial (
    id      BIGSERIAL PRIMARY KEY,
    nazwa   VARCHAR(100) NOT NULL UNIQUE
);

CREATE TABLE pracownik (
    id          BIGSERIAL PRIMARY KEY,
    imie        VARCHAR(60)  NOT NULL,
    nazwisko    VARCHAR(80)  NOT NULL,
    stanowisko  VARCHAR(100),
    email       VARCHAR(120) UNIQUE,
    dzial_id    BIGINT NOT NULL REFERENCES dzial (id)
);

CREATE TABLE sprzet (
    id                  BIGSERIAL PRIMARY KEY,
    nazwa               VARCHAR(150) NOT NULL,
    kategoria           VARCHAR(20)  NOT NULL
        CHECK (kategoria IN ('LAPTOP', 'MONITOR', 'AKCESORIUM', 'INNE')),
    numer_inwentarzowy  VARCHAR(30)  NOT NULL UNIQUE,
    numer_seryjny       VARCHAR(60)  NOT NULL UNIQUE,
    data_zakupu         DATE         NOT NULL,
    koniec_gwarancji    DATE         NOT NULL,
    CHECK (koniec_gwarancji >= data_zakupu)
);

CREATE TABLE przekazanie (
    id                BIGSERIAL PRIMARY KEY,
    sprzet_id         BIGINT NOT NULL REFERENCES sprzet (id),
    pracownik_id      BIGINT NOT NULL REFERENCES pracownik (id),
    data_wydania      TIMESTAMP NOT NULL,
    data_zwrotu       TIMESTAMP,
    stan_przy_zwrocie VARCHAR(20)
        CHECK (stan_przy_zwrocie IN ('SPRAWNE', 'USZKODZONE', 'DO_SERWISU')),
    uwagi             VARCHAR(500),
    CHECK (data_zwrotu IS NULL OR data_zwrotu >= data_wydania),
    CHECK ((data_zwrotu IS NULL) = (stan_przy_zwrocie IS NULL))
);

-- Blokada w bazie: jedno urządzenie może mieć tylko jedno aktywne (niezwrócone) przekazanie
CREATE UNIQUE INDEX ux_przekazanie_aktywne_sprzet
    ON przekazanie (sprzet_id) WHERE data_zwrotu IS NULL;

-- Szybkie wyszukiwanie historii przekazań urządzenia (wymaganie: poniżej 0,5 s)
CREATE INDEX ix_przekazanie_sprzet_data ON przekazanie (sprzet_id, data_wydania DESC);
CREATE INDEX ix_przekazanie_pracownik ON przekazanie (pracownik_id);
CREATE INDEX ix_pracownik_dzial ON pracownik (dzial_id);

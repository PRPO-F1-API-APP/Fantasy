# ADR-003: PostgreSQL in Liquibase

- **Status:** sprejeto, shema je izvedena, storitev baze še ne uporablja
- **Datum:** 31. 12. 2026

## Kontekst

Podatki so zdaj v pomnilniku in se ob ponovnem zagonu izgubijo. Potrebujemo trajno shrambo za igralce, napovedi in rezultate dirk.

Podatki so med seboj povezani, pravila pa morajo držati tudi ob sočasnih zahtevah: uporabniško ime je enolično, igralec lahko za dirko odda samo eno napoved, rezultat dirke se vnese enkrat. Shema baze mora biti enaka pri vseh razvijalcih, v testih in v oblaku.

PostgreSQL v Dockerju in Liquibase zahtevajo tudi navodila predmeta.

## Odločitev

Uporabimo PostgreSQL. Lokalno ga zaženemo z [docker-compose.yml](../../deployment/docker-compose.yml). Baza pripada samo storitvi Fantasy; druge storitve do podatkov dostopajo prek API-ja.

Shemo določa Liquibase. Spremembe so v modulu `fantasy-persistance`, začetna datoteka je `db/changeLog.xml`, izvedejo pa se ob zagonu aplikacije. Hibernate sheme ne ustvarja in ne spreminja.

## Posledice

Dobre:

- Podatki ostanejo tudi po ponovnem zagonu.
- Pravila o enoličnosti lahko z omejitvami zagotovi baza, ne le koda.
- Zgodovina sheme je v Gitu, nova baza pa se vzpostavi sama.

Slabe in omejitve:

- Za zagon bo potrebna baza, za lokalni razvoj torej Docker.
- Testi, ki zaženejo Quarkus, bodo potrebovali svojo bazo, tudi v GitHub Actions.
- Že izvedene spremembe v Liquibase ne smemo popravljati, ampak dodamo novo.
- Entitete in shemo moramo ročno usklajevati.

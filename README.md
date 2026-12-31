# Fantasy

Mikrostoritev za fantasy ligo Formule 1. Igralci pred dirko napovedo prve tri dirkače, po dirki pa storitev napovedi oceni in točke prišteje na sezonsko lestvico.

Je del aplikacije [F1](https://github.com/PRPO-F1-API-APP), projekta pri predmetu Postopki razvoja programske opreme (PRPO), UL FRI, 2026/27.

> **Stanje:** REST API deluje, podatki pa so še v pomnilniku in se ob ponovnem zagonu izgubijo. Tabele v PostgreSQL ob zagonu že ustvari Liquibase, storitev pa jih še ne uporablja.

## Lastništvo

Za Fantasy skrbi Mark Sitar ([@Sitko75](https://github.com/Sitko75)).

Fantasy je lastnik podatkov o igralcih lige, napovedih, točkah in lestvici. Podatki o dirkah in dirkačih pripadajo [Agregatorju](https://github.com/PRPO-F1-API-APP/Agregator), ki po dirki sporoči prve tri (povezava še ni izvedena).

## Zagon

Potrebuješ Javo 25 in Docker. Maven je vključen kot Maven Wrapper; v ukazni vrstici Windows namesto `./mvnw` uporabi `mvnw.cmd`.

```bash
docker compose -f deployment/docker-compose.yml up -d   # PostgreSQL na localhost:5432
./mvnw quarkus:dev                                      # razvojni način
```

API je na voljo na `http://localhost:8080/api/v1`. Baza mora teči že pred zagonom, ker Liquibase takrat ustvari oziroma posodobi tabele.

Pakiranje in zagon brez razvojnega načina (tudi tu mora baza teči):

```bash
./mvnw package
java -jar fantasy-api/target/quarkus-app/quarkus-run.jar
```

## Testi

```bash
./mvnw verify
```

Za teste mora teči Docker: Quarkus v njem sam zažene začasno bazo PostgreSQL, zato baze iz `docker-compose.yml` ne potrebujejo in je ne spreminjajo.

Teste (JUnit, Mockito, REST Assured) ob vsakem pushu in PR-ju požene tudi GitHub Actions.

## API

Poti so relativne na `/api/v1`. Celotna pogodba je v [openapi.yaml](fantasy-api/src/main/resources/META-INF/openapi.yaml).

| Metoda | Pot | Opis |
|---|---|---|
| GET | `/igralci` | vsi igralci |
| POST | `/igralci` | ustvari igralca |
| GET | `/igralci/{igralecId}` | en igralec |
| GET | `/dirke/{dirkaId}/napovedi` | vse napovedi za dirko |
| POST | `/dirke/{dirkaId}/napovedi` | odda napoved prvih treh |
| POST | `/dirke/{dirkaId}/rezultat` | vnese rezultat in preračuna točke (namenjeno Agregatorju) |
| GET | `/lestvica` | sezonska lestvica |

Primer napovedi za igralca z ID 1:

```bash
curl -X POST http://localhost:8080/api/v1/dirke/brazil-2026/napovedi \
  -H "Content-Type: application/json" \
  -d '{"igralecId": 1, "p1": "VER", "p2": "NOR", "p3": "LEC", "dvojnoMesto": "P1"}'
```

## Točkovanje

| Napovedani dirkač | Točke |
|---|---|
| na pravem mestu | 10 |
| med prvimi tremi, a na drugem mestu | 5 |
| ni med prvimi tremi | 0 |

Igralec lahko z `dvojnoMesto` izbere eno mesto, na katerem se točke podvojijo. Največ je torej 40 točk na dirko.

Primer: pri napovedi VER, NOR, LEC s podvojenim P1 in rezultatu VER, LEC, HAM dobi igralec 20 + 0 + 5 = 25 točk.

Za vsako dirko lahko odda eno napoved, in to le, dokler rezultat še ni vnesen.

## Zgradba

| Modul | Vsebina |
|---|---|
| `fantasy-persistance` | entitete JPA, dostop do baze in shema (Liquibase) |
| `fantasy-services` | poslovna logika (za zdaj prazen, logika je še v `fantasy-api`) |
| `fantasy-api` | REST API in pogodba OpenAPI |

Vmesniki in modeli API-ja se ob gradnji ustvarijo iz `openapi.yaml`. Generirane kode ne spreminjaj; popravi pogodbo in znova zaženi gradnjo.

Shemo baze določajo datoteke v [db/changelog](fantasy-persistance/src/main/resources/db/changelog). Že združenih sprememb ne popravljaj; dodaj nov `changeSet`.

## Dokumentacija

- [ADR-001: najprej pogodba OpenAPI](docs/adr/001-openapi-najprej.md)
- [ADR-002: delitev na module](docs/adr/002-delitev-na-module.md)
- [ADR-003: PostgreSQL in Liquibase](docs/adr/003-postgresql-in-liquibase.md)
- [ADR-004: repozitoriji Panache](docs/adr/004-panache-repozitoriji.md)
- [C4: kontekst](docs/c4/kontekst.md)
- [C4: komponente](docs/c4/komponente.md)
- [Pogodba OpenAPI](fantasy-api/src/main/resources/META-INF/openapi.yaml)

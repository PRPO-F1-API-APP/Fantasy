# C4: komponente storitve Fantasy

Diagram kaže glavne dele aplikacije Fantasy in njeno bazo. Prikazuje načrtovano stanje; kaj že obstaja, je v tabeli spodaj.

```mermaid
flowchart TB
    odjemalca["<b>Frontend in Agregator</b><br/>[sistema]"]

    subgraph app["Aplikacija Fantasy [Java 25, Quarkus]"]
        viri["<b>REST viri</b><br/>[fantasy-api]<br/>sprejmejo zahteve in preslikajo modele"]
        storitev["<b>FantasyService</b><br/>[fantasy-services]<br/>pravila za napovedi, točkovanje in lestvica"]
        repozitoriji["<b>Repozitoriji</b><br/>[fantasy-persistance, Panache]<br/>poizvedbe in shranjevanje entitet"]
        liquibase["<b>Liquibase</b><br/>[fantasy-persistance]<br/>ob zagonu posodobi shemo"]
    end

    baza[("<b>Baza Fantasy</b><br/>[PostgreSQL]<br/>igralci, napovedi, rezultati")]

    odjemalca -->|"HTTP/JSON"| viri
    viri -->|kliče| storitev
    storitev -->|uporablja| repozitoriji
    repozitoriji -->|"bere in piše [JDBC]"| baza
    liquibase -->|"ustvari tabele [JDBC]"| baza

    classDef komponenta fill:#1168bd,stroke:#0b4884,color:#ffffff
    classDef shramba fill:#08427b,stroke:#052e56,color:#ffffff
    classDef drugi fill:#6b6b6b,stroke:#4a4a4a,color:#ffffff
    class viri,storitev,repozitoriji,liquibase komponenta
    class baza shramba
    class odjemalca drugi
```

| Del | Stanje |
|---|---|
| REST viri | delujejo |
| `FantasyService` | deluje, vendar je še v `fantasy-api` in podatke hrani v pomnilniku |
| Repozitoriji | še ne obstajajo; pripravljena je entiteta `IgralecEntiteta` |
| Liquibase | deluje; ob zagonu ustvari tabele `igralec`, `napoved` in `rezultat_dirke` |
| Baza | pripravljena v [docker-compose.yml](../../deployment/docker-compose.yml), tabele obstajajo, `FantasyService` pa jih še ne uporablja |

Razlogi za tako zgradbo so v [ADR-002](../adr/002-delitev-na-module.md), [ADR-003](../adr/003-postgresql-in-liquibase.md) in [ADR-004](../adr/004-panache-repozitoriji.md).

# C4: kontekst storitve Fantasy

Diagram kaže, kdo uporablja Fantasy in s katerimi sistemi se povezuje. Prikazuje načrtovano stanje; povezavi s frontendom in Agregatorjem še nista izvedeni.

```mermaid
flowchart TB
    igralec["<b>Igralec</b><br/>[oseba]<br/>napoveduje prve tri in spremlja lestvico"]

    frontend["<b>Frontend</b><br/>[sistem]<br/>spletni vmesnik aplikacije F1"]
    agregator["<b>Agregator</b><br/>[sistem]<br/>uvozi, hrani in ponudi podatke o F1"]
    fantasy["<b>Fantasy</b><br/>[naš sistem]<br/>igralci, napovedi, točke in lestvica"]

    igralec -->|uporablja| frontend
    frontend -->|"ustvari igralca, odda napoved,<br/>bere lestvico [HTTP/JSON]"| fantasy
    agregator -->|"pošlje prve tri po dirki [HTTP/JSON]"| fantasy

    classDef oseba fill:#08427b,stroke:#052e56,color:#ffffff
    classDef nas fill:#1168bd,stroke:#0b4884,color:#ffffff
    classDef drugi fill:#6b6b6b,stroke:#4a4a4a,color:#ffffff
    class igralec oseba
    class fantasy nas
    class frontend,agregator drugi
```

Smer puščice pove, kdo začne klic. Fantasy sam ne kliče nobene druge storitve: na rezultat dirke čaka, dokler ga Agregator ne pošlje na `POST /dirke/{dirkaId}/rezultat`.

Notranja zgradba je v [diagramu komponent](komponente.md).

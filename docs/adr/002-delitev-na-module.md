# ADR-002: Delitev na tri Mavenove module

- **Status:** sprejeto, premik poslovne logike še ni izveden
- **Datum:** 15. 12. 2026

## Kontekst

Storitev je bila najprej en Mavenov modul. Z bazo dobi še entitete in repozitorije. Če bi bilo vse skupaj, bi lahko REST viri neposredno uporabljali bazo, poslovna logika pa bi postala odvisna od oblike API-ja.

## Odločitev

Projekt razdelimo na tri module:

| Modul | Vsebina | Odvisen od |
|---|---|---|
| `fantasy-persistance` | entitete JPA, repozitoriji, shema baze | – |
| `fantasy-services` | poslovna logika: pravila za napovedi, točkovanje, lestvica | `fantasy-persistance` |
| `fantasy-api` | pogodba OpenAPI, REST viri, zagon aplikacije | `fantasy-services` |

Odvisnosti gredo samo v eno smer. Poslovna logika ne pozna modelov, generiranih iz OpenAPI; med njimi in razredi storitve preslikuje `fantasy-api`.

Vsi moduli so še vedno ena aplikacija, ki se zažene in namesti kot celota.

## Posledice

Dobre:

- Maven prepreči odvisnost v napačno smer, na primer uporabo REST vira v poslovni logiki.
- Poslovno logiko lahko testiramo brez REST-a in brez baze.
- Sprememba API-ja ne spremeni nujno tabel in obratno.

Slabe in omejitve:

- Potrebna je dodatna koda za preslikavo med modeli API-ja, razredi storitve in entitetami.
- Modula brez Quarkusovega vtičnika potrebujeta indeks Jandex, da Quarkus v njiju najde zrna CDI in entitete.
- `FantasyService` je še v `fantasy-api` in uporablja generirane modele. Pred premikom v `fantasy-services` mora dobiti svoje razrede, sicer nastane krožna odvisnost.


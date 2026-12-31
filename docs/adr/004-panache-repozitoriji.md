# ADR-004: Dostop do podatkov z repozitoriji Panache

- **Status:** sprejeto, še ni izvedeno
- **Datum:** 31. 12. 2026

## Kontekst

Poslovna logika mora brati in shranjevati igralce, napovedi in rezultate. Večina poizvedb je preprostih, na primer iskanje po ID-ju ali po dirki. Poslovno logiko želimo testirati z Mockitom, brez baze.

Repozitorij z uporabo Panache zahtevajo tudi navodila predmeta.

## Odločitev

Za vsako entiteto naredimo repozitorij, ki implementira `PanacheRepository`. Repozitoriji so zrna CDI v modulu `fantasy-persistance`, storitev pa jih dobi z `@Inject`.

Entitete ostanejo navadni razredi JPA in ne razširjajo `PanacheEntity`. Poizvedbe so samo v repozitorijih, transakcije pa določa poslovna logika, ker en vnos rezultata spremeni več napovedi in skupne točke igralcev hkrati.

## Posledice

Dobre:

- Osnovnih operacij, kot so `findById`, `listAll` in `persist`, ne pišemo sami.
- V testih storitve repozitorij zamenjamo z Mockitovim nadomestkom.
- Vse poizvedbe za eno entiteto so na enem mestu.

Slabe in omejitve:

- Koda za dostop do podatkov je vezana na Quarkus.
- Poizvedbe so nizi, zato se napaka pokaže šele ob izvajanju. Zahtevnejše moramo testirati na pravi bazi.


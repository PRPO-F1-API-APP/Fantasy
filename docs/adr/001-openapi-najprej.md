# ADR-001: Najprej pogodba OpenAPI, nato koda

- **Status:** sprejeto
- **Datum:** 21. 11. 2026

## Kontekst

API storitve Fantasy bosta klicala frontend in Agregator, ki ju razvijajo drugi člani ekipe. Obliko zahtev in odgovorov morajo poznati, še preden je storitev končana, opis API-ja pa se ne sme razlikovati od kode.

## Odločitev

API najprej opišemo v [openapi.yaml](../../fantasy-api/src/main/resources/META-INF/openapi.yaml). Iz njega `openapi-generator-maven-plugin` (generator `jaxrs-spec`) ob vsaki gradnji ustvari vmesnike Jakarta REST in modele.

Razredi `*Resource` implementirajo generirane vmesnike. Generirane kode ne spreminjamo in je ne shranjujemo v Git.

## Posledice

Dobre:

- Sprememba API-ja je vidna kot sprememba ene datoteke, zato jo je v PR-ju lahko pregledati.
- Če se spremeni podpis operacije, se razred `*Resource` ne prevede, dokler ga ne uskladimo.
- Poti in modelov ne pišemo ročno.

Slabe in omejitve:

- Pred delom v razvojnem okolju je treba projekt enkrat zgraditi, sicer generirani razredi manjkajo.
- Metode vračajo modele neposredno, zato uspešen `POST` vrne 200 in ne 201.
- Prevajalnik ne preveri kod napak, kot sta 404 in 409. Da se ujemajo s pogodbo, moramo preveriti s testi.
- Generirani modeli so vezani na API, zato jih ne uporabljamo kot entitete (glej [ADR-002](002-delitev-na-module.md)).


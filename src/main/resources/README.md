
# Rush Hour

Java 21 és Maven használatával készült konzolos logikai játék, amelyben a játékos és a gépi ellenfél külön céljárművel rendelkezik.

## Követelmények

- Java 21
- IntelliJ IDEA vagy más Java IDE
- Maven

## Funkciók

- 6 soros, 12 oszlopos játéktábla.
- Járművek szabályos mozgatása.
- Játékos és véletlenszerű lépéseket végrehajtó AI.
- Külön kijárat az A és a B céljármű számára.
- Pálya betöltése és mentése fájlból.
- Győzelmek és ranglista tárolása H2 adatbázisban.
- JUnit 5 tesztek.
- JaCoCo kódlefedettség-mérés.
- Checkstyle kódstílus-ellenőrzés.

## Futtatás IntelliJ IDEA-ban

1. Nyisd meg a projektet.
2. Várd meg a Maven-függőségek betöltését.
3. Nyisd meg a `Main.java` fájlt.
4. Kattints jobb gombbal a `main()` metódusra.
5. Válaszd a `Run 'Main.main()'` lehetőséget.

## Maven build

A teljes build és a tesztek futtatása:

```bash
mvn clean verify
```

IntelliJ IDEA-ban ugyanez a Maven panelen a `clean`, majd a `verify` feladat futtatásával végezhető el.

## Tesztek

A tesztek a `src/test/java` mappában találhatók.

Futtatás IntelliJ IDEA-ban: jobb klikk egy tesztosztályon, majd `Run`.

## Kódlefedettség

A JaCoCo-jelentés a következő helyen található a build után:

```text
target/site/jacoco/index.html
```

## Adatbázis

A H2 adatbázis a `data` mappában tárolódik. Ez a mappa helyi adatokat tartalmaz, ezért nem szükséges a GitHubra feltölteni.

## Pályafájl

Az alapértelmezett pálya a `src/main/resources/board.txt` fájlban található.

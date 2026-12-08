---
sessionId: session-261205-010950-1d7d
---

# Requirements

### Prezentare generală și obiective
Scopul este implementarea completă a cerinței **7.9.3** în aplicația Jakarta EE `RosterLeagueJakartaEE`:
- Introducerea sistemului de punctaj pentru meciuri: **3 puncte** la victorie, **1 punct** la egalitate și **0 puncte** la înfrângere.
- Simularea unui turneu progresiv în **3 ligi** (`Champions League`, `UEFA Super Cup`, `FIFA International Cup`) cu **5 echipe** (`Real Madrid`, `Barcelona`, `Manchester United`, `Bayern Munchen`, `Juventus`) și **25 de jucători** (`P1`..`P25`).
- Acordarea bonusurilor salariale (`+30000`, `+20000`, `+10000`) pentru primele 3 echipe din fiecare ligă și eliminarea ultimei echipe între faze.
- Afișarea detaliată a meciurilor și a clasamentelor cu salariile actualizate ale jucătorilor.

### Domeniu de aplicare (Scope)
#### În scop (In Scope)
- Adăugarea punctajului pe `Team` și crearea entității `Match` pentru salvarea meciurilor și a scorurilor.
- Adăugarea celor 3 ligi, 5 echipe și 25 de jucători în `MainServlet.insertInfo()`, folosind ID-uri distincte pentru a păstra și datele inițiale ale aplicației.
- Simularea meciurilor fiecare-cu-fiecare: 10 meciuri în `Champions League` (5 echipe), 6 meciuri în `UEFA Super Cup` (4 echipe) și 3 meciuri în `FIFA International Cup` (3 echipe).
- Calculul clasamentului cu departajare după puncte, golaveraj și goluri marcate.
- Actualizarea salariilor jucătorilor pentru locurile 1–3 și mutarea echipelor calificate în liga următoare.
- Afișarea rezultatelor în `MainServlet` conform formatului cerut.

#### În afara scopului (Out of Scope)
- Modificarea sau ștergerea datelor inițiale din `MainServlet` (`L1..L4`, `T1..T10`, `P1..P28`).
- Crearea unei interfețe grafice HTML/JSF; afișarea rămâne `text/plain` în `MainServlet`.

### Cerințe funcționale
1. **Punctaj meci:** La fiecare meci între două echipe, echipa cu scor mai mare primește 3 puncte, adversarul 0 puncte; la egalitate ambele primesc 1 punct.
2. **Date inițiale ale turneului:**
   - 3 ligi (`Soccer`): `Champions League`, `UEFA Super Cup`, `FIFA International Cup`.
   - 5 echipe în `Champions League`: `Real Madrid`, `Barcelona`, `Manchester United`, `Bayern Munchen`, `Juventus`.
   - Câte 5 jucători per echipă, cu numele `"P1"` .. `"P25"` și salarii inițiale aleatoare în intervalul `[1000, 10000]`.
3. **Progresia turneului:**
   - **Faza 1 (`Champions League`):** 5 echipe joacă 10 meciuri cu scoruri aleatoare. Primele 3 echipe primesc `+30000`, `+20000`, respectiv `+10000` la salariul fiecărui jucător; locul 5 este eliminat.
   - **Faza 2 (`UEFA Super Cup`):** Cele 4 echipe rămase joacă 6 meciuri (punctajul resetat pentru noul turneu). Primele 3 echipe primesc din nou `+30000`, `+20000`, `+10000` per jucător; locul 4 este eliminat.
   - **Faza 3 (`FIFA International Cup`):** Cele 3 echipe rămase joacă 3 meciuri (punctajul resetat pentru noul turneu). Primele 3 echipe primesc din nou `+30000`, `+20000`, `+10000` per jucător.
4. **Format afișare:**
   - Meciuri: `"team A":points - "team B":points - match:score`
   - Clasament după fiecare ligă: `"League name", place 1, "team A", player P1 - salary` (pentru fiecare echipă și fiecare jucător al ei).

# Technical Design

### Implementarea curentă
- `src/main/java/org/rosterleague/entities/Team.java` are o relație `@ManyToOne` către `League` și câmpul `private int score;` (fără getter/setter).
- `src/main/java/org/rosterleague/common/Request.java` și `src/main/java/org/rosterleague/ejb/RequestBean.java` gestionează operațiile JPA prin `EntityManager` (`em`) și `CriteriaBuilder` (`cb`).
- `src/main/java/org/rosterleague/servlet/MainServlet.java` apelează `ejbRequest.clearAllEntities()`, `insertInfo()`, `getSomeInfo()`, `getMoreInfo()`, `removeInfo()` în `doGet()`.
- `build.gradle` folosește `org.eclipse.persistence.jpa.modelgen.processor` pentru generarea metamodelului JPA (`Team_`, `Player_`, `League_`).

### Decizii cheie (Key Decisions)
1. **Mutarea echipelor între ligi + entitate `Match`:** Păstrăm relația `@ManyToOne` pe `Team`. La trecerea într-un turneu nou, echipele calificate sunt mutate în liga următoare (`team.setLeague(nextLeague)`, actualizând și colecțiile `league.dropTeam` / `league.addTeam`) și `team.setScore(0)`. Meciurile fiecărei ligi rămân salvate în entitatea `Match` legată de `League`, păstrând istoricul complet.
2. **Adăugare peste datele existente în `MainServlet`:** Păstrăm ligile `L1..L4`, echipele `T1..T10` și jucătorii `P1..P28` în `insertInfo()`, iar pentru cerința 7.9.3 folosim ID-uri distincte (`CL`, `USC`, `FIC`, `RM`, `BAR`, `MUN`, `BM`, `JUV`, `PL1..PL25`), cu numele jucătorilor setate la `"P1"`..`"P25"`.
3. **Departajare la egalitate de puncte:** Clasamentul unei ligi este calculat prin sortare descrescătoare după: (1) puncte acumulate în ligă, (2) golaveraj (`goluriMarcate - goluriPrimite` din entitățile `Match` ale ligii), (3) goluri marcate.

### Diagramă de arhitectură
```mermaid
graph LR
  Servlet["MainServlet"] -->|"playMatch / standings / reward / advance"| Bean["RequestBean (EJB)"]
  Bean -->|"actualizeaza score & league"| Team["Team"]
  Bean -->|"actualizeaza salary"| Player["Player"]
  Bean -->|"persist & query"| Match["Match"]
  Match -->|"@ManyToOne"| League["League"]
  Match -->|"@ManyToOne"| Team
```

### Modele de date și contracte
- **`Team.java`:**
  - `public int getScore()` / `public void setScore(int score)` / `public void addScore(int points)`
- **`Match.java` (nou):**
  - Câmpuri: `Long id` (`@GeneratedValue`), `League league` (`@ManyToOne`), `Team homeTeam` (`@ManyToOne`), `Team awayTeam` (`@ManyToOne`), `int homeScore`, `int awayScore`, `int homePoints`, `int awayPoints`.
- **`TeamDetails.java` & `MatchDetails.java`:**
  - `TeamDetails`: adaugă `private final int score;` și `getScore()`, păstrând și constructorul cu 3 parametri (`score = 0`) pentru compatibilitate.
  - `MatchDetails`: `homeTeamName`, `awayTeamName`, `homePoints`, `awayPoints`, `homeScore`, `awayScore`, cu `toString()` formatat ca `homeTeamName:homePoints - awayTeamName:awayPoints - match:homeScore-awayScore`.
- **Metode noi pe `Request` / `RequestBean`:**
  - `void playMatch(String leagueId, String team1Id, String team2Id, int score1, int score2)`
  - `List<MatchDetails> getMatchesOfLeague(String leagueId)`
  - `List<TeamDetails> getStandingsOfLeague(String leagueId)`
  - `void rewardTopTeamsInLeague(String leagueId)`
  - `void advanceTeamsToLeague(String fromLeagueId, String toLeagueId, int countToAdvance)`

### Structura fișierelor
- **Modificate:**
  - `src/main/java/org/rosterleague/entities/Team.java`
  - `src/main/java/org/rosterleague/common/TeamDetails.java`
  - `src/main/java/org/rosterleague/common/Request.java`
  - `src/main/java/org/rosterleague/ejb/RequestBean.java`
  - `src/main/java/org/rosterleague/servlet/MainServlet.java`
- **Adăugate:**
  - `src/main/java/org/rosterleague/entities/Match.java`
  - `src/main/java/org/rosterleague/common/MatchDetails.java`

### Riscuri și atenționări
- **Ordinea ștergerii în `clearAllEntities()`:** `DELETE FROM Match` trebuie executat *înainte* de `DELETE FROM Team` și `DELETE FROM League`, altfel apar excepții de constrângeri de chei străine.
- **Sincronizarea relației bidirecționale `League`–`Team`:** La mutarea unei echipe în liga următoare (`advanceTeamsToLeague`), trebuie actualizate atât `team.setLeague(nextLeague)`, cât și `oldLeague.dropTeam(team)` și `newLeague.addTeam(team)` pentru ca JPA cache să rămână consistent în aceeași tranzacție.

# Testing

### Abordare de validare
1. **Compilare și generare metamodel JPA:** Rularea `./gradlew build` verifică faptul că toate entitățile (`Team`, `Match`), DTO-urile și interfața `Request` compilează fără erori și că procesorul EclipseLink generează metamodelul fără conflicte.
2. **Verificarea fluxului în `MainServlet`:** La apelarea `GET /` (sau prin inspecția logicii din `doGet()`), se verifică:
   - Se creează exact 10 meciuri în `Champions League`, 6 meciuri în `UEFA Super Cup` și 3 meciuri în `FIFA International Cup`.
   - Punctele atribuite în fiecare `Match` respectă regula `3 / 1 / 0`.
   - Clasamentul este sortat descrescător după puncte, golaveraj și goluri marcate.
   - Primele 3 echipe din fiecare ligă primesc bonusurile `+30000`, `+20000`, `+10000` la salariul fiecărui jucător.
   - `clearAllEntities()` nu aruncă excepții de chei străine la re-rularea `MainServlet`.

### Scenarii cheie și cazuri limită
- **Egalitate de puncte:** Două echipe cu același punctaj sunt departajate de golaverajul calculat exclusiv din meciurile ligii curente.
- **Resetarea punctajului între ligi:** Punctele acumulate în `Champions League` nu se reportează în `UEFA Super Cup`, dar salariile acumulate ale jucătorilor se păstrează și cresc cumulativ dacă echipa termină din nou pe podium.
- **Meci invalid:** `playMatch` validează că ambele echipe există și sunt distincte (`!team1Id.equals(team2Id)`), iar scorurile sunt `>= 0`.

# Delivery Steps

###   Step 1: Actualizarea entităților JPA și a DTO-urilor
Entitățile `Team` și `Match`, împreună cu DTO-urile `TeamDetails` și `MatchDetails`, sunt pregătite pentru stocarea punctajului și a meciurilor.

- Adaugă getter/setter (`getScore()`, `setScore(int)`) și metoda helper `addScore(int)` pe câmpul existent `score` din `src/main/java/org/rosterleague/entities/Team.java`.
- Creează entitatea JPA `src/main/java/org/rosterleague/entities/Match.java` cu `@Id` autogenerat, relații `@ManyToOne` către `League` și cele două `Team` (`homeTeam`, `awayTeam`), plus `homeScore`, `awayScore`, `homePoints`, `awayPoints`.
- Actualizează `src/main/java/org/rosterleague/common/TeamDetails.java` cu câmpul `score` (și un constructor supraîncărcat cu `score = 0` implicit pentru compatibilitate cu apelurile existente).
- Creează DTO-ul `src/main/java/org/rosterleague/common/MatchDetails.java` cu numele echipelor, punctele obținute și scorul meciului, cu `toString()` în formatul `"team A":points - "team B":points - match:score`.

###   Step 2: Implementarea logicii de turneu în Request și RequestBean
Stratul EJB (`Request` și `RequestBean`) expune operațiile pentru simularea meciurilor, calcularea clasamentului cu departajare, acordarea bonusurilor salariale și mutarea echipelor calificate.

- Adaugă în `src/main/java/org/rosterleague/common/Request.java` și implementează în `src/main/java/org/rosterleague/ejb/RequestBean.java` metoda `playMatch(String leagueId, String team1Id, String team2Id, int score1, int score2)` care aplică regula 3/1/0, actualizează `Team.score` și persistă entitatea `Match`.
- Implementează în `RequestBean` metode pentru: `getMatchesOfLeague(String leagueId)`, `getStandingsOfLeague(String leagueId)` (sortare după puncte, apoi golaveraj și goluri marcate calculate din `Match`), `rewardTopTeamsInLeague(String leagueId)` (+30000 / +20000 / +10000 pe salariul fiecărui jucător al echipelor de pe locurile 1–3) și `advanceTeamsToLeague(String fromLeagueId, String toLeagueId, int countToAdvance)` (mută primele N echipe prin `setLeague` și resetează `score` la `0`).
- Actualizează `getTeam(...)` și `getTeamsOfLeague(...)` din `RequestBean` să transmită `team.getScore()` în `TeamDetails`.
- Actualizează `clearAllEntities()` din `RequestBean` să șteargă mai întâi `Match` (`DELETE FROM Match`) înainte de `Player`, `Team` și `League` pentru a evita erorile de chei străine.

###   Step 3: Popularea datelor și simularea celor 3 ligi în MainServlet
`MainServlet` creează cele 3 ligi noi, cele 5 echipe și cei 25 de jucători cu salarii aleatoare (peste datele inițiale) și rulează cele 3 faze ale turneului.

- Extinde `insertInfo()` din `src/main/java/org/rosterleague/servlet/MainServlet.java` cu ID-uri distincte: 3 ligi (`CL` - `Champions League`, `USC` - `UEFA Super Cup`, `FIC` - `FIFA International Cup`, sport `Soccer`), 5 echipe (`RM` - `Real Madrid`, `BAR` - `Barcelona`, `MUN` - `Manchester United`, `BM` - `Bayern Munchen`, `JUV` - `Juventus`) și 25 de jucători (`PL1`..`PL25`, cu numele `"P1"`..`"P25"` și salarii aleatoare între `1000` și `10000`).
- Adaugă o metodă helper în `MainServlet` pentru generarea meciurilor fiecare-cu-fiecare (`10` meciuri pentru 5 echipe în `Champions League`, `6` meciuri pentru 4 echipe în `UEFA Super Cup`, `3` meciuri pentru 3 echipe în `FIFA International Cup`) cu scoruri aleatoare.
- După fiecare ligă, apelează `rewardTopTeamsInLeague` și apoi `advanceTeamsToLeague` (`4` echipe în `UEFA Super Cup`, apoi `3` echipe în `FIFA International Cup`), eliminând ultima echipă.

###   Step 4: Afișarea rezultatelor și verificarea compilării
`MainServlet` afișează detaliile fiecărui meci și clasamentul complet cu jucătorii și salariile actualizate după fiecare ligă.

- Adaugă în `MainServlet.java` afișarea meciurilor din fiecare ligă în formatul exact `"team A":points - "team B":points - match:score`.
- Adaugă afișarea clasamentului după fiecare ligă în formatul `"League name", place k, "team X", player Pn - salary`, iterând peste echipele ordonate și jucătorii fiecărei echipe.
- Verifică compilarea proiectului cu `./gradlew build` (inclusiv generarea metamodelului JPA de către EclipseLink).
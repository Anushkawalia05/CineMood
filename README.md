# CineMood

CineMood is a React movie discovery site built around one practical question: **what should I watch right now?** It combines mood and runtime matching with a searchable TMDB catalogue, personal movie shelves, and community reviews.

## Start the project

Use Java 17+, MySQL 8+, Node.js, and the MySQL Connector/J jar in `backend/lib/`.

1. Copy `backend/.env.example` to `backend/.env.local` and fill in the local database and TMDB settings. Keep `.env.local` private; it is ignored by Git.
2. Start MySQL.
3. From the project folder, run `./backend/setup-local.sh`. It applies the MySQL schema, imports the bundled starter catalogue, and starts the Java API at `http://localhost:8080`.
4. In another terminal, run `npm install` (the first time) and `npm run dev`, then open the local Vite address.

`npm run lint` checks the frontend source and `npm run build` creates the production bundle. `./backend/run.sh` starts the Java console practical; it demonstrates JDBC CRUD, validation, collections, streams, genre reports, watched history, and CSV import/export.

## What the website includes

- Mood matching that considers genre, energy, and available time, plus a searchable movie discovery page.
- TMDB search/discovery with genre and rating filters, paginated infinite scrolling, and a six-hour MySQL response cache. Catalogue pages are imported into the project’s normalized movie and genre tables so saved items and reviews have database records.
- Movie details, trailer and legal viewing search links, and related recommendations.
- MySQL-backed accounts with password hashing, expiring bearer sessions, and account-specific favorites, watch-later, and watched lists. Accounts are active immediately after sign-up; this demo does not send verification emails.
- Community reviews with one review per user per movie, editable replacement, spoiler marking, helpful votes, report submission, and a moderation queue table.
- Feedback forms for ideas, bugs, and general experience, stored in MySQL and optionally linked to the signed-in account.
- Responsive layouts, keyboard focus styles, accessible labels, loading/error/empty states, and URL-based Discover filters.

## Database and Java practical

`backend/sql/schema.sql` defines the normalized relational model, keys, constraints, indexes, review summary view, stored procedure, function, cursor example, and trigger. `backend/sql/practice-queries.sql` has joins, grouping, subqueries, set operations, transactions, and DCL examples. The console app in `backend/src/cinemood/` demonstrates Java classes and records, JDBC, prepared statements, collections, streams, validation, file import/export, and a small producer-consumer exercise.

The assessment can demonstrate a complete path: browse a TMDB result, import it into MySQL, sign in, save it to a personal list, publish a review, and query the resulting records. Use the SQL scripts to explain the ER-to-relational conversion, keys, normalization, joins, views, and constraints.

## Local configuration

The backend reads settings from `backend/.env.local` when launched with `backend/run.sh`. Set these keys there:

- `CINEMOOD_DB_URL`, `CINEMOOD_DB_USER`, and `CINEMOOD_DB_PASSWORD`
- `TMDB_READ_ACCESS_TOKEN` and optionally `CINEMOOD_TMDB_REGION`
The TMDB catalogue reports a clear service error when its token is missing. Never paste secrets into source code, screenshots, class submissions, or Git commits.

## Data and service notes

TMDB supplies catalogue metadata and images; the project does not stream films. CineMood is not endorsed or certified by TMDB. The app shows its TMDB credit in the About page. The project’s starting movies remain available for the Java practical even if external services are unavailable.

This is an educational local demonstration. Accounts are not email-verified, so use it for class/demo purposes. Before public production use, add HTTPS, stronger abuse controls and rate limits, account recovery, a moderator interface, and a production-grade session/token storage strategy.

## Code map

- `src/pages/` contains the site screens.
- `src/components/` contains shared navigation, cards, and interface elements.
- `src/data/fallbackMovies.js` holds starter examples for the home and mood-match experiences.
- `src/services/cineMoodApi.js` connects the React app to the Java API.
- `src/hooks/useTmdbCatalog.js` handles TMDB search, catalogue pages, and infinite scroll.
- `src/contexts/AuthContext.jsx` and `LibraryContext.jsx` share account and saved-list state.
- `backend/src/cinemood/server/` contains the Java HTTP API; `service/` holds database and integration logic.
- `backend/sql/` contains the teaching schema and SQL practice queries.

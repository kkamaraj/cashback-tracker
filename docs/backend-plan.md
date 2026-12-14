# Plan: cloud catalog API and offer ingestion backend

**Recommendation:** publish a versioned, read-only catalog from a small Kotlin API on Google Cloud. A separate scheduled pipeline fills it with offers collected from issuer sites. The app keeps its bundled `catalog.json` as an offline fallback.

## 1. Constraints that shape the design

- **No issuer offers API:** issuer APIs aren't open to apps like this. Data has to be collected from public pages (card terms pages, rotating-category announcements) or bought from a data provider.
- **Personal offers aren't collectable:** merchant offers shown after login (Amex Offers, Chase Offers) are tied to each user's account. A backend can't collect them. Only a user-consented bank-account link could reach them, which is a much bigger project. Out of scope for v1.
- **Scraping needs a legal check:** read each issuer's terms and robots.txt before automating collection. Safest sources are public card pages and press announcements; a licensed card-data feed is the fallback.
- **Collected data can be wrong:** validate it and hold suspicious changes for human review. A wrong 5% rate is worse than a stale one.

## 2. Architecture

```
Cloud Scheduler ──► Ingestion jobs (Cloud Run Jobs, one per issuer)
                      │ fetch → store raw page in Cloud Storage
                      │ extract → normalize → validate
                      ▼
                 Staging tables ──► diff vs. live ──► review queue (small admin page)
                                                        │ approve / auto-approve if low risk
                                                        ▼
                 Postgres (Cloud SQL): cards, offers, catalog_versions
                                                        │
                 Catalog API (Cloud Run, Ktor) ◄── CDN (Cloud CDN, ETag caching)
                                                        ▲
                                                   Android app
```

- **Kotlin with Ktor:** same language as the app; catalog models can be shared as a small common module.
- **Cloud Run:** scales to zero, so it costs almost nothing until there are users. Postgres on Cloud SQL suits relational card and offer data.
- **Alternative:** the same design works on AWS (Lambda or Fargate, RDS, EventBridge).

## 3. Ingestion pipeline

Each issuer gets its own adapter, so one broken source doesn't stop the rest.

1. **Fetch:** download the page and save the raw HTML or PDF with a timestamp, so extraction can be replayed and debugged.
2. **Extract:** a per-issuer parser for stable pages; an LLM call for pages whose layout changes. Output must match a strict JSON schema or it is rejected.
3. **Normalize:** map categories onto `SpendCategory`, parse dates and cap text, give offers stable ids.
4. **Validate:** reject rates outside a sane range, end dates before start dates and unknown cards. Flag offers that appear, disappear or change by more than a set amount.
5. **Review:** flagged changes go to a review queue (small admin page). Unchanged data and trivial changes publish automatically.
6. **Publish:** write a new `catalog_version`. The API serves one immutable version, so the app never sees half-updated data.

Run daily. Rotating categories change quarterly, so also run a check just before each quarter starts.

## 4. API (v1, read-only, no login)

| Endpoint | Purpose |
|---|---|
| `GET /v1/catalog` | Full catalog (cards and offers). Returns `ETag` and `Last-Modified`; answers `304` when unchanged. |
| `GET /v1/cards` | Card list only, for the onboarding screen. |
| `GET /v1/offers?cardIds=a,b,c` | Offers for the user's cards, filterable by category and date. |
| `GET /v1/catalog/version` | Current version number and `asOf` date. |

- **Response shape:** same fields as today's `catalog.json` (`asOf`, `cards`, `offers`), so app changes are small.
- **Privacy:** the user's owned cards stay on the phone. The app downloads the whole (small) catalog and filters locally, so the server never learns which cards someone owns.
- **Later:** add Firebase Auth (anonymous first) only for features like wallet sync across devices or personal offers.

## 5. Android app changes

- Add an `ApiCardCatalogRepository` implementing the existing `CardCatalogRepository` interface; the screens don't change.
- Cache the last good response on the phone (file or Room) and revalidate with the ETag.
- Fall back to cache first, then to the bundled `catalog.json`, so the app works offline and when the server is down.
- Keep `asOf` visible in the UI so users can see how fresh the data is.

## 6. Phases

1. **Foundation:** GCP project, Postgres schema, and a Ktor API serving the current `catalog.json` data. Point the app at it to prove the whole path before any collection exists.
2. **First issuer:** fetch → extract → validate → publish pipeline for one issuer with a public offers page, plus the review queue.
3. **More issuers:** one adapter per issuer, with alerts when an adapter fails or returns far fewer offers than before.
4. **Operations:** monitoring, alerts, backups and a data-freshness status page.
5. **Later:** accounts, wallet sync, push notifications for new offers or quarter changes, possibly merchant-level offers.

## 7. Risks

- **Page layout changes** break parsers. Mitigate with raw snapshots, failure alerts and the review queue.
- **Terms of service or blocking.** Check before building each adapter.
- **Wrong data** reaching users. Mitigate with validation, human review of big changes and the visible `asOf` date.
- **Cap and eligibility rules** are hard to capture (e.g. Citi Custom Cash's "top category only"). Model them explicitly in the schema, not just as text.

## Open decisions

1. **Cloud:** Google Cloud (recommended) or AWS?
2. **Data source:** public issuer pages, or a licensed card-data provider?
3. **Repo layout:** `backend/` module in this repo (easier to share models) or a separate repo?

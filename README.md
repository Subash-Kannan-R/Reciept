# Dhanam Consolidation — migrated from legacy JSP (single-schema, read-only)

This replaces the scriptlet-based JSP page with:

- **Backend**: Java 8, Spring Boot 2.7, `mysql-connector-java:5.1.49`, plain `JdbcTemplate`
- **Frontend**: React + TypeScript + Vite + Tailwind

## What changed from the first version

The JSP you sent this time targets one fixed schema
(`show databases like '2526KFUrbanSellur_FA  '`) instead of iterating
multiple databases, and you asked to drop `dv_locreptandpayment` entirely.
So this version is **read-only** — it computes and returns the report but
writes nothing back to the database. No `reptdt`, no `feddet`, no
`acctyear`. Only these tables are used, all in one schema:

`federation`, `accthead`, `grpbalsheet`, `grpdetail`, `rcpttran`, `vouchtran`,
`region`, `district`, `state`.

## Run it

**Backend**
```
cd backend
# edit src/main/resources/application.properties: DB host/username/password
mvn spring-boot:run
```

**Frontend**
```
cd frontend
npm install
npm run dev
```

## Config

`spring.datasource.*` in `application.properties` points straight at
`2526KFUrbanSellur_FA` — no more central/location datasource split, no
dynamic per-schema connections. Spring Boot auto-configures the
`DataSource` + `JdbcTemplate` bean itself from those properties; there's no
custom datasource config class anymore.

## What each request does

`POST /api/dhanam/consolidation/generate` — `ConsolidationRequest` fields:

| Field | Was | Notes |
|---|---|---|
| `reportDate` | `rgdt` | dd-mm-yyyy, display label only now |
| `month` | `mtmon` | 1-12 |
| `branchCategory` | `brno` | 1=12AA, 2=Mutuals, 3=AOP |
| `branchNo` | `dhanamBrNo` | filters every query |
| `reportType` | `rtype` | 1-7, display label only now |
| `groupType` | `gtype` | 1=Regular, 2=Defunct, 3=All |
| `expectedAccountingYear` | derived from `acctyear` | see below |

**Dropped entirely** (existed only for the removed persistence path or the
removed multi-schema discovery): `backupDate`/`bkdt`, `consolidationYear`,
`finYear`, `finYearCode`, `finYearStartDate`.

**`expectedAccountingYear`**: the JSP computed its "as of" cutoff date by
reading `select year(fromdt) from acctyear`, then adding 1 if the selected
month was Jan/Feb/Mar (fiscal year rollover). Since `acctyear` isn't one of
the tables this app touches, the caller now supplies that already-resolved
year directly (e.g. `"2026"`). If you do have an `acctyear` table and want
this computed server-side again instead of typed in by the operator, say so
and I'll add it back as one extra query.

## Response

`ConsolidationResponse`: `message`, `columns` (normally a single entry — the
federation name for the branch), `receiptRows`, `paymentRows`,
`receiptTotals`, `paymentTotals`, plus `regionName`/`districtName`/`stateName`
as best-effort descriptive metadata.

## About the region/district/state lookup

The legacy JSP got `rcode`/`dtcode`/`stcode` from a separate `feddet` table
(also removed here). Since you listed `region`, `district`, and `state` as
tables to keep, `ReportRepository.enrichLocationMeta(...)` assumes
`federation` carries its own `rcode`/`dtcode`/`stcode` columns directly and
joins from there. **This is a guess** — I don't have your actual `federation`
DDL. It's wrapped in a try/catch so a wrong assumption just leaves
region/district/state blank instead of breaking the whole report; tell me
the real column names if this doesn't match and I'll fix the query.

## Fixes carried over from the first migration

- No string-concatenated SQL anywhere — all `PreparedStatement` via `JdbcTemplate`.
- Dates parsed with `LocalDate.parse` instead of fragile `substring()` math.
- Removed Lombok — plain hand-written getters/setters (some local Maven/JDK
  setups weren't running Lombok's annotation processor, which silently broke
  the earlier build).

## Not yet wired up

- The "Consolidation Baseline" / "Receipt and Payment" toggle in the frontend
  form is UI-only — no backend field exists for it yet. Tell me what each
  option should change and I'll thread it through the type, the request
  payload, and `ConsolidationService`.
- Auth — add whatever your app already uses in front of `/api/dhanam/**`.
- Connection pooling — fine for occasional report generation as-is; swap in
  HikariCP (Spring Boot's default, just add `spring.datasource.hikari.*`
  properties) if this gets called often.

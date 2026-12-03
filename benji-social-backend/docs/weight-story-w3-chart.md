# Weight and Growth Story W3: Chart Aggregation

## Endpoint

```text
GET /api/v1/pets/{petId}/weight-measurements/chart
    ?period=DAILY&from=2026-01-01T00:00:00Z&to=2026-12-31T23:59:59Z
```

It returns `WeightChartResponse` with the requested period, range, bucketed
points, overall minimum and maximum, and the latest in-range measurement.

## Aggregation Approach

Chart aggregation uses Java-side grouping (Option A). Measurements are loaded
through the existing ordered repository range query and grouped in memory.
This is simple for a small number of measurements per pet and avoids
database-specific SQL.

## Bucketing

- `DAILY`: UTC start of the local measurement date.
- `WEEKLY`: UTC start of the Monday containing the measurement, using ISO weeks.
- `MONTHLY`: UTC start of the first day of the measurement month.

Labels are:

- Daily: `yyyy-MM-dd`
- Weekly: `yyyy-'W'ww`, for example `2026-W49`
- Monthly: `yyyy-MM`

Each bucket includes average weight at scale 2 with `HALF_UP`, minimum weight,
maximum weight, and measurement count.

## Range Limits

The range must be ordered from start to end. A range larger than five years is
rejected.

An empty range returns an empty point list and null overall minimum, maximum,
latest weight, and latest measurement time.

## Frontend Coordination

Frontend charts can select `DAILY`, `WEEKLY`, or `MONTHLY`, provide UTC
offset-date-time bounds, and render `periodStart` or `periodLabel` points.

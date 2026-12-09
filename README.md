company-metrics-api
=========================

The company-metrics-api is responsible for 
1. Persisting company metrics collection to database
2. Company Metrics API has a single RESTful endpoint to GET company metrics and a single RPC (action based) endpoint to force a metrics recalculation
3. Company Metrics API is a store for few different types of resource metrics: charges, officers and pscs.

## Architectural context

company-metrics-api is part of the event-driven Data Synchronisation service, which keeps CHS data in step with CHIPS.

1. **Source data ingestion** – CHIPS deltas are sent to `chs-delta-api` and handled by the relevant delta consumer
   (`xxx-delta-consumer`). The consumer calls the matching source-data API (`xxx-data-api`), which writes the source
   records (for example charges, officers/appointments and PSCs) to MongoDB.
2. **Change notification** – the source-data API publishes a resource-changed event through `chs-kafka-api` onto the
   CHS streaming (Kafka) platform.
3. **Metrics recalculation** – `company-metrics-consumer` consumes charge, officer/appointment, PSC and register events
   and calls this API to recalculate the relevant metrics for the company.
4. **Metrics storage** – this API recalculates the metrics from the source collections already populated in MongoDB
   and stores the consolidated company metrics snapshot in the `company_metrics` collection.

This API does not ingest source records; it only derives and stores metrics from data that the source-data APIs have
already persisted.

![Company metrics architecture](docs/images/company-metrics-architecture.png)

For further reading on the architecture, see
[Data Synchronisation Service Architecture](https://companieshouse.atlassian.net/wiki/spaces/DSPR/pages/3634724966/Data+Synchronisation+Service+Architecture)
on Confluence.

## Development

The service uses Java 21 and Spring Boot 4.2. JSON is handled by Spring's auto-configured Jackson 3 `JsonMapper`;
MongoDB converters derive a separate mapper to preserve BSON date and empty-value handling.

Common commands used for development and running locally can be found in the Makefile, each make target has a
description which can be listed by running `make help`

```text
Target               Description
------               -----------
all                  Calls methods required to build a locally runnable version, typically the build target
build                Pull down any dependencies and compile code into an executable if required
clean                Reset repo to pre-build state (i.e. a clean checkout state)
deps                 Install dependencies
package              Create a single versioned deployable package (i.e. jar, zip, tar, etc.). May be dependent on the build target being run before package
sonar                Run sonar scan
test                 Run all test-* targets (convenience method for developers)
test-integration     Run integration tests
test-unit            Run unit tests

```
For further reading on development notes, see [company-metrics-documentation](https://companieshouse.atlassian.net/wiki/spaces/TS/pages/7021953209/company-metrics-documentation) on Confluence.

## Running tests

Run unit tests with `mvn test`. With Docker running, run integration tests with
`mvn failsafe:integration-test failsafe:verify` after `mvn test-compile`.
Run `mvn verify` to build the executable jar and run both suites.

## Running app locally in CHS Docker

``` bash
cd ~/docker-chs-development
chs-dev services enable company-metrics-api
chs-dev development enable company-metrics-api
chs-dev up
```

## OpenTelemetry

Set `OTEL_LOG_ENABLED=true` to enable OpenTelemetry and `OTEL_EXPORTER_OTLP_ENDPOINT` to the collector's
HTTP base URL (default `http://localhost:4318`). The native Spring Boot starter exports logs, traces and metrics
to `/v1/logs`, `/v1/traces` and `/v1/metrics`, respectively.

## Makefile Changes
The `analyse-pull-request` job on concourse runs when we push code to an open PR and this job runs `make test-unit` AND
`make sonar-pr-analysis`.

The issue with this is that `make sonar-pr-analysis` also ran `make verify` which runs both unit and integration tests.

Therefore, this meant the `analyse-pull-request` job on concourse was first running unit tests, then running them again,
and finally running integration tests.

To prevent having to run the unit test twice, we can change the `make test-unit` command to run both unit and itests and
change the `make sonar-pr-analysis` command to just run the sonar job.

For a more in-depth explanation, please see: https://companieshouse.atlassian.net/wiki/spaces/TEAM4/pages/4357128294/DSND-1990+Tech+Debt+Spike+-+Fix+SonarQube+within+Pom+of+Projects


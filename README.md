# admin-console-service

Shared backend for the GRaCe-GRC admin console: review workflows and configuration for all projects.

> **Status:** backs the dashboard of the admin console, through the
> [regulatory ingestion service](https://github.com/GRaCe-GRC/regulatory-ingestion-service), the
> [Regulatory API](https://github.com/GRaCe-GRC/regulatory-api) (edits), the
> [Control API](https://github.com/GRaCe-GRC/control-api) and the
> [Control Mapping API](https://github.com/GRaCe-GRC/control-mapping-api).

## Stack
- Java (latest LTS at setup), Spring Boot (latest stable at setup)
- Maven, via the Maven wrapper (`./mvnw`)

## Getting started
The service calls the regulatory ingestion service (which calls the Regulatory API), the Regulatory
API itself for edits, the Control API and the Control Mapping API. To run them on one machine, start those first (see their READMEs), then this
service on another port:

```bash
SERVER_PORT=8082 ./mvnw spring-boot:run
```

| Environment variable | Default | Description |
|---|---|---|
| `REGULATORY_INGESTION_SERVICE_URL` | `http://localhost:8081` | Base URL of the regulatory ingestion service |
| `REGULATORY_API_URL` | `http://localhost:8080` | Base URL of the Regulatory API |
| `CONTROL_API_URL` | `http://localhost:8083` | Base URL of the Control API |
| `CONTROL_MAPPING_API_URL` | `http://localhost:8084` | Base URL of the Control Mapping API |
| `ADMIN_CONSOLE_MAX_FILE_SIZE` | `50MB` | Largest file accepted by `POST /api/dashboard/files/{id}/content` |
| `ADMIN_CONSOLE_MAX_REQUEST_SIZE` | `51MB` | Largest multipart request (the file plus the multipart framing) |

| Endpoint | Description |
|---|---|
| `GET http://localhost:8080/actuator/health` | Health status (`UP`) |
| `GET http://localhost:8080/actuator/info` | Application info |
| `GET http://localhost:8080/swagger-ui.html` | API documentation (OpenAPI at `/v3/api-docs`) |

## Dashboard API

Endpoints are shaped around the admin console screens, not the domain.

| Method and path | Body | Response |
|---|---|---|
| `GET /api/dashboard` | | `200` with the whole dashboard (see below) |
| `POST /api/dashboard/authorities` | `name`, `jurisdiction` | `201`, empty body, `Location` header |
| `PUT /api/dashboard/authorities/{id}` | `name`, `jurisdiction`, `enabled` | `204`, empty body |
| `DELETE /api/dashboard/authorities/{id}` | | `204`, empty body |
| `POST /api/dashboard/frameworks` | `authorityId`, `name`, `shortName`, `citation` | `201`, empty body, `Location` header (`/api/dashboard/frameworks/{id}`) |
| `PUT /api/dashboard/frameworks/{id}` | `name`, `shortName`, `citation`, `enabled` | `204`, empty body |
| `DELETE /api/dashboard/frameworks/{id}` | | `204`, empty body |
| `POST /api/dashboard/files` | `frameworkId`, `title`, `sourceUrl`, `versionLabel`, `publicationDate` | `201`, empty body, `Location` header (`/api/dashboard/files/{id}`) |
| `PUT /api/dashboard/files/{id}` | `title`, `sourceUrl`, `versionLabel`, `publicationDate` | `204`, empty body |
| `DELETE /api/dashboard/files/{id}` | | `204`, empty body |
| `POST /api/dashboard/files/{id}/content` | `multipart/form-data`, one part `file` (the PDF) | `204`, empty body |
| `GET /api/dashboard/files/{id}/content` | | `200` with the PDF |
| `POST /api/dashboard/requirements` | `fileId`, `parentRequirementId` (optional), `provisionRef`, `heading` (optional), `text` (optional) | `201`, empty body, `Location` header (`/api/dashboard/requirements/{id}`) |
| `PUT /api/dashboard/requirements/{id}` | `provisionRef`, `heading` (optional), `text` (optional) | `204`, empty body |
| `PUT /api/dashboard/requirements/{id}/review` | `status`, `comment` (optional) | `204`, empty body |
| `DELETE /api/dashboard/requirements/{id}` | | `204`, empty body |
| `POST /api/dashboard/control-groups` | `parentGroupId` (optional), `groupRef`, `title` | `201`, empty body, `Location` header (`/api/dashboard/control-groups/{id}`) |
| `PUT /api/dashboard/control-groups/{id}` | `parentGroupId` (optional), `groupRef`, `title` | `204`, empty body |
| `DELETE /api/dashboard/control-groups/{id}` | | `204`, empty body |
| `POST /api/dashboard/controls` | `groupId` (optional), `parentControlId` (optional), `controlRef`, `title`, `statement` (optional) | `201`, empty body, `Location` header (`/api/dashboard/controls/{id}`) |
| `PUT /api/dashboard/controls/{id}` | `groupId` (optional), `parentControlId` (optional), `controlRef`, `title`, `statement` (optional) | `204`, empty body |
| `PUT /api/dashboard/controls/{id}/review` | `status`, `comment` (optional) | `204`, empty body |
| `DELETE /api/dashboard/controls/{id}` | | `204`, empty body |
| `POST /api/dashboard/mappings` | `requirementId`, `controlId`, `rationale` (optional) | `201`, empty body, `Location` header (`/api/dashboard/mappings/{id}`) |
| `PUT /api/dashboard/mappings/{id}` | `rationale` | `204`, empty body |
| `PUT /api/dashboard/mappings/{id}/review` | `status`, `comment` (optional) | `204`, empty body |
| `DELETE /api/dashboard/mappings/{id}` | | `204`, empty body |

New authorities, frameworks, files, requirements and mappings get `createdBy = admin-console` until authentication exists.
Reviews are described under [Expert review](#expert-review).
Creates and deletes go through the ingestion service; edits (`PUT`) go to the Regulatory API
directly. A `PUT` replaces every editable field: an optional field left out of the body (for
example a framework's `citation` or a file's `sourceUrl`) is cleared; `enabled` is required. `publicationDate` is a date (`YYYY-MM-DD`). Deleting a file that
still has requirements returns the ingestion service's `409`.

### A file's original
`POST /api/dashboard/files/{id}/content` passes the `file` part to the ingestion service's
`POST /api/v1/files/{id}/content` as a stream (Spring buffers the upload to disk, not in memory),
with its file name and content type, and adds the part `storedBy = admin-console`. This service does
not check the PDF itself: the ingestion service does. Its `201` (stored) and `204` (the same content
was already stored) both return `204` here; the UI reloads `GET /api/dashboard`. The ingestion
service's `4xx` problem details are returned unchanged:

| Status | When |
|---|---|
| `400` | No `file` part (checked here, `errors.file`), or an empty file |
| `404` | Unknown file; on `GET`, a file without content (`File {id} has no content.`) |
| `409` | The file already has other content (`File {id} already has content. Create a new file for a new version.`) |
| `413` | The file is larger than `ADMIN_CONSOLE_MAX_FILE_SIZE` (checked here: `The file is larger than 50 MB.`) or than the ingestion service's limit |
| `415` | Not `application/pdf`, or the bytes do not start with `%PDF-` (`Only PDF files are accepted.`) |
| `502` | The ingestion service fails or cannot be reached |

Keep these limits at or below the ingestion service's `INGESTION_MAX_FILE_SIZE` and
`INGESTION_MAX_REQUEST_SIZE` (both default to the same values): when the ingestion service refuses a
streamed upload part way, it closes the connection and the response here is `502`, not its `413`.

`GET /api/dashboard/files/{id}/content` streams the PDF from the ingestion service and copies its
`Content-Type`, `Content-Length`, `ETag` (the SHA-256) and `Content-Disposition` (attachment with
the original file name) headers.

A requirement belongs to a file and, optionally, to a parent requirement of the same file. Its
`PUT` replaces `provisionRef`, `heading` and `text` (a `heading` or `text` left out is cleared);
`fileId` and `parentRequirementId` never change. The called services' answers are returned
unchanged: `400` for a parent in another file, `404` for an unknown file, parent or requirement,
`409` for a `provisionRef` that the file already uses or when deleting a requirement that still has
child requirements.

Control groups and controls are written straight to the Control API. New ones get
`createdBy = admin-console` as well. A `PUT` replaces every field, as the Control API does: an
optional field left out (`parentGroupId`, `groupId`, `parentControlId`, `statement`) is cleared.
`409` is returned for a duplicate `groupRef` or `controlRef`, a group that still has child groups or
controls, and a control that still has enhancements; `404` for an unknown id, group or parent; `502`
when the Control API fails, cannot be reached or returns no `Location`.

Mapping writes go to the Control Mapping API. `PUT` replaces the rationale: a body without
`rationale` clears it. The Control Mapping API does not check that the requirement and the control
exist ([ADR 0006](https://github.com/GRaCe-GRC/GRaCe-GRC-docs/blob/main/adr/0006-controls-database-schemas.md)),
so before a `POST` this service looks up the requirement (Regulatory API
`GET /api/v1/requirements/{id}`) and the control (Control API `GET /api/v1/controls/{id}`) in
parallel, in `domain/service/MappingService`. When either one is unknown, its `404` is returned
unchanged (it names the requirement or the control) and no mapping is created; when a lookup fails
the response is `502`. `409` means the requirement is already mapped to the control.

Deleting a requirement or a control that still has mappings is refused, like deleting a parent that
still has children, so that no mapping is left behind. Before a `DELETE`, `domain/service/MappingService`
asks the Control Mapping API for that entity's mappings (`GET /api/v1/control-mappings?requirementId=<id>`
or `?controlId=<id>`). When there is at least one, the response is `409` and nothing is deleted:

| Delete | `409` detail |
|---|---|
| `DELETE /api/dashboard/requirements/{id}` | `Requirement {id} has mappings. Remove them first.` |
| `DELETE /api/dashboard/controls/{id}` | `Control {id} has mappings. Remove them first.` |

Otherwise the requirement is deleted through the ingestion service and the control through the
Control API, and their `404` and `409` answers are returned unchanged. When the Control Mapping API
fails or cannot be reached, the response is `502` and nothing is deleted.

### Expert review
Requirements, controls and mappings are reviewed with `PUT .../{id}/review` and a body of `status`
(`PENDING`, `APPROVED` or `REJECTED`) and an optional `comment` (up to 2000 characters). Any status
can change to any other one: approve, reject, or send back to `PENDING` (reopen). This service adds
`reviewedBy = admin-console` (until authentication exists) and calls the owning API's review endpoint
directly, as edits do: Regulatory API `PUT /api/v1/requirements/{id}/review`, Control API
`PUT /api/v1/controls/{id}/review` and Control Mapping API `PUT /api/v1/control-mappings/{id}/review`.
The review goes through `domain/service` (`RegulatoryRequirementService`, `ControlService`,
`MappingService`); a `PUT` edit never changes the status or the review fields. The UI reloads
`GET /api/dashboard` after the `204`.

A mapping can be approved only when its requirement and its control are both `APPROVED`. Before
approving one, `MappingService` reads the mapping (`GET /api/v1/control-mappings/{id}`), then its
requirement (Regulatory API) and its control (Control API) in parallel. Rejecting or reopening a
mapping has no precondition, and nothing cascades: rejecting a requirement or a control leaves its
mappings as they are (they stop counting in `coverage`).

| Status | When |
|---|---|
| `400` | No `status`, an unknown `status` (`errors.status`: `must be one of PENDING, APPROVED, REJECTED`) or a `comment` longer than 2000 characters (checked here) |
| `404` | Unknown requirement, control or mapping (the called API's problem details, unchanged) |
| `409` | The status would not change, for example `Control {id} is already APPROVED.` (unchanged); approving a mapping whose requirement or control is not `APPROVED`: `Mapping {id} needs an approved requirement and control. Approve them first.` |
| `502` | A called API fails or cannot be reached |

`GET /api/dashboard` reads seven unfiltered lists in parallel (on virtual threads): authorities,
frameworks, files and requirements from the ingestion service, control groups and controls from the
Control API, and control mappings from the Control Mapping API, in
`domain/service/DashboardService`. `domain/mapper/DashboardMapper` puts them together:

```text
{ authorities: [ { id, name, jurisdiction, enabled, createdAt, createdBy,
    frameworks: [ { id, name, shortName, citation, enabled, createdAt, createdBy, coverage,
      files: [ { id, title, sourceUrl, versionLabel, publicationDate, ingestionStatus, contentType,
        sizeBytes, originalFileName, storedAt, createdAt, createdBy, coverage,
        requirements: [ { id, provisionRef, heading, text, createdAt, createdBy,
          status, reviewedBy, reviewedAt, reviewComment,
          mappedControls: [ { mappingId, controlId, controlRef, title, rationale,
            status, reviewedBy, reviewedAt, reviewComment } ],
          children: [ requirement ] } ] } ] } ] } ],
  controlGroups: [ { id, groupRef, title, createdAt, createdBy,
    controls: [ { id, controlRef, title, statement, createdAt, createdBy,
      status, reviewedBy, reviewedAt, reviewComment,
      mappedRequirements: [ { mappingId, requirementId, provisionRef, heading, fileId, fileTitle,
        frameworkId, frameworkName, authorityId, authorityName, rationale,
        status, reviewedBy, reviewedAt, reviewComment } ],
      enhancements: [ control ] } ],
    children: [ group ] } ],
  ungroupedControls: [ control ] }
```

- Requirements are nested under their parent, control groups under their parent group, and
  enhancements under the control they enhance (they do not appear again at the top level).
  `ungroupedControls` holds the top-level controls without a group.
- `status` is the expert review of a requirement, a control or a mapping (on `mappedControls` and
  `mappedRequirements` it is the mapping's): `PENDING`, `APPROVED` or `REJECTED`; a status this
  service does not know yet is `UNKNOWN`. `reviewedBy`, `reviewedAt` and `reviewComment` describe the
  latest review and are `null` until the first one.
- `coverage` is `{mapped, total}` and counts approved content only: `total` counts the `APPROVED`
  lowest-level provisions of the file (requirements that are no other requirement's parent, whatever
  their status) and `mapped` how many of them have at least one `APPROVED` mapping to an `APPROVED`
  control. Pending and rejected requirements, mappings and controls are listed but never counted. A
  framework's coverage adds up its files; an empty file or framework has `{0, 0}`.
- `ingestionStatus` is `AWAITING_CONTENT` (no original yet), `STORED` or `INGESTED`; a status this
  service does not know yet is `UNKNOWN`. `contentType`, `sizeBytes` (bytes), `originalFileName` and
  `storedAt` describe the original and are `null` until it is uploaded.
- Mappings whose requirement or control no longer exists are left out.
- Lists are sorted: authorities and frameworks by name, files by publication date then title,
  requirements by `provisionRef`, groups by `groupRef`, controls by `controlRef`. Empty lists are
  `[]`.

Requests are validated here (`400` with an `errors` field per property); `4xx` problem details from
the called services (for example `404` unknown authority, framework, file, requirement or mapping, `409`
duplicate name, a framework that still has files or a requirement already mapped to the control) are
returned unchanged; when one of them fails, cannot be reached or returns no `Location` for a create,
the response is `502`. The HTTP calls are in
`boot/client` (`RegulatoryIngestionServiceClient`, `RegulatoryApiClient`, `ControlApiClient`,
`ControlMappingApiClient`).

```bash
curl -s http://localhost:8082/api/dashboard
curl -s -i -X PUT -H 'Content-Type: application/json' \
  -d '{"name":"European Banking Authority","jurisdiction":"EU","enabled":true}' \
  http://localhost:8082/api/dashboard/authorities/<authority id>
curl -s -i -H 'Content-Type: application/json' \
  -d '{"authorityId":"<authority id>","name":"Digital Operational Resilience Act","shortName":"DORA","citation":"Regulation (EU) 2022/2554"}' \
  http://localhost:8082/api/dashboard/frameworks
curl -s -i -X PUT -H 'Content-Type: application/json' \
  -d '{"name":"Digital Operational Resilience Act","shortName":"DORA","citation":"Regulation (EU) 2022/2554","enabled":false}' \
  http://localhost:8082/api/dashboard/frameworks/<framework id>
curl -s -i -X DELETE http://localhost:8082/api/dashboard/frameworks/<framework id>
curl -s -i -H 'Content-Type: application/json' \
  -d '{"frameworkId":"<framework id>","title":"DORA","sourceUrl":"https://eur-lex.europa.eu/eli/reg/2022/2554/oj","versionLabel":"OJ L 333","publicationDate":"2022-12-27"}' \
  http://localhost:8082/api/dashboard/files
curl -s -i -X PUT -H 'Content-Type: application/json' \
  -d '{"title":"DORA","sourceUrl":"https://eur-lex.europa.eu/eli/reg/2022/2554/oj","versionLabel":"OJ L 333, corrigendum","publicationDate":"2022-12-27"}' \
  http://localhost:8082/api/dashboard/files/<file id>
curl -s -i -F "file=@regulation.pdf;type=application/pdf" \
  http://localhost:8082/api/dashboard/files/<file id>/content
curl -s -o regulation.pdf http://localhost:8082/api/dashboard/files/<file id>/content
curl -s -i -X DELETE http://localhost:8082/api/dashboard/files/<file id>
curl -s -i -H 'Content-Type: application/json' \
  -d '{"fileId":"<file id>","parentRequirementId":"<parent requirement id>","provisionRef":"Art. 5(2)","heading":"Governance","text":"Financial entities shall..."}' \
  http://localhost:8082/api/dashboard/requirements
curl -s -i -X PUT -H 'Content-Type: application/json' \
  -d '{"provisionRef":"Art. 5(2)","heading":"Governance and organisation","text":"Financial entities shall..."}' \
  http://localhost:8082/api/dashboard/requirements/<requirement id>
curl -s -i -X DELETE http://localhost:8082/api/dashboard/requirements/<requirement id>
curl -s -i -H 'Content-Type: application/json' \
  -d '{"groupRef":"AC","title":"Access Control"}' \
  http://localhost:8082/api/dashboard/control-groups
curl -s -i -H 'Content-Type: application/json' \
  -d '{"groupId":"<group id>","controlRef":"AC-2","title":"Account Management","statement":"Manage system accounts."}' \
  http://localhost:8082/api/dashboard/controls
curl -s -i -H 'Content-Type: application/json' \
  -d '{"requirementId":"<requirement id>","controlId":"<control id>","rationale":"Covers the requirement"}' \
  http://localhost:8082/api/dashboard/mappings
curl -s -i -X PUT -H 'Content-Type: application/json' -d '{"rationale":"Covers the requirement in full"}' \
  http://localhost:8082/api/dashboard/mappings/<mapping id>
curl -s -i -X DELETE http://localhost:8082/api/dashboard/mappings/<mapping id>
curl -s -i -X PUT -H 'Content-Type: application/json' -d '{"status":"APPROVED","comment":"Checked against the text"}' \
  http://localhost:8082/api/dashboard/requirements/<requirement id>/review
curl -s -i -X PUT -H 'Content-Type: application/json' -d '{"status":"REJECTED"}' \
  http://localhost:8082/api/dashboard/controls/<control id>/review
curl -s -i -X PUT -H 'Content-Type: application/json' -d '{"status":"PENDING","comment":"Reopened"}' \
  http://localhost:8082/api/dashboard/mappings/<mapping id>/review
```

## Package layout
Under `io.github.gracegrc.adminconsoleservice`:

| Package | Holds |
|---|---|
| `boot` | The `RestClient` beans (`<Target>Config`) and the dashboard executor |
| `boot/client` | One HTTP client per called service (`RegulatoryIngestionServiceClient`, `RegulatoryApiClient`, `ControlApiClient`, `ControlMappingApiClient`) |
| `domain/controller` | `AdminConsoleServiceController` and `ApiExceptionHandler` |
| `domain/service` | One service per screen resource (`DashboardService`, `RegulatoryAuthorityService`, `RegulatoryFrameworkService`, `RegulatoryFileService`, `RegulatoryRequirementService`, `ControlGroupService`, `ControlService`, `MappingService`): all coordination and business rules |
| `domain/mapper` | Mapping between this service's DTOs and the called services' DTOs, including `createdBy`/`storedBy`/`reviewedBy = admin-console`, and the dashboard assembly (`DashboardMapper`) |
| `domain/model` | This service's DTOs and exceptions |
| `service/regulatory`, `service/control` | One thin service per called system (`RegulatoryIngestionService`, `RegulatoryApiService`, `ControlApiService`, `ControlMappingApiService`) that delegates to its client |
| `service/model/dto` | The called services' request and response DTOs |

The rule: every controller endpoint, even a pass-through, goes through a `domain/service`. A class
under `service/` uses only its own client, never calls another `service/` class and never uses
`domain` types; `domain/service` maps with `domain/mapper` before and after calling it.
`LayeringTest` (ArchUnit) fails the build when a `service/` class depends on `domain`, on another
`service/` area or on another `service/` class, or when the controller depends on `service/`.

## Test and build
```bash
./mvnw verify
```

Branch verify runs the same command on every push to a branch and on every pull request, through the
shared [Maven CI workflow](https://github.com/GRaCe-GRC/.github/blob/main/.github/workflows/maven-ci.yml) (`.github/workflows/branch-verify.yml`).

## Versions and images
Versions follow semantic versioning and come from the commit messages. Every merge to `main`
runs `.github/workflows/release.yml`: the CI again, then the shared
[release workflow](https://github.com/GRaCe-GRC/.github/blob/main/.github/workflows/README.md#release):

| Commit | Release |
|---|---|
| `fix: GRC-<n>: ...` | Patch |
| `feat: GRC-<n>: ...` | Minor |
| `chore:`, `docs:`, ... | No release |

A release creates the `vX.Y.Z` tag, a GitHub Release with notes, and the image
`ghcr.io/grace-grc/admin-console-service:<version>` (also tagged `latest`). The version is not stored in
`pom.xml`: it uses `${revision}`, which is `0.0.1-SNAPSHOT` for local builds and the release
version in CI.

```bash
docker pull ghcr.io/grace-grc/admin-console-service:latest
```

## Architecture
This service serves all three projects. Their architecture diagrams show one admin console
service per project; those are delivered as this single shared service. See the
[GRaCe-GRC documentation hub](https://github.com/GRaCe-GRC/GRaCe-GRC-docs).

## Contributing
See the organization's [contributing guide](https://github.com/GRaCe-GRC/.github/blob/main/CONTRIBUTING.md).
Commit messages use Conventional Commits with the ticket ID, for example
`feat: GRC-13: add review workflow endpoint`.

## License
Licensed under the [Apache License 2.0](LICENSE).

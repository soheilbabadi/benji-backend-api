# Consultation Story 1 - Cleanup and Indexing

## Phase responsibility

Story 1 is a code-and-specification phase. The implementation responsibility in this repository is limited to MongoDB index annotations and this documentation.

The project owner is responsible for writing and running all Liquibase changelogs. No Liquibase YAML or XML files are created or modified by this story.

## Removed artifact

`src/main/resources/db/migration/V001__create_consultation_schema.sql` remains deleted. It contains PostgreSQL definitions for consultation tables that are not used because Consultation and SharedPetData live in MongoDB.

No PostgreSQL `@Table` mappings or SQL/JDBC references for `consultations`, `consultation_shared_pet_data`, `consultation_attachments`, `consultation_messages`, `consultation_answers`, `consultation_payments`, or `expert_specialties` were found in `src`.

## MongoDB indexes

- `Consultation.ownerId`
- `Consultation.assignedExpertId`
- `Consultation.status`
- `ConsultationSharedPetData.consultationId`
- `ConsultationMessage.consultationId`
- `ConsultationAnswer.consultationId`
- `ConsultationAttachment.consultationId`
- `ConsultationPayment.consultationId`

The unique `publicId` index is deferred to Story 2. The field and unique index are intentionally not present in this story.

## Liquibase specification

The project owner's Liquibase input is `docs/consultation-liquibase-spec.md`.

The owner should write and test the changelogs personally, then execute them on the approved staging or production database. This Story 1 implementation does not run or schedule Liquibase migrations.

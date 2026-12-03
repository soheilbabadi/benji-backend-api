# Check-in Story DC4: Severe Symptom Pet Life Record

## Scope

Only symptoms with severity `SEVERE` create a Pet Life Record entry. `MILD` and
`MODERATE` symptoms do not create Life Record entries.

## Event Type

The Life Record event type is `OTHER`. The Pet Life Record enum has no dedicated
symptom or general health-event value, and `VETERINARY_VISIT` would imply a
completed veterinary visit even though this story only records a symptom.
`OTHER` is the closest existing neutral fit.

## Entry Content

The title is:

```text
Severe symptom: <SYMPTOM_TYPE>
```

The description is:

```text
Severe <SYMPTOM_TYPE> (severity: SEVERE). <notes>
```

or, when notes are blank:

```text
Severe <SYMPTOM_TYPE> (severity: SEVERE)
```

Metadata contains exactly three keys:

```java
Map.of(
        "source", "SYMPTOM",
        "symptomId", symptom.getId().toString(),
        "symptomType", symptom.getType().name()
)
```

## Transaction and Failure Handling

`SymptomLifeRecordCreator.createEntry()` runs in a `REQUIRES_NEW` transaction.
It is called after a severe symptom is saved during `create()`. A Life Record
failure is logged and does not roll back the saved symptom.

## Update Behavior

Life Record creation occurs only on symptom creation. Updating a symptom does
not create another entry or update an existing Life Record entry. Editing the
symptom after it is recorded is out of scope for this MVP.

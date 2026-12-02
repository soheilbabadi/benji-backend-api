# Reminder Story R6: Pet Life Record on Completion

## Integration

Completing a reminder creates a Pet Life Record entry through
`ReminderRecordEntryCreator`, which calls `PetLifeRecordService.create` in a
`REQUIRES_NEW` transaction. The entry occurs at the reminder completion
timestamp and uses the title `Reminder completed: <reminder title>`.

## Transaction Strategy

Option A is used. The independent `REQUIRES_NEW` transaction prevents a Pet Life
Record creation failure from rolling back reminder completion. A runtime
failure is caught by `ReminderServiceImpl.complete()`, logged, and the reminder
completion transaction can continue.

## Type Mapping

| Reminder type | Pet Life Record type |
| --- | --- |
| `VACCINATION` | `VACCINATION_PREVENTIVE_CARE` |
| `DEWORMING` | `VACCINATION_PREVENTIVE_CARE` |
| `MEDICATION` | `MEDICATION` |
| `GROOMING` | `GROOMING_HYGIENE` |
| `VET_VISIT` | `VETERINARY_VISIT` |
| `WEIGHT_CHECK` | `WEIGHT` |
| `FOOD_CHANGE` | `NUTRITION_DIET_CHANGE` |
| `CUSTOM` | `OTHER` |

## Entry Content

The description uses only the UTC completion date:

- Non-blank description: `Completed on <date>. <description>`
- Blank or null description: `Completed on <date>`

Metadata has exactly these three keys:

```java
Map.of(
        "source", "REMINDER",
        "reminderId", reminder.getId().toString(),
        "reminderType", reminder.getType().name())
```

## Failure Handling

Pet Life Record creation is best-effort. `ReminderRecordEntryCreator` uses its
own `REQUIRES_NEW` transaction, and `ReminderServiceImpl.complete()` catches a
runtime failure, logs it with the completed reminder ID, and returns the
completed reminder response.

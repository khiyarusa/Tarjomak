# State Machines

> ماشین‌های حالت

## Suggestion

Off → Explaining → RequestingPermission → Active ⇄ Paused → HealthBroken → Active; every transition logged locally without content

## TranslationJob

Queued → Ocr → Grouping → Translating(progress) → Layout → Done | PartialFailure | Cancelled | Failed; process-death restore from job record

## PackInstall

Idle → Copying → Verifying → Activating → Ready | Failed(rollback)

## Bubble

Hidden → Appearing → Visible → Dismissed/Accepted/Paused; frequency-cap guard on Appearing

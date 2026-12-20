# Security Specification for Athkar Reminders

## 1. Data Invariants
- An `AthkarReminder` MUST belong to the user whose `userId` matches the authenticated `uid`.
- `userId` MUST match `request.auth.uid`.
- `createdAt` MUST be immutable.
- `time` MUST be in HH:mm format (regex `^([01]?[0-9]|2[0-3]):[0-5][0-9]$`).

## 2. The Dirty Dozen Payloads
1. **Missing userId**: `{"athkarName": "SubhanAllah", "time": "10:00", "isActive": true}`
2. **userId mismatch**: `{"userId": "wrong_uid", "athkarName": "SubhanAllah", "time": "10:00", "isActive": true}`
3. **Invalid time format**: `{"userId": "uid", "athkarName": "SubhanAllah", "time": "25:00", "isActive": true}`
4. **createdAt changed**: Trying to set `createdAt` in an update.
5. **createdAt type mismatch**: `{"userId": "uid", "athkarName": "SubhanAllah", "time": "10:00", "isActive": true, "createdAt": "2026-10-13"}` (should be Firestore Timestamp)
6. **ID Poisoning**: Using `../../junk` as the document ID.
7. **isActive type mismatch**: `{"userId": "uid", "athkarName": "SubhanAllah", "time": "10:00", "isActive": "yes"}`
8. **Cross-user access**: User A trying to read/write User B's reminders.
9. **Large string**: `{"athkarName": "A".repeat(500), "time": "10:00", "isActive": true}`
10. **createdAt in future**: `createdAt` > `request.time`.
11. **Ghost Field**: Adding `isVerified: true` to the payload.
12. **Unauthorized Update**: User A updating User B's reminder.

## 3. Test Runner
Will use `node --test firestore.test.js` after starting emulators.

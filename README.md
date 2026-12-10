# AlarmPad Multi (starter project)

Two Android flavors:
- Manager: `assembleManagerDebug`
- Client: `assembleClientDebug`

## Build
Requires JDK 17 and Android SDK 35.
Run:
```bash
gradle assembleManagerDebug assembleClientDebug
```

## Important status
This ZIP is a **starter/local alarm prototype**, not the finished synchronized product.
Local alarm list, basic one-time/weekly scheduling, notification and ringing screen are scaffolded.
Firebase live pairing, remote device management, bidirectional conflict-safe synchronization,
remote message delivery, alarm sound selection, permissions UX, and reliable reboot/Doze validation
still need implementation and Firebase project configuration.

Do not deploy Firestore with open rules. Use authenticated membership checks and per-family access.

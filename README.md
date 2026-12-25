# Now-luncher

Public update files for the **Now Launcher** Android app
(source code lives in the private `Now-luncher2` repo).
This repo is public so phones can fetch these files without a token.
דא ליגן די אפדעיט פיילס פארן לאנטשער — דער טעלעפאן נעמט זיי פון דא אליין.

## Files
- `update.json` — tells the launcher the newest version:
  ```json
  {
    "versionCode": 1005,
    "versionName": "1.0.5",
    "apkUrl": "https://raw.githubusercontent.com/bistonbig-wq/Now-luncher/main/NowLauncher.apk",
    "notes": "What changed / וואס איז ניי"
  }
  ```
  The launcher offers a one-tap update only when `versionCode` is
  higher than the version installed on the phone.
- `NowLauncher.apk` — the newest APK (published by CI when the
  `PUBLIC_REPO_TOKEN` secret is set in `Now-luncher2`, or uploaded
  manually).
- `remote-config.json` — a message shown on the launcher home screen,
  no new APK needed:
  ```json
  {
    "showMessage": true,
    "messageTitle": "Title / טיטל",
    "message": "Message / מעסעדזש"
  }
  ```
  Set `showMessage` to `false` to hide it. Extra fields are ignored
  by older versions, so new options can be added here safely.

## Publishing an update manually
מען שיקט אן אפדעיט אזוי:
1. Put the new APK here as `NowLauncher.apk` (it must be signed with
   the same key as the installed app, and have a higher versionCode).
2. Edit `update.json`: bump `versionCode`/`versionName`, keep
   `apkUrl` pointing at `NowLauncher.apk`, write short `notes`.
3. Done — phones check every ~6 hours and offer
   "Update / אפדעיט"; the user taps Install once.
   קיין מאניועל download מער נישט — נאר איין דרוק אויף Install.

## Changing the home-screen message
Edit `remote-config.json` (`showMessage`, `messageTitle`, `message`)
and commit. It appears on phones within ~6 hours, no APK needed.

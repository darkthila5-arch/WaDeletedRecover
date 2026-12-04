# WA Deleted Recover

Notification-listener based app that saves incoming WhatsApp notifications on your own phone and
marks them DELETED when the sender deletes the message.

## GitHub eken APK build karana widiya
1. GitHub eke new repository ekak hadanna.
2. Me folder eke okkoma file (`.github` folder eka ekka) repo ekata upload karanna.
   (Web eken: Add file > Upload files. `.github/workflows/build.yml` thiyenna ona.)
3. Repo eke **Actions** tab ekata gihin **Build APK** > **Run workflow** (nathnam push ekakin auto run wenawa).
4. Iwara una pasu run eka open karala yatin **Artifacts** wala `WaDeletedRecover-apk` download karanna. Zip eka unzip karama `app-debug.apk` thiyenawa.
5. Phone ekata install karanna ("Install unknown apps" allow karanna ona).

## Use karana widiya
1. App eka open karala **Notification access on karanna** thattuwa, list eke "WA Deleted Recover" on karanna.
   Android 13+ walata kalin: Settings > Apps > WA Deleted Recover > ⋮ > **Allow restricted settings**.
2. Battery optimization eken me app eka exclude karanna (nathnam system eka kill karanna puluwan).
3. WhatsApp notifications on thiyenna ona (mute karapu chat walin notification enne na).

## Limits
- Install karapu passe awapu messages witarai.
- Photos / videos recover wenne na (text witarai).
- Delete detect karanne "This message was deleted" notification text eken. English WhatsApp language ekak
  nathnam `WaListener.kt` eke `deletedMarkers` list ekata ee bhashawe text eka add karanna.
- Deleted message eka match karanne sender ge anthima message ekata (heuristic ekak).

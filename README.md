# G.B. Voice Chat Android

Native Android live audio room app using ZEGOCLOUD Express SDK.

Set `ZEGO_APP_SIGN` in the ignored `local.properties` file:

```properties
ZEGO_APP_SIGN=<your ZEGOCLOUD AppSign>
```

Then build with:

```bash
gradle assembleDebug
```

The debug APK is written to `app/build/outputs/apk/debug/app-debug.apk`.

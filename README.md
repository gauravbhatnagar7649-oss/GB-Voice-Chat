# G.B. Voice Chat Android

Native Android live audio room app using ZEGOCLOUD Express SDK.

Set `ZEGO_APP_SIGN` in the ignored `local.properties` file:

```propertiesb630514f97118ca36c653bc03d1fa23188ce9f88d914a947a37db3f578d325c5
ZEGO_APP_SIGN=<your ZEGOCLOUD App sign>
```

Then build with:

```bash
gradle assembleDebug
```

The debug APK is written to `app/build/outputs/apk/debug/app-debug.apk`.

# cordova-plugin-hce-ndef

Type-4 NDEF Tag Emulation over HCE for Android (URL/Text).

Install in OutSystems using extensibility config with variable `AID_FILTER` set to your AID (hex).

Example extensibility JSON:
```
{
  "plugin": {
    "url": "https://github.com/your-repo/cordova-plugin-hce-ndef.git",
    "variables": [
      {"name":"AID_FILTER","value":"F00102030405"}
    ]
  }
}
```

API (JS):
- `hceNdef.setNdefUrl(url)`
- `hceNdef.setNdefText(text)`
- `hceNdef.clearNdef()`

Test with another Android device by reading NFC; device should detect NDEF URL or text when tapping.

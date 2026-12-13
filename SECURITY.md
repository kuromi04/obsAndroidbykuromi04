# Security Policy

## Supported Versions

| Version | Supported |
| --- | --- |
| `v1.0.x` (latest) | ✅ Yes |

## Security Architecture & Audit Notes

- **No Hardcoded Secrets:** The repository contains zero API keys, release keystores, or credentials.
- **Backup Protection:** `android:allowBackup="false"` is enforced in `AndroidManifest.xml` to prevent unencrypted ADB backups of stream keys and OBS profiles.
- **Cleartext Traffic:** `android:usesCleartextTraffic="true"` is enabled strictly to support local loopback streams (`udp://127.0.0.1:5000-5001`), local LAN Web Remote (`:4455`), and RTMP/SRT/NDI protocols.
- **WebSocket Authentication:** Always keep WebSocket v5 authentication enabled when exposing port `4455` on a shared Wi-Fi network.
- **Termux Bridge (`dualcam-hw`):** Binds local UDP streams to `127.0.0.1` only (not exposed externally). Disable Android Wireless Debugging when not actively using ADB.

## Reporting a Vulnerability

If you discover a security vulnerability, please open a **private security advisory** on GitHub or contact the maintainer directly rather than disclosing it publicly before a fix is available.

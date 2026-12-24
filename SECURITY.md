# Security policy

## Supported versions
Security reports should target the latest main branch.

## Reporting
Please do not post exploitable issues, pairing bypasses, or sensitive network traces publicly. Use GitHub's private vulnerability reporting feature when enabled for this repository, or contact the repository owner through their verified GitHub profile.

## Current security notes

- Pairing uses a six-digit, 30-second, single-use code and a five-attempt limit.
- The receiver accepts one paired controller at a time.
- The first MVP transport is plain TCP on the same local network. It is not hardened against an attacker already present on that network.
- Do not use AirPointerX on public or untrusted Wi-Fi.
- The Accessibility service can inspect editable accessibility nodes and perform system-wide gestures. It does not upload that information.

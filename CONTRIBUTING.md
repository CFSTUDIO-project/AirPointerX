# Contributing to AirPointerX

Thanks for helping improve AirPointerX.

## Before opening a pull request

- Search existing issues before filing a duplicate.
- Keep the app local-network-only unless a change is explicitly reviewed.
- Do not add analytics, cloud relays, or collection of accessibility content.
- Keep the phone controller usable on small Android screens.
- Keep TV controls focusable and readable from a couch.
- Add tests for pairing or protocol changes when practical.

## Device reports

Please include TV manufacturer/model, TV OS and version, phone model and Android version, whether the receiver was discoverable, whether pairing succeeded before expiry, and whether pointer, click, and text input worked in the tested TV app.

Do not include private network details, Wi-Fi passwords, or personal information.

## Code style

- Java 17.
- Prefer Android framework APIs over large dependencies.
- Keep protocol messages newline-delimited JSON and document every new command.
- Never silently bypass Android permission prompts.

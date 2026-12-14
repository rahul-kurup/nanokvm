# Security policy

Report vulnerabilities in either Android app privately through the shared repository. If GitHub does not show the reporting form, contact the repository owner to arrange a private channel. [Report a vulnerability](https://github.com/andrewginns/nanokvm-comet-mobile/security/advisories/new)

## Supported releases

Security fixes target the current production release of each app. Use the download for your appliance in the README to identify the current signed APK and source tag. Older public releases and debug snapshots are superseded. [Downloads](README.md)

## What to include

Include the app name, version and build, Android version, appliance model and firmware, selected video transport, steps to reproduce and observed impact. For NanoKVM appliance controls, identify any power, network, terminal or other persistent operations involved. Redact private addresses, certificate fingerprints, credentials, typed input and remote screens. Maintainers coordinate validation, remediation, credit and disclosure through the private advisory.

## Security model

Both apps use HTTPS and scope certificate pins and optional protected passwords to an individual connection. The NanoKVM model also covers appliance administration and WebRTC endpoints. Comet uses its selected HTTPS origin for sign-in, console control and Direct H.264. [NanoKVM technical security model](docs/SECURITY.md) · [Comet security](release/comet/SECURITY.md)

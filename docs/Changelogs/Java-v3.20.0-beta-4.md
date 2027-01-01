# ExtraBiomes for Java Edition v3.20.0 Beta 4
A small maintenance beta with no gameplay changes.

# Changes
- Updated the mod loaders and library versions that ExtraBiomes is built against.

## Build tools and security
- **Gradle** updated to 9.9.4 (8.14.9 on 1.20.1), fixing several published [Gradle security advisories](https://github.com/gradle/gradle/security/advisories), including [CVE-2026-22865](https://github.com/gradle/gradle/security/advisories/GHSA-mqwm-5m85-gmcv) and [CVE-2026-22816](https://github.com/gradle/gradle/security/advisories/GHSA-w78c-w6vf-rw82) on 1.20.1. ([#497](https://github.com/finleyaubin/ExtraBiomes/issues/497))
- **Pillow** (used by our Python tools) now requires 13.0.0, fixing [CVE-2026-112902](https://osv.dev/vulnerability/PYSEC-2026-4363), [CVE-2026-128067](https://osv.dev/vulnerability/GHSA-xcvg-w56q-r89m), [CVE-2026-128066](https://github.com/python-pillow/Pillow/security/advisories/GHSA-wqgw-9xfh-qf2g) and [GHSA-78g4-xqwv-q3g8](https://github.com/python-pillow/Pillow/security/advisories/GHSA-78g4-xqwv-q3g8). ([#499](https://github.com/finleyaubin/ExtraBiomes/issues/499))
- **NeoForge** builds now use a patched version where one is available, for [GHSA-w776-qpv9-86xq](https://github.com/neoforged/NeoForge/security/advisories/GHSA-w776-qpv9-86xq), [GHSA-cpm9-qrxg-6x27](https://github.com/neoforged/NeoForge/security/advisories/GHSA-cpm9-qrxg-6x27) and [GHSA-xmvj-vxj4-4846](https://github.com/neoforged/NeoForge/security/advisories/GHSA-xmvj-vxj4-4846). No patched version is listed yet for 1.20.2, 1.21.10 or 26.4. ([#498](https://github.com/finleyaubin/ExtraBiomes/issues/498))

**Running a NeoForge server?** Updating ExtraBiomes doesn't update NeoForge, so make sure you update NeoForge itself to get these fixes.

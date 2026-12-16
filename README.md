<div align="center">
  <img src="browser/src/main/res/mipmap-xxxhdpi/ic_launcher.png" width="112" alt="Veil icon" />
  <h1>Veil</h1>
  <p><strong>Privacy-focused I2P browsing</strong></p>
  <p><em>Secure by default. Configurable by choice.</em></p>
  <p><a href="https://github.com/0x44616D69616E/i2p-android">i2p-android</a> · <a href="https://github.com/0x44616D69616E/Veil/releases">Releases</a> · <a href="RELEASE_NOTES.md">Release notes</a></p>
  <p><a href="#getting-started">Getting started</a> · <a href="#recommended-security-settings-and-controls">Security settings</a> · <a href="#faq">FAQ</a> · <a href="#build-from-source">Build from source</a></p>
  <h2>Download</h2>
  <p><a href="https://github.com/0x44616D69616E/Veil/releases/download/v0.2.4/Veil-v0.2.4.apk"><strong>Download Veil v0.2.4 APK</strong></a></p>
  <p>Android 10+ · v0.2.4 · Requires Umbra</p>
</div>

## Overview

Veil is a GeckoView-based Android browser intended for I2P browsing. The browser and router are distributed independently: this repository contains the browser only; obtain [Umbra](https://github.com/0x44616D69616E/Umbra) separately.

## Privacy defaults

- Strict Umbra VPN protection and protected-client membership are required before browsing.
- Fresh installations request fingerprint resistance and Base32-only navigation; cookies, JavaScript, WebRTC, WebGL, web storage, downloadable fonts, service workers and persistent browsing are disabled by default.
- Clearnet outproxy access is not enabled by default. Explicit optional exit access changes the privacy boundary.
- Deliberately saved preferences are retained when upgrading. No automatic fallback to direct internet access or a different router.

Gecko preferences and navigation restrictions are not a substitute for verified engine-level isolation. Standalone browsing remains unavailable until equivalent network confinement is implemented.

## Getting started

1. Install Umbra and Veil using APKs signed with the same suite certificate.
2. Start Umbra with the Veil or Unified profile; complete Android Always-on VPN and lockdown configuration.
3. Once protection and the HTTP proxy are ready, open Veil and browse I2P addresses.

See [security notes](docs/SECURITY.md) and [build documentation](docs/BUILD.md).

## Recommended security settings and controls

Open **Privacy settings** from the navigation menu. Fresh installs request restrictive settings; review saved preferences after upgrades.

| Control | Recommended | Effect and tradeoff |
|---|---|---|
| Routing | Umbra Veil or Unified, strict guard | Requires protected membership and lockdown; standalone browsing is unavailable. |
| Require Base32 addresses | On | Limits navigation to cryptographic I2P hostnames; friendly names may fail. |
| Resist fingerprinting | On | Requests Gecko resistance; not a guarantee of an indistinguishable fingerprint. |
| Block all cookies | On | Reduces cookie tracking; may break sign-in and sessions. |
| JavaScript, WebGL, WebRTC | Off | Reduces active-content and fingerprinting exposure; interactive sites may break. |
| Web storage, service workers, persistent profile | Off | Reduces retained identifiers and background scripts; site state may be lost. |
| Downloadable fonts, media autoplay | Off | Reduces exposure and unsolicited media; appearance/playback may differ. |
| Load images | On by default; off for reduced content exposure | Disabling images saves bandwidth and may reduce requests but changes rendering. |
| Require HTTPS | Off by default; enable where destinations support it | Adds TLS and blocks HTTP navigation; many I2P sites offer only HTTP. |
| Allow clearnet through configured I2P outproxy | Off | Exit operator adds a trust boundary and may observe destinations or unencrypted content. |
| Allow screenshots | On in this release; turn off for sensitive screen content | Android capture restriction is not protection against external cameras or a compromised OS. |

Apply settings explicitly; Restore defaults restores preferences, not a forensic wipe. New identity requests destination rotation and fresh browser state; it cannot guarantee unlinkability. Clear stored browser profile removes local data through ordinary deletion. Navigation policies and Gecko preferences are not a per-resource firewall.

## FAQ

**Why do some sites look broken?** Cookies, scripts, fonts or storage may be necessary for a site. Enable only what you need, understanding the extra exposure; restore restrictive settings afterward.

**Can I use Veil without Umbra?** Not in this release. Standalone is gated until equivalent confinement is implemented.

**Is an HTTP I2P site the same as HTTPS?** No. I2P transport and TLS provide different protections. HTTP does not provide TLS website authentication.

**Can I browse the ordinary web?** Not by default. Explicitly configured outproxy access requires both router and browser opt-in. It changes the trust boundary; no direct fallback is intended.

**Does New identity make me untraceable?** No. Router identity, behavior, timing and site-side records can still link activity. Rotation and cleanup need independent verification.

**What does Verify I2P prove?** It checks reachability through the configured proxy, not absence of network leaks, socket authenticity or anonymity.

## Security and trust boundaries

The suite uses signature-protected status/control IPC with package, UID, signer and operation checks. This does not authenticate raw loopback SAM or HTTP proxy sockets. A malicious local app may interfere with these sockets. Shared routing pools resources and policies; embedded routing uses a separate router state where supported, without the shared VPN guard. Neither mode guarantees anonymity. Screenshots are enabled by default.

**Validation status:** This release has not undergone an independent security audit. Live network isolation and full device interoperability have not been independently verified. Do not rely on unvalidated protections for high-risk activity. No runtime post-quantum channel is implemented.

## Verify official APKs

Official APK file SHA-256:

`36c8274a6d37b50095fa418332f8c5bf57845e85310e5cef262b92b98c29f259`

Official APK signing certificate SHA-256:

`8895bcfc9c9883ecd7d36e8b02543a87333940527baf5c3a8fee882316c80847`

Use `apksigner verify --print-certs` on the downloaded APK and compare the certificate SHA-256 digest with a separately trusted fingerprint. This is the certificate digest, not the APK file hash. Self-built APKs use your own signing certificate.

## Build from source

See [build documentation](docs/BUILD.md). Use a single persistent suite signing certificate for all four applications. Existing suite installations signed with that certificate can be updated without uninstalling; differently signed legacy installs require a one-time migration. Back up wanted data, and disable old VPN lockdown before uninstalling an old router. Never regenerate an existing key or publish its private material.

Install Termux from a maintained distribution, run `termux-setup-storage` once and grant access. Use an unrestricted connection for dependency downloads (Umbra lockdown may block Termux). The command clones the exact release tag into a new directory, initializes a signing identity only if both key files are absent, and builds a signed APK. Self-built APKs use your own certificate, not the official release certificate; use the same local key for all four apps. A self-built APK cannot update an official APK signed with a different key.

```bash
bash -ec '
pkg install -y git openjdk-21 coreutils
test -w /sdcard/Download || { echo "Run termux-setup-storage and grant access first."; exit 1; }
W=$(mktemp -d "$HOME/i2p-build.XXXXXXXX")
D="$HOME/.local/share/i2p-suite/signing"
if [ ! -e "$D/suite.p12" ] && [ ! -e "$D/certificate.sha256" ]; then
    git clone --branch v0.2.5 --single-branch --depth 1 https://github.com/0x44616D69616E/Umbra.git "$W/signing"
    printf "%s  %s\n" "aa72f82df6639051f82709ee6a3781075850e74ad1eed5f5770fae6d14842722" "$W/signing/scripts/init-signing.sh" | sha256sum -c -
    bash "$W/signing/scripts/init-signing.sh"
fi
test -s "$D/suite.p12" && test -s "$D/certificate.sha256" || { echo "Incomplete signing identity; recover it before building."; exit 1; }
unset SUITE_KEY_PASSWORD
git clone --branch v0.2.4 --single-branch --depth 1 https://github.com/0x44616D69616E/Veil.git "$W/Veil"
cd "$W/Veil"
bash build-install-termux.sh
'
```

Expected APK: `/sdcard/Download/Veil-v0.2.4.apk`. Verify its signing certificate against the independently trusted suite fingerprint. See [build documentation](docs/BUILD.md) for signing and migration guidance.

## Part of i2p-android

[Umbra](https://github.com/0x44616D69616E/Umbra) · [Hush](https://github.com/0x44616D69616E/Hush) · [Shadowboard](https://github.com/0x44616D69616E/Shadowboard) · [i2p-android](https://github.com/0x44616D69616E/i2p-android)

[Third-party components and notices](THIRD_PARTY.md)

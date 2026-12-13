# Security model

Veil requires Umbra's strict VPN guard and verified protected-client membership before browsing. The guard drops direct client packets; the browser uses the HTTP proxy. There is no standalone browser mode in this release. Raw loopback proxy sockets are not authenticated by the signature-protected status API. Router transport and reseed connections use underlying network connectivity.

Fresh installations request Base32-only navigation, fingerprint resistance and restrictive browser preferences. GeckoView preferences and top-level navigation checks are not a per-resource firewall, and their effectiveness needs independent validation. Scripts, fonts, WebGL, WebRTC, cookies, persistent storage and service workers can increase fingerprinting, tracking or active-content exposure. Enabling them may improve compatibility at a privacy cost. Screenshots are allowed by default.

Clearnet exit access requires explicit router and browser configuration. Exit operators may observe destinations or unencrypted content. HTTPS provides a distinct authentication and encryption layer. Identity rotation and profile clearing do not guarantee unlinkability or forensic deletion.

No independent audit or comprehensive live leak test has been completed. See the [recommended settings](../README.md#recommended-security-settings-and-controls) and [Umbra security model](https://github.com/0x44616D69616E/Umbra/blob/HEAD/docs/SECURITY.md).

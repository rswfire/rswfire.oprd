import type { CapacitorConfig } from "@capacitor/cli";

/**
 * The archive's Android app: every page (out-app/, made by scripts/app-copy.mjs) inside the APK, loaded
 * from the phone at https://localhost; its source files open from oprdvolunteerabuse.org
 * (components/AppFiles.tsx). MainActivity serves each page address its own index.html.
 */
const config: CapacitorConfig = {
    appId: "org.oprdvolunteerabuse.www",
    appName: "OPRD Volunteer Abuse",
    webDir: "out-app",
    server: {
        androidScheme: "https",
    },
    android: {
        allowMixedContent: false,
        // The WebView is inspectable from a computer only in a build made for that (APP_WEBVIEW_DEBUG=1).
        webContentsDebuggingEnabled: process.env["APP_WEBVIEW_DEBUG"] === "1",
    },
};

export default config;

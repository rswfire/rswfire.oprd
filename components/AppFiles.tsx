"use client";

import { useEffect } from "react";
import { Capacitor, registerPlugin } from "@capacitor/core";
import { isSourceFile, SITE } from "@/lib/sourceFiles.mjs";

/** The app's own plugin (android/.../ArchiveFilesPlugin.java): a file saved on the phone the first time, then opened. */
const ArchiveFiles = registerPlugin<{ open(options: { url: string }): Promise<void> }>("ArchiveFiles");

/**
 * In the Android app only. A tap on a source file (lib/sourceFiles.mjs) opens it from
 * oprdvolunteerabuse.org: saved on the phone the first time, opened from the phone after. A link to a
 * page of oprdvolunteerabuse.org opens the app's own copy of that page. On the web it does nothing.
 */
export default function AppFiles() {
    useEffect(() => {
        if (!Capacitor.isNativePlatform()) return;
        const onClick = (e: MouseEvent) => {
            if (e.button !== 0) return;
            const a = e.target instanceof Element ? e.target.closest("a[href]") : null;
            if (!(a instanceof HTMLAnchorElement)) return;
            const url = new URL(a.href, window.location.href);
            const site = url.origin === SITE || url.origin === "https://www.oprdvolunteerabuse.org";
            if (url.host !== window.location.host && !site) return;
            if (isSourceFile(url.pathname)) {
                e.preventDefault();
                e.stopPropagation();
                ArchiveFiles.open({ url: SITE + url.pathname }).catch(() =>
                    window.alert("This file opens from oprdvolunteerabuse.org. The first time, that needs a connection."),
                );
            } else if (site) {
                e.preventDefault();
                e.stopPropagation();
                window.location.assign(url.pathname + url.search + url.hash);
            }
        };
        document.addEventListener("click", onClick, true);
        return () => document.removeEventListener("click", onClick, true);
    }, []);
    return null;
}

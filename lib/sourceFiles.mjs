// The archive's source files: the PDFs, emails, zips, record attachments and a record's own text
// files. The Android app carries every page but leaves these on oprdvolunteerabuse.org, where a tap
// opens them (components/AppFiles.tsx); scripts/app-copy.mjs leaves them out of the app's pages.

export const SITE = "https://oprdvolunteerabuse.org";

/** True when a path on the site is a source file, not a page or what a page draws with. */
export function isSourceFile(path) {
    const p = decodeURIComponent(path).toLowerCase();
    if (/\.(pdf|eml|zip)$/.test(p)) return true;
    if (/^\/records\/.+\/attachments\//.test(p)) return true;
    // A page's own data (index.txt, __next.*.txt) stays with the page.
    return /^\/records\/.*\.txt$/.test(p) && !/\/(index|__next\.[^/]*)\.txt$/.test(p);
}

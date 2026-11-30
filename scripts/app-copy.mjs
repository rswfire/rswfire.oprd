// The Android app's pages: out/ (npm run build) copied to out-app/ without the source files
// (lib/sourceFiles.mjs), which the app opens from oprdvolunteerabuse.org. Capacitor packs out-app/.

import { cpSync, existsSync, rmSync, statSync } from "node:fs";
import { relative, sep } from "node:path";
import { isSourceFile } from "../lib/sourceFiles.mjs";

const from = "out";
const to = "out-app";
if (!existsSync(`${from}/index.html`)) {
    console.error("No site build in out/: run npm run build first.");
    process.exit(1);
}

rmSync(to, { recursive: true, force: true });
let kept = 0;
let keptBytes = 0;
let left = 0;
let leftBytes = 0;
cpSync(from, to, {
    recursive: true,
    filter: (src) => {
        const st = statSync(src);
        if (st.isDirectory()) return true;
        const path = "/" + relative(from, src).split(sep).join("/");
        if (isSourceFile(path)) {
            left++;
            leftBytes += st.size;
            return false;
        }
        kept++;
        keptBytes += st.size;
        return true;
    },
});

const mb = (n) => `${(n / 1048576).toFixed(0)} MB`;
console.log(`out-app: ${kept} files, ${mb(keptBytes)}; left on the site: ${left} files, ${mb(leftBytes)}`);

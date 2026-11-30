// app/(archive)/privacy/page.tsx
//
// What the site and its Android app collect, said plainly, as OpenRecordsOregon.org's Privacy
// Settings page says it. The analytics switch itself stays at /analytics.
import type { Metadata } from "next";
import { withShare } from "@/lib/share";
import SectionPage from "@/components/SectionPage";

export const metadata: Metadata = withShare({
    title: "Privacy",
    description: "What this site and its Android app collect: analytics, which can be turned off, the contact form, and the list.",
});

const link = "text-emerald-700 underline underline-offset-2";

export default function PrivacyPage() {
    return (
        <SectionPage emblem="Shield" title="PRIVACY">
            <div className="space-y-8 text-base">
                <section className="space-y-3">
                    <h2 className="text-lg font-bold text-gray-900">Analytics.</h2>
                    <p>
                        This site counts its visits with Matomo, which runs on my own server, at rswfire.com. It records your address, the page, the time, the page you came
                        from, your browser, operating system, device, and screen size, your language, and the city, region, and country your address places you in. It sets
                        no cookies. Nothing it records is sold or shared.
                    </p>
                    <p>
                        Analytics can be turned off for your browser at <a href="/analytics/" className={link}>Analytics</a>.
                    </p>
                </section>
                <section className="space-y-3">
                    <h2 className="text-lg font-bold text-gray-900">Hosting.</h2>
                    <p>This site is hosted on GitHub Pages. GitHub logs the address of each visit for its own security, under GitHub’s privacy statement.</p>
                </section>
                <section className="space-y-3">
                    <h2 className="text-lg font-bold text-gray-900">The contact form.</h2>
                    <p>
                        The <a href="/contact/" className={link}>contact form</a> sends what you type to my server at rswfire.com: your email, your name if you give it, and
                        your message, with the address it came from. The message is emailed to me. If you check the box to follow the record, your email is added to the list.
                    </p>
                </section>
                <section className="space-y-3">
                    <h2 className="text-lg font-bold text-gray-900">Follow the Record.</h2>
                    <p>The list keeps your email address. Every email it sends has a link that takes you off the list.</p>
                </section>
                <section className="space-y-3">
                    <h2 className="text-lg font-bold text-gray-900">In your browser.</h2>
                    <p>
                        The site keeps two settings in your browser: whether analytics count you, and whether the notice before an email file opens is shown. Neither leaves
                        your device.
                    </p>
                </section>
                <section className="space-y-3">
                    <h2 className="text-lg font-bold text-gray-900">The Android app.</h2>
                    <p>
                        The app holds every page of this site on the phone. Analytics count the app as they count the site. A source file you open, a PDF, an email, or an
                        attachment, is saved in the app’s own storage on the phone, so it opens again without a connection. Uninstalling the app removes it. The app has no
                        account and asks for no permission but the internet.
                    </p>
                </section>
            </div>
        </SectionPage>
    );
}

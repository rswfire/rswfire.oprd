package org.oprdvolunteerabuse.www;

import android.net.Uri;
import android.os.Bundle;
import android.webkit.WebResourceRequest;
import android.webkit.WebResourceResponse;
import android.webkit.WebView;
import com.getcapacitor.Bridge;
import com.getcapacitor.BridgeActivity;
import com.getcapacitor.BridgeWebViewClient;
import java.io.IOException;
import java.io.InputStream;
import java.util.Map;

public class MainActivity extends BridgeActivity {

    @Override
    public void onCreate(Bundle savedInstanceState) {
        registerPlugin(ArchiveFilesPlugin.class);
        super.onCreate(savedInstanceState);
        bridge.setWebViewClient(new Pages(bridge));
    }

    /**
     * The archive is a page per address (/testimony/ is testimony/index.html), where Capacitor would
     * answer every address without a file extension with the home page. Each address is asked for as
     * its own index.html, and one the app does not have as the archive's 404 page.
     */
    private static final class Pages extends BridgeWebViewClient {

        private final android.content.Context context;

        Pages(Bridge bridge) {
            super(bridge);
            this.context = bridge.getContext();
        }

        @Override
        public WebResourceResponse shouldInterceptRequest(WebView view, WebResourceRequest request) {
            Uri url = request.getUrl();
            String path = url.getPath();
            String last = url.getLastPathSegment();
            if ("localhost".equals(url.getHost()) && path != null && last != null && !last.contains(".")) {
                String page = (path.endsWith("/") ? path : path + "/") + "index.html";
                if (!has(page)) page = "/404.html";
                return super.shouldInterceptRequest(view, new Asked(request, url.buildUpon().path(page).build()));
            }
            return super.shouldInterceptRequest(view, request);
        }

        private boolean has(String page) {
            try (InputStream in = context.getAssets().open("public" + page)) {
                return true;
            } catch (IOException e) {
                return false;
            }
        }
    }

    /** The request as made, at another address. */
    private static final class Asked implements WebResourceRequest {

        private final WebResourceRequest request;
        private final Uri url;

        Asked(WebResourceRequest request, Uri url) {
            this.request = request;
            this.url = url;
        }

        @Override
        public Uri getUrl() {
            return url;
        }

        @Override
        public boolean isForMainFrame() {
            return request.isForMainFrame();
        }

        @Override
        public boolean isRedirect() {
            return request.isRedirect();
        }

        @Override
        public boolean hasGesture() {
            return request.hasGesture();
        }

        @Override
        public String getMethod() {
            return request.getMethod();
        }

        @Override
        public Map<String, String> getRequestHeaders() {
            return request.getRequestHeaders();
        }
    }
}

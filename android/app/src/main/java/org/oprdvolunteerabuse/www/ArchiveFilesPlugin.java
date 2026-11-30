package org.oprdvolunteerabuse.www;

import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.net.Uri;
import android.webkit.MimeTypeMap;
import androidx.core.content.FileProvider;
import com.getcapacitor.Plugin;
import com.getcapacitor.PluginCall;
import com.getcapacitor.PluginMethod;
import com.getcapacitor.annotation.CapacitorPlugin;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;

/**
 * A source file of the site, opened on the phone: saved from the site the first time (under the app's
 * files, in a folder at the file's own address, named as the site names it), then opened from there
 * with whatever app the phone has for its kind. A file the phone has no app for opens in the browser.
 */
@CapacitorPlugin(name = "ArchiveFiles")
public class ArchiveFilesPlugin extends Plugin {

    private static final String SITE = "https://oprdvolunteerabuse.org/";

    @PluginMethod
    public void open(PluginCall call) {
        String url = call.getString("url", "");
        if (!url.startsWith(SITE)) {
            call.reject("Not a file of oprdvolunteerabuse.org.");
            return;
        }
        new Thread(() -> {
            Uri remote = Uri.parse(url);
            File folder = new File(new File(getContext().getFilesDir(), "archive"), remote.getPath());
            File file = kept(folder);
            if (file == null) {
                try {
                    file = save(url, folder);
                } catch (IOException e) {
                    call.reject("Could not reach " + SITE);
                    return;
                }
            }
            String fileName = file.getName();
            String ext = fileName.contains(".") ? fileName.substring(fileName.lastIndexOf('.') + 1).toLowerCase() : "";
            String type = MimeTypeMap.getSingleton().getMimeTypeFromExtension(ext);
            Uri local = FileProvider.getUriForFile(getContext(), getContext().getPackageName() + ".fileprovider", file);
            Intent view = new Intent(Intent.ACTION_VIEW)
                .setDataAndType(local, type != null ? type : "application/octet-stream")
                .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION | Intent.FLAG_ACTIVITY_NEW_TASK);
            try {
                getContext().startActivity(view);
            } catch (ActivityNotFoundException e) {
                getContext().startActivity(new Intent(Intent.ACTION_VIEW, remote).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
            }
            call.resolve();
        }).start();
    }

    /** The file already saved for this address, if a whole one is there. */
    private static File kept(File folder) {
        File[] files = folder.listFiles();
        if (files == null) return null;
        for (File f : files) {
            if (f.isFile() && !f.getName().endsWith(".part")) return f;
        }
        return null;
    }

    /**
     * Saved under the name the site gives it (Content-Disposition), else the address's last part, with
     * an extension from its type when the name has none. Written beside and moved into place only when
     * whole, so a cut download is never kept.
     */
    private static File save(String url, File folder) throws IOException {
        if (!folder.isDirectory() && !folder.mkdirs()) throw new IOException("No folder for " + folder);
        HttpURLConnection conn = (HttpURLConnection) new URL(url).openConnection();
        conn.setConnectTimeout(15000);
        conn.setReadTimeout(30000);
        File part = null;
        try {
            if (conn.getResponseCode() != HttpURLConnection.HTTP_OK) throw new IOException("HTTP " + conn.getResponseCode());
            String name = name(conn.getHeaderField("Content-Disposition"), Uri.parse(url).getLastPathSegment());
            if (!name.contains(".")) {
                String type = conn.getContentType();
                String ext = type == null ? null : MimeTypeMap.getSingleton().getExtensionFromMimeType(type.split(";")[0].trim());
                if (ext != null) name = name + "." + ext;
            }
            File file = new File(folder, name);
            part = new File(folder, name + ".part");
            long expected = conn.getContentLengthLong();
            long written = 0;
            try (InputStream in = conn.getInputStream(); OutputStream out = new FileOutputStream(part)) {
                byte[] buf = new byte[65536];
                int n;
                while ((n = in.read(buf)) != -1) {
                    out.write(buf, 0, n);
                    written += n;
                }
            }
            if (expected >= 0 && written != expected) throw new IOException("Cut short");
            if (!part.renameTo(file)) throw new IOException("Could not keep " + file);
            return file;
        } catch (IOException e) {
            if (part != null) part.delete();
            throw e;
        } finally {
            conn.disconnect();
        }
    }

    /** A file name safe to keep: the one Content-Disposition gives, else the fallback. */
    private static String name(String disposition, String fallback) {
        String name = null;
        if (disposition != null) {
            java.util.regex.Matcher m = java.util.regex.Pattern.compile("filename\\*?=(?:UTF-8'')?\"?([^\";]+)\"?", java.util.regex.Pattern.CASE_INSENSITIVE).matcher(disposition);
            if (m.find()) name = Uri.decode(m.group(1));
        }
        if (name == null || name.isEmpty()) name = fallback != null ? fallback : "file";
        name = name.replaceAll("[\\\\/:*?\"<>|]", "_");
        return name.isEmpty() ? "file" : name;
    }
}

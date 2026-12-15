package org.obsandroid.port;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageInfo;
import android.net.Uri;
import android.util.Log;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.lang.ref.WeakReference;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Comprobador ligero de actualizaciones contra GitHub Releases.
 * Consulta la última release una vez por proceso (con cooldown de 6 h)
 * y notifica al usuario si existe una versión más reciente.
 */
final class UpdateChecker {
    private static final String TAG = "UpdateChecker";
    private static final String LATEST_RELEASE_API =
        "https://api.github.com/repos/kuromi04/obsAndroidbykuromi04/releases/latest";
    private static final String PREFS_NAME = "obs_update_checker";
    private static final String KEY_SNOOZE_UNTIL_MS = "snooze_until_ms";
    private static final String KEY_ETAG = "latest_etag";
    private static final String KEY_SKIPPED_TAG = "skipped_tag";
    private static final long SNOOZE_INTERVAL_MS = 6L * 60L * 60L * 1000L; // 6 horas solo al pulsar "Más tarde"

    private static final AtomicBoolean sCheckedThisProcess = new AtomicBoolean(false);

    private UpdateChecker() {}

    static void checkIfNeeded(Activity activity) {
        if (activity == null) return;
        if (!sCheckedThisProcess.compareAndSet(false, true)) return;

        Context appCtx = activity.getApplicationContext();
        SharedPreferences prefs = appCtx.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        long now = System.currentTimeMillis();
        long snoozeUntil = prefs.getLong(KEY_SNOOZE_UNTIL_MS, 0L);
        if (now < snoozeUntil) {
            return;
        }

        String currentVersion = getInstalledVersionName(appCtx);
        String cachedEtag = prefs.getString(KEY_ETAG, "");
        WeakReference<Activity> actRef = new WeakReference<>(activity);

        Thread worker = new Thread(() -> {
            try {
                HttpURLConnection conn = (HttpURLConnection) new URL(LATEST_RELEASE_API).openConnection();
                conn.setRequestMethod("GET");
                conn.setConnectTimeout(5000);
                conn.setReadTimeout(5000);
                conn.setRequestProperty("Accept", "application/vnd.github+json");
                conn.setRequestProperty("User-Agent", "obsAndroidbykuromi04/" + currentVersion);
                if (!cachedEtag.isEmpty()) {
                    conn.setRequestProperty("If-None-Match", cachedEtag);
                }

                int code = conn.getResponseCode();
                if (code == HttpURLConnection.HTTP_NOT_MODIFIED) {
                    conn.disconnect();
                    return;
                }
                if (code != HttpURLConnection.HTTP_OK) {
                    conn.disconnect();
                    return;
                }

                String newEtag = conn.getHeaderField("ETag");

                StringBuilder sb = new StringBuilder();
                try (BufferedReader br = new BufferedReader(
                        new InputStreamReader(conn.getInputStream(), StandardCharsets.UTF_8))) {
                    String line;
                    while ((line = br.readLine()) != null) {
                        sb.append(line);
                    }
                } finally {
                    conn.disconnect();
                }

                JSONObject json = new JSONObject(sb.toString());
                if (json.optBoolean("draft", false) || json.optBoolean("prerelease", false)) {
                    return;
                }

                String tagName = json.optString("tag_name", "").trim();
                if (tagName.isEmpty()) return;

                String skippedTag = prefs.getString(KEY_SKIPPED_TAG, "");
                if (tagName.equals(skippedTag)) return;

                if (!isNewerVersion(tagName, currentVersion)) {
                    if (newEtag != null && !newEtag.isEmpty()) {
                        prefs.edit().putString(KEY_ETAG, newEtag).apply();
                    }
                    return;
                }

                String releaseUrl = json.optString("html_url",
                    "https://github.com/kuromi04/obsAndroidbykuromi04/releases/latest");
                String downloadUrl = findApkDownloadUrl(json, releaseUrl);
                String body = json.optString("body", "").trim();
                if (body.length() > 450) {
                    body = body.substring(0, 447).trim() + "...";
                }

                String finalBody = body;
                Activity ui = actRef.get();
                if (ui == null || ui.isFinishing() || ui.isDestroyed()) return;

                ui.runOnUiThread(() -> showUpdateDialog(ui, prefs, currentVersion, tagName, finalBody, downloadUrl));
            } catch (Exception e) {
                Log.d(TAG, "Update check skipped: " + e.getMessage());
            }
        }, "obs-update-check");
        worker.setDaemon(true);
        worker.start();
    }

    private static void showUpdateDialog(
            Activity activity,
            SharedPreferences prefs,
            String currentVersion,
            String latestTag,
            String notes,
            String downloadUrl) {
        if (activity.isFinishing() || activity.isDestroyed()) return;

        StringBuilder msg = new StringBuilder();
        msg.append("Hay una nueva versión disponible.\n\n")
           .append("• Instalada: ").append(stripBuildMeta(currentVersion)).append('\n')
           .append("• Nueva: ").append(latestTag);
        if (!notes.isEmpty()) {
            msg.append("\n\nNovedades:\n").append(notes);
        }

        new AlertDialog.Builder(activity)
            .setTitle("Actualización disponible (" + latestTag + ")")
            .setMessage(msg.toString())
            .setPositiveButton("Descargar", (dialog, which) -> {
                try {
                    Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(downloadUrl));
                    intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                    activity.startActivity(intent);
                } catch (Exception e) {
                    Log.w(TAG, "Could not open update URL", e);
                }
            })
            .setNeutralButton("Omitir versión", (dialog, which) ->
                prefs.edit().putString(KEY_SKIPPED_TAG, latestTag).apply())
            .setNegativeButton("Más tarde", (dialog, which) ->
                prefs.edit().putLong(KEY_SNOOZE_UNTIL_MS, System.currentTimeMillis() + SNOOZE_INTERVAL_MS).apply())
            .show();
    }

    private static String findApkDownloadUrl(JSONObject releaseJson, String fallbackUrl) {
        JSONArray assets = releaseJson.optJSONArray("assets");
        if (assets != null) {
            for (int i = 0; i < assets.length(); i++) {
                JSONObject asset = assets.optJSONObject(i);
                if (asset == null) continue;
                String name = asset.optString("name", "").toLowerCase();
                String url = asset.optString("browser_download_url", "");
                if (name.endsWith(".apk") && !url.isEmpty()) {
                    return url;
                }
            }
        }
        return fallbackUrl;
    }

    private static String getInstalledVersionName(Context ctx) {
        try {
            PackageInfo info = ctx.getPackageManager().getPackageInfo(ctx.getPackageName(), 0);
            return info.versionName != null ? info.versionName : "0.0.0";
        } catch (Exception e) {
            return "0.0.0";
        }
    }

    private static String stripBuildMeta(String ver) {
        if (ver == null) return "0.0.0";
        String clean = ver.trim();
        if (clean.startsWith("v") || clean.startsWith("V")) {
            clean = clean.substring(1);
        }
        int plus = clean.indexOf('+');
        if (plus >= 0) clean = clean.substring(0, plus);
        int dash = clean.indexOf('-');
        if (dash >= 0) clean = clean.substring(0, dash);
        return clean;
    }

    static boolean isNewerVersion(String remoteTag, String localVersion) {
        int[] remote = parseSemver(stripBuildMeta(remoteTag));
        int[] local = parseSemver(stripBuildMeta(localVersion));
        for (int i = 0; i < 3; i++) {
            if (remote[i] != local[i]) {
                return remote[i] > local[i];
            }
        }
        return false;
    }

    private static int[] parseSemver(String ver) {
        int[] parts = new int[]{0, 0, 0};
        if (ver == null || ver.isEmpty()) return parts;
        String[] tokens = ver.split("\\.");
        for (int i = 0; i < Math.min(3, tokens.length); i++) {
            try {
                parts[i] = Integer.parseInt(tokens[i].replaceAll("[^0-9]", ""));
            } catch (NumberFormatException ignored) {
                parts[i] = 0;
            }
        }
        return parts;
    }
}

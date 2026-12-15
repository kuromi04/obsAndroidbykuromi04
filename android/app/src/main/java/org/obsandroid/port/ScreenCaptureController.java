// SPDX-License-Identifier: GPL-2.0-or-later
package org.obsandroid.port;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.widget.Toast;

/** Consent is an explicit user action, never a side effect of loading a scene. */
public final class ScreenCaptureController {
    private static volatile boolean requested;
    private static volatile boolean requesting;
    private static boolean manualRequest;
    private static volatile boolean audio;
    private static boolean videoRequested;
    private static boolean playbackRequested;
    private static boolean videoWithAudio;
    private static boolean sourceAudio;
    private static int sourceMaxDimension;
    private static volatile int maxDimension = 1280;
    private static volatile String lastState = "stopped";
    private static volatile String targetPackage;
    private static volatile String lastDetectedFgPkg;
    private static volatile long lastFgPollUptimeMs;
    private static volatile long targetLaunchGraceUntilMs;

    static void setTargetPackage(String pkg) {
        String clean = (pkg == null || pkg.isEmpty()) ? null : pkg;
        targetPackage = clean;
        lastDetectedFgPkg = clean;
        lastFgPollUptimeMs = 0L;
        targetLaunchGraceUntilMs = clean != null ? (android.os.SystemClock.uptimeMillis() + 4500L) : 0L;
    }

    static String getTargetPackage() {
        return targetPackage;
    }

    static boolean hasUsageStatsPermission(Context ctx) {
        if (ctx == null) return false;
        try {
            android.app.AppOpsManager appOps = ctx.getSystemService(android.app.AppOpsManager.class);
            if (appOps == null) return false;
            int mode = (android.os.Build.VERSION.SDK_INT >= 29)
                ? appOps.unsafeCheckOpNoThrow(android.app.AppOpsManager.OPSTR_GET_USAGE_STATS,
                    android.os.Process.myUid(), ctx.getPackageName())
                : appOps.checkOpNoThrow(android.app.AppOpsManager.OPSTR_GET_USAGE_STATS,
                    android.os.Process.myUid(), ctx.getPackageName());
            return mode == android.app.AppOpsManager.MODE_ALLOWED;
        } catch (Throwable ignored) {
            return false;
        }
    }

    static boolean shouldHoldFrame(Context ctx) {
        final String target = targetPackage;
        if (target == null) return false;
        // Always hold frame whenever any OBS UI activity is visible on screen
        if (ComposeStudioActivity.isForeground()
                || FlutterStudioActivity.isForeground()
                || QtObsActivity.isForeground()) {
            return true;
        }
        if (ctx == null || !hasUsageStatsPermission(ctx)) {
            return false;
        }
        long nowUp = android.os.SystemClock.uptimeMillis();
        if (nowUp - lastFgPollUptimeMs >= 250L) {
            lastFgPollUptimeMs = nowUp;
            try {
                android.app.usage.UsageStatsManager usm =
                    ctx.getSystemService(android.app.usage.UsageStatsManager.class);
                if (usm != null) {
                    long nowWall = System.currentTimeMillis();
                    android.app.usage.UsageEvents events = usm.queryEvents(nowWall - 5000L, nowWall);
                    if (events != null) {
                        android.app.usage.UsageEvents.Event ev = new android.app.usage.UsageEvents.Event();
                        String latestResumed = null;
                        while (events.hasNextEvent()) {
                            events.getNextEvent(ev);
                            if (ev.getEventType() == android.app.usage.UsageEvents.Event.ACTIVITY_RESUMED) {
                                String pkg = ev.getPackageName();
                                if (pkg != null && !pkg.isEmpty()
                                        && !"com.android.systemui".equals(pkg)
                                        && !"com.google.android.permissioncontroller".equals(pkg)
                                        && !"com.android.permissioncontroller".equals(pkg)) {
                                    latestResumed = pkg;
                                }
                            }
                        }
                        if (latestResumed != null) {
                            lastDetectedFgPkg = latestResumed;
                        }
                    }
                }
            } catch (Throwable ignored) {}
        }
        String fg = lastDetectedFgPkg;
        if (fg == null) return false;
        if (target.equals(fg)) return false;
        // During initial 4.5s launch grace window before target app finishes opening, only block OBS itself
        if (nowUp < targetLaunchGraceUntilMs && ctx.getPackageName().equals(fg)) {
            return true;
        }
        return !target.equals(fg);
    }

    private ScreenCaptureController() {}

    public static synchronized void configure(Context context, int kind, boolean enabled, boolean wantAudio, int maxDim) {
        if (kind == 2) { videoRequested = enabled; videoWithAudio = wantAudio; }
        else { playbackRequested = enabled; }
        requested = videoRequested || playbackRequested || manualRequest;
        audio = playbackRequested || (videoRequested && videoWithAudio);
        if (maxDim >= 720 && maxDim <= 2560) maxDimension = maxDim;
        if (CaptureService.screenActive) {
            CaptureService.startAction(context, new Intent(context, CaptureService.class)
                .setAction(requested ? CaptureService.SCREEN_AUDIO : CaptureService.STOP_SCREEN)
                .putExtra("audio", audio).putExtra("maxDim", maxDimension), requested);
        } else if (!requesting && !"denied".equals(lastState)) {
            lastState = requested ? "needs_permission" : "stopped";
        }
    }

    public static String status() {
        if (CaptureService.screenActive) return "active";
        if (requesting) return "requesting";
        if (!requested) return "stopped";
        return "stopped".equals(lastState) || "active".equals(lastState) ? "needs_permission" : lastState;
    }

    public static void request(Activity activity) {
        request(activity, false, 0);
    }

    static void requestFromSource(Activity activity, boolean audio, int maxDim) {
        request(activity, audio, maxDim >= 720 && maxDim <= 2560 ? maxDim : 1280);
    }

    private static void request(Activity activity, boolean captureAudio, int captureMaxDim) {
        if (activity == null) return;
        new Handler(Looper.getMainLooper()).post(() -> {
            if ( activity.isFinishing() || activity.isDestroyed() || requesting ) return;
            if ("starting".equals(lastState)) return;
            synchronized (ScreenCaptureController.class) {
                // Preserve an explicit request if capture callbacks change while the consent UI is open.
                manualRequest = !videoRequested && !playbackRequested;
                requested = true;
                requesting = true;
                sourceAudio = captureAudio;
                sourceMaxDimension = captureMaxDim;
            }
            lastState = "requesting";
            try {
                activity.startActivity(new Intent(activity, ScreenCapturePermissionActivity.class));
            } catch (Exception error) {
                synchronized (ScreenCaptureController.class) {
                    requesting = false;
                    manualRequest = false;
                    sourceMaxDimension = 0;
                }
                lastState = "error";
                Log.e("ObsScreenConsent", "Could not open the consent activity", error);
                Toast.makeText(activity, "No se pudo abrir el permiso de captura. Puedes reintentarlo.", Toast.LENGTH_LONG).show();
            }
        });
    }

    static void captureStopped(boolean failed) {
        lastState = failed ? "error" : "needs_permission";
    }

    static void complete(Activity activity, int resultCode, Intent consent) {
        final boolean granted = resultCode == Activity.RESULT_OK && consent != null;
        final boolean captureAudio;
        final int captureMaxDimension;
        synchronized (ScreenCaptureController.class) {
            captureAudio = sourceMaxDimension == 0 ? audio : sourceAudio || playbackRequested;
            captureMaxDimension = sourceMaxDimension == 0 ? maxDimension : sourceMaxDimension;
            sourceMaxDimension = 0;
            requesting = false;
            if (!granted) manualRequest = false;
        }
        if (!granted) {
            if (CaptureService.screenActive) {
                lastState = "active";
                return;
            }
            lastState = "denied";
            Toast.makeText(activity, "Captura sin activar. Puedes reintentarlo desde Pantalla.", Toast.LENGTH_LONG).show();
            return;
        }
        lastState = "starting";
        final android.content.Context appCtx = activity.getApplicationContext();
        try {
            activity.startForegroundService(new Intent(activity, CaptureService.class)
                .setAction(CaptureService.SCREEN).putExtra("resultCode", resultCode)
                .putExtra("consent", consent).putExtra("audio", captureAudio)
                .putExtra("maxDim", captureMaxDimension));
            final String launchPkg = targetPackage;
            if (launchPkg != null) {
                targetLaunchGraceUntilMs = android.os.SystemClock.uptimeMillis() + 4500L;
                lastDetectedFgPkg = launchPkg;
                new Handler(Looper.getMainLooper()).postDelayed(() -> {
                    try {
                        Intent launch = appCtx.getPackageManager().getLaunchIntentForPackage(launchPkg);
                        if (launch != null) {
                            launch.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                            appCtx.startActivity(launch);
                            FloatingSceneOverlay.onAppBackgrounded(appCtx);
                            Toast.makeText(appCtx, "Mostrando solo la app elegida · Si cambias de app la imagen se congela",
                                Toast.LENGTH_LONG).show();
                        }
                    } catch (Throwable t) {
                        Log.w("ObsScreenConsent", "Could not launch selected target app: " + launchPkg, t);
                    }
                }, 300L);
            }
        } catch (Exception error) {
            lastState = "error";
            Log.e("ObsScreenConsent", "Could not start the capture service", error);
            Toast.makeText(activity, "No se pudo iniciar la captura. Puedes reintentarlo.", Toast.LENGTH_LONG).show();
        }
    }
}

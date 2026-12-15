// SPDX-License-Identifier: GPL-2.0-or-later
package org.obsandroid.port;

import android.app.Activity;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.media.projection.MediaProjectionManager;
import android.os.Bundle;
import android.util.Log;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Built-in App / Screen chooser before MediaProjection consent so OEM ROMs (such as TECNO HiOS)
 * that strip Android 14's system single-app selector still let the user pick any installed app,
 * launch it automatically, and freeze OBS frames whenever returning to OBS controls.
 */
public final class ScreenCapturePermissionActivity extends Activity {
    private static final int SCREEN_PERMISSION = 1;
    private boolean finishedConsent;
    private boolean launchedSystemDialog;

    private static final class AppEntry {
        final String label;
        final String packageName;
        final Drawable icon;

        AppEntry(String label, String packageName, Drawable icon) {
            this.label = label;
            this.packageName = packageName;
            this.icon = icon;
        }
    }

    @Override
    public void onCreate(Bundle savedState) {
        super.onCreate(savedState);
        if (savedState != null) {
            launchedSystemDialog = savedState.getBoolean("launchedSystemDialog", false);
        }
        setContentView(buildPickerUi());
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putBoolean("launchedSystemDialog", launchedSystemDialog);
    }

    private View buildPickerUi() {
        int pad = dp(18);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(Color.parseColor("#0B0F17"));
        root.setPadding(pad, dp(36), pad, pad);

        TextView title = new TextView(this);
        title.setText("¿Qué quieres mostrar en directo?");
        title.setTextColor(Color.WHITE);
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 20);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        root.addView(title);

        TextView subtitle = new TextView(this);
        subtitle.setText("Elige una aplicación para abrirla automáticamente con tu cámara frontal activa (al volver a OBS la captura se congela para no mostrar tus controles), o comparte toda la pantalla.");
        subtitle.setTextColor(Color.parseColor("#9BA4B5"));
        subtitle.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        subtitle.setPadding(0, dp(6), 0, dp(14));
        root.addView(subtitle);

        // Full screen option button
        root.addView(buildOptionRow(
            null,
            "📱  Toda la pantalla del dispositivo",
            "Muestra cualquier pantalla o pestaña por la que navegues",
            "#1A2639",
            () -> startProjectionForTarget(null)
        ));

        TextView section = new TextView(this);
        section.setText("O ELIGE UNA APLICACIÓN ESPECÍFICA:");
        section.setTextColor(Color.parseColor("#D4AF37"));
        section.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        section.setTypeface(Typeface.DEFAULT_BOLD);
        section.setPadding(0, dp(14), 0, dp(8));
        root.addView(section);

        ScrollView scroll = new ScrollView(this);
        LinearLayout.LayoutParams scrollLp = new LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f);
        scroll.setLayoutParams(scrollLp);

        LinearLayout list = new LinearLayout(this);
        list.setOrientation(LinearLayout.VERTICAL);
        for (AppEntry app : loadLaunchableApps()) {
            list.addView(buildOptionRow(
                app.icon,
                app.label,
                app.packageName,
                "#141A26",
                () -> startProjectionForTarget(app.packageName)
            ));
        }
        scroll.addView(list);
        root.addView(scroll);

        TextView cancelBtn = new TextView(this);
        cancelBtn.setText("Cancelar");
        cancelBtn.setTextColor(Color.parseColor("#9BA4B5"));
        cancelBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
        cancelBtn.setGravity(Gravity.CENTER);
        cancelBtn.setPadding(0, dp(14), 0, dp(8));
        cancelBtn.setOnClickListener(v -> finishConsent(RESULT_CANCELED, null));
        root.addView(cancelBtn);

        return root;
    }

    private View buildOptionRow(Drawable icon, String titleText, String subText, String bgHex, Runnable onClick) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        int p = dp(12);
        row.setPadding(p, p, p, p);

        GradientDrawable bg = new GradientDrawable();
        bg.setColor(Color.parseColor(bgHex));
        bg.setCornerRadius(dp(12));
        bg.setStroke(dp(1), Color.parseColor("#263042"));
        row.setBackground(bg);

        LinearLayout.LayoutParams rowLp = new LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        rowLp.bottomMargin = dp(8);
        row.setLayoutParams(rowLp);

        if (icon != null) {
            ImageView iv = new ImageView(this);
            int sz = dp(36);
            LinearLayout.LayoutParams ivLp = new LinearLayout.LayoutParams(sz, sz);
            ivLp.rightMargin = dp(12);
            iv.setLayoutParams(ivLp);
            iv.setImageDrawable(icon);
            row.addView(iv);
        }

        LinearLayout texts = new LinearLayout(this);
        texts.setOrientation(LinearLayout.VERTICAL);
        texts.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));

        TextView t1 = new TextView(this);
        t1.setText(titleText);
        t1.setTextColor(Color.WHITE);
        t1.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
        t1.setTypeface(Typeface.DEFAULT_BOLD);
        texts.addView(t1);

        if (subText != null && !subText.isEmpty()) {
            TextView t2 = new TextView(this);
            t2.setText(subText);
            t2.setTextColor(Color.parseColor("#8A94A6"));
            t2.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11);
            texts.addView(t2);
        }

        row.addView(texts);
        row.setOnClickListener(v -> onClick.run());
        return row;
    }

    private List<AppEntry> loadLaunchableApps() {
        Map<String, AppEntry> unique = new LinkedHashMap<>();
        try {
            PackageManager pm = getPackageManager();
            String selfPkg = getPackageName();
            Intent mainIntent = new Intent(Intent.ACTION_MAIN, null);
            mainIntent.addCategory(Intent.CATEGORY_LAUNCHER);
            List<ResolveInfo> resolved = pm.queryIntentActivities(mainIntent, 0);
            List<AppEntry> entries = new ArrayList<>();
            if (resolved != null) {
                for (ResolveInfo ri : resolved) {
                    if (ri == null || ri.activityInfo == null) continue;
                    String pkg = ri.activityInfo.packageName;
                    if (pkg == null || pkg.equals(selfPkg) || unique.containsKey(pkg)) continue;
                    CharSequence cs = ri.loadLabel(pm);
                    String label = (cs != null && cs.length() > 0) ? cs.toString().trim() : pkg;
                    Drawable icon = null;
                    try { icon = ri.loadIcon(pm); } catch (Throwable ignored) {}
                    AppEntry entry = new AppEntry(label, pkg, icon);
                    unique.put(pkg, entry);
                    entries.add(entry);
                }
            }
            Collections.sort(entries, (a, b) -> a.label.compareToIgnoreCase(b.label));
            return entries;
        } catch (Throwable t) {
            Log.w("ObsScreenConsent", "Could not enumerate launchable apps", t);
            return new ArrayList<>(unique.values());
        }
    }

    private void startProjectionForTarget(String targetPkg) {
        if (launchedSystemDialog) return;
        launchedSystemDialog = true;
        ScreenCaptureController.setTargetPackage(targetPkg);
        try {
            MediaProjectionManager manager = getSystemService(MediaProjectionManager.class);
            if (manager == null) throw new IllegalStateException("MediaProjection unavailable");
            Intent captureIntent = (android.os.Build.VERSION.SDK_INT >= 34 && targetPkg == null)
                ? manager.createScreenCaptureIntent(android.media.projection.MediaProjectionConfig.createConfigForUserChoice())
                : manager.createScreenCaptureIntent();
            startActivityForResult(captureIntent, SCREEN_PERMISSION);
        } catch (Exception error) {
            Log.e("ObsScreenConsent", "Android could not show the consent dialog", error);
            finishConsent(RESULT_CANCELED, null);
        }
    }

    private int dp(int value) {
        return Math.round(TypedValue.applyDimension(
            TypedValue.COMPLEX_UNIT_DIP, value, getResources().getDisplayMetrics()));
    }

    @Override
    protected void onActivityResult(int request, int result, Intent data) {
        super.onActivityResult(request, result, data);
        if (request == SCREEN_PERMISSION) finishConsent(result, data);
    }

    private void finishConsent(int result, Intent data) {
        finishedConsent = true;
        ScreenCaptureController.complete(this, result, data);
        finish();
    }

    @Override
    protected void onDestroy() {
        if (isFinishing() && !finishedConsent) ScreenCaptureController.complete(this, RESULT_CANCELED, null);
        super.onDestroy();
    }
}

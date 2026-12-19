package io.github.gohoski.notpipe;

import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.CompoundButton;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.Toast;

import io.github.gohoski.notpipe.api.Manager;
import io.github.gohoski.notpipe.config.Config;
import io.github.gohoski.notpipe.config.ConfigManager;
import io.github.gohoski.notpipe.ui.InstanceSection;
import io.github.gohoski.notpipe.ui.watch.BaseWatchActivity;
import io.github.gohoski.notpipe.util.InstancesUpdater;
import io.github.gohoski.notpipe.util.LegacyTask;
import org.uikit.UikitConfig;

/**
 * Settings activity for managing API instances and app settings.
 * API instances are added programmatically, general settings are in the layout.
 */
public class SettingsActivity extends BaseWatchActivity implements InstancesUpdater.OnInstancesUpdatedListener {
    private LinearLayout apiInstancesContainer;
    private Button showInstancesButton;
    private CheckBox updateInstancesChk, streamPlaybackChk, convertVideosChk, asyncUriChk;
    private CheckBox fullscreenRotateChk;
    private CheckBox hideShortsRecChk, hideShortsSubsChk;
    private EditText shortLengthEdit;
    private Button clearCacheButton;
    private CheckBox autoClearCacheChk;
    private View autoClearCacheDesc;
    private LinearLayout updateInstancesLayout, convertLayout;
    private EditText instancesUrlEdit;
    private Spinner updateFreqSpinner, playerSpinner, codecSpinner;
    private Spinner qualitySpinner;
    private InstanceSection invidiousSection;
    private InstanceSection ytApiLegacySection;
    private InstanceSection yt2009Section;
    private InstanceSection pipedSection;
    private InstanceSection typetypeSection;

    private ConfigManager configManager;
    private Config config;
    private Context context;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);
        bindTopBar(R.id.topbar, R.string.settings);

        context = this;
        configManager = ConfigManager.getInstance();
        config = configManager.getConfig();

        apiInstancesContainer = (LinearLayout) findViewById(R.id.apiInstancesContainer);
        showInstancesButton = (Button) findViewById(R.id.show_instances_btn);
        updateInstancesChk = (CheckBox) findViewById(R.id.update_chk);
        updateInstancesLayout = (LinearLayout) findViewById(R.id.update_instances);
        instancesUrlEdit = (EditText) findViewById(R.id.instances_url);
        updateFreqSpinner = (Spinner) findViewById(R.id.update_spinner);
        playerSpinner = (Spinner) findViewById(R.id.player_spinner);
        streamPlaybackChk = (CheckBox) findViewById(R.id.stream_playback_chk);
        qualitySpinner = (Spinner) findViewById(R.id.quality_spinner);
        qualitySpinner.setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(android.widget.AdapterView<?> parent, View view, int position, long id) {
                if ("1080p".equals(parent.getItemAtPosition(position))) {
                    new AlertDialog.Builder(context)
                            .setTitle(android.R.string.dialog_alert_title)
                            .setMessage(R.string.experimental_1080)
                            .setPositiveButton(android.R.string.ok, null)
                            .show();
                }
            }

            @Override
            public void onNothingSelected(android.widget.AdapterView<?> parent) {
            }
        });
        codecSpinner = (Spinner) findViewById(R.id.codec_spinner);
        convertVideosChk = (CheckBox) findViewById(R.id.convert_chk);
        convertLayout = (LinearLayout) findViewById(R.id.codec_layout);
        asyncUriChk = (CheckBox) findViewById(R.id.async_uri_chk);
        clearCacheButton = (Button) findViewById(R.id.clear_cache_btn);
        autoClearCacheChk = (CheckBox) findViewById(R.id.auto_clear_cache_chk);
        autoClearCacheDesc = findViewById(R.id.auto_clear_cache_desc);
        fullscreenRotateChk = (CheckBox) findViewById(R.id.fullscreen_rotate_chk);
        hideShortsRecChk = (CheckBox) findViewById(R.id.hide_shorts_rec_chk);
        hideShortsSubsChk = (CheckBox) findViewById(R.id.hide_shorts_subs_chk);
        shortLengthEdit = (EditText) findViewById(R.id.short_length_edit);

        hideShortsRecChk.setChecked(config.isHideShortsRecommendations());
        hideShortsSubsChk.setChecked(config.isHideShortsSubscriptions());
        shortLengthEdit.setText(String.valueOf(config.getShortLengthSeconds()));

        updateInstancesChk.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                updateInstancesLayout.setVisibility(isChecked ? View.VISIBLE : View.GONE);
            }
        });
        convertVideosChk.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                if (isChecked) {
                    convertLayout.setVisibility(View.VISIBLE);
                    setSpinnerSelection(qualitySpinner, "360p");
                    playerSpinner.setSelection(0);
                    qualitySpinner.setEnabled(false);
                } else {
                    convertLayout.setVisibility(View.GONE);
                    qualitySpinner.setEnabled(true);
                    if (NotPipe.SDK < 11) {
                        playerSpinner.setSelection(1);
                    }
                }
            }
        });

        streamPlaybackChk.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                // Cache controls only make sense when videos are actually downloaded
                setCacheControlsVisibility(isChecked ? View.GONE : View.VISIBLE);
            }
        });

        updateInstancesChk.setChecked(config.isUpdateInstancesFromUrl());
        updateInstancesLayout.setVisibility(config.isUpdateInstancesFromUrl() ? View.VISIBLE : View.GONE);
        instancesUrlEdit.setText(config.getInstancesUpdateUrl());
        updateFreqSpinner.setSelection(config.getUpdateFrequency());
        playerSpinner.setSelection(config.isUseExternalPlayer() ? 1 : 0);
        streamPlaybackChk.setChecked(config.isStreamPlayback());
        autoClearCacheChk.setChecked(config.isAutoClearCache());
        setCacheControlsVisibility(config.isStreamPlayback() ? View.GONE : View.VISIBLE);
        setSpinnerSelection(qualitySpinner, config.getPreferredQuality() + "p");
        convertVideosChk.setChecked(config.isConvertVideos());
        codecSpinner.setSelection(config.getConvertCodec());
        asyncUriChk.setChecked(config.isAsyncSetVideoUri());
        fullscreenRotateChk.setChecked(config.isFullscreenRotateLandscape());

        if (config.isConvertVideos()) {
            qualitySpinner.setEnabled(false);
        }

        invidiousSection = new InstanceSection(context, "Invidious", config.getInvidiousInstances());
        yt2009Section = new InstanceSection(context, "yt2009", config.getYt2009Instances());
        pipedSection = new InstanceSection(context, "Piped", config.getPipedInstances());
        typetypeSection = new InstanceSection(context, "TypeType", config.getTypeTypeInstances());
        ytApiLegacySection = new InstanceSection(context, "YtAPILegacy", config.getYtApiLegacyInstances());

        apiInstancesContainer.addView(invidiousSection);
        apiInstancesContainer.addView(yt2009Section);
        apiInstancesContainer.addView(pipedSection);
        apiInstancesContainer.addView(typetypeSection);
        apiInstancesContainer.addView(ytApiLegacySection);

        showInstancesButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showInstancesButton.setVisibility(View.GONE);
                apiInstancesContainer.setVisibility(View.VISIBLE);
            }
        });

        findViewById(R.id.cancel).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(context, MainActivity.class));
                finish();
            }
        });
        findViewById(R.id.ok).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                saveSettings();
                startActivity(new Intent(context, MainActivity.class));
                finish();
            }
        });
        findViewById(R.id.update_btn).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                saveSettings();
                new InstancesUpdater(context, SettingsActivity.this).updateInstances();
            }
        });
        findViewById(R.id.clear_cache_btn).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showClearCacheDialog();
            }
        });

        setupWatchUiSection();
    }

    /**
     * 外观分区：界面缩放 / 主题 / 屏幕形状 / 低性能 / 下巴留白。
     * 这些值由 wear-uikit 统一读取，改动后需要重启应用才完全生效。
     */
    private void setupWatchUiSection() {
        final Spinner scaleSpinner = (Spinner) findViewById(R.id.ui_scale_spinner);
        final Spinner themeSpinner = (Spinner) findViewById(R.id.ui_theme_spinner);
        final Spinner shapeSpinner = (Spinner) findViewById(R.id.ui_shape_spinner);
        final CheckBox lowPerfChk = (CheckBox) findViewById(R.id.ui_low_perf_chk);
        final CheckBox chinChk = (CheckBox) findViewById(R.id.ui_chin_chk);
        if (scaleSpinner == null || themeSpinner == null || shapeSpinner == null) return;

        final float[] scales = new float[] { 0.85f, 0.9f, 1.0f, 1.1f, 1.15f };
        final String[] scaleLabels = new String[scales.length];
        for (int i = 0; i < scales.length; i++) {
            scaleLabels[i] = Math.round(scales[i] * 100) + "%";
        }
        ArrayAdapter<String> scaleAdapter = new ArrayAdapter<String>(context,
                android.R.layout.simple_spinner_item, scaleLabels);
        scaleAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        scaleSpinner.setAdapter(scaleAdapter);

        final String[] themeValues = new String[] {
                UikitConfig.THEME_AUTO, UikitConfig.THEME_LIGHT, UikitConfig.THEME_DARK
        };
        ArrayAdapter<String> themeAdapter = new ArrayAdapter<String>(context,
                android.R.layout.simple_spinner_item,
                new String[] { getString(R.string.watch_ui_auto),
                        getString(R.string.watch_ui_light),
                        getString(R.string.watch_ui_dark) });
        themeAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        themeSpinner.setAdapter(themeAdapter);

        final int[] shapeValues = new int[] {
                UikitConfig.SHAPE_AUTO, UikitConfig.SHAPE_ROUND, UikitConfig.SHAPE_SQUARE
        };
        ArrayAdapter<String> shapeAdapter = new ArrayAdapter<String>(context,
                android.R.layout.simple_spinner_item,
                new String[] { getString(R.string.watch_ui_auto),
                        getString(R.string.watch_ui_round),
                        getString(R.string.watch_ui_square) });
        shapeAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        shapeSpinner.setAdapter(shapeAdapter);

        // 回填当前值（先设值再挂监听，避免初始化时误触发）
        float currentScale = UikitConfig.getUiScale(context);
        int scaleIndex = 2;
        for (int i = 0; i < scales.length; i++) {
            if (Math.abs(scales[i] - currentScale) < 0.001f) scaleIndex = i;
        }
        scaleSpinner.setSelection(scaleIndex, false);

        String themeMode = UikitConfig.getThemeMode(context);
        int themeIndex = 0;
        for (int i = 0; i < themeValues.length; i++) {
            if (themeValues[i].equals(themeMode)) themeIndex = i;
        }
        themeSpinner.setSelection(themeIndex, false);

        int shape = UikitConfig.getScreenShape(context);
        int shapeIndex = 0;
        for (int i = 0; i < shapeValues.length; i++) {
            if (shapeValues[i] == shape) shapeIndex = i;
        }
        shapeSpinner.setSelection(shapeIndex, false);

        if (lowPerfChk != null) lowPerfChk.setChecked(UikitConfig.isLowPerf(context));
        if (chinChk != null) chinChk.setChecked(UikitConfig.isChinPaddingEnabled(context));

        scaleSpinner.setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(android.widget.AdapterView<?> parent, View view, int position, long id) {
                UikitConfig.setUiScale(context, scales[position]);
                Toast.makeText(context, R.string.watch_ui_restart, Toast.LENGTH_SHORT).show();
            }

            @Override
            public void onNothingSelected(android.widget.AdapterView<?> parent) {}
        });

        themeSpinner.setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(android.widget.AdapterView<?> parent, View view, int position, long id) {
                UikitConfig.setThemeMode(context, themeValues[position]);
                Toast.makeText(context, R.string.watch_ui_restart, Toast.LENGTH_SHORT).show();
            }

            @Override
            public void onNothingSelected(android.widget.AdapterView<?> parent) {}
        });

        shapeSpinner.setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(android.widget.AdapterView<?> parent, View view, int position, long id) {
                UikitConfig.setScreenShape(context, shapeValues[position]);
                Toast.makeText(context, R.string.watch_ui_restart, Toast.LENGTH_SHORT).show();
            }

            @Override
            public void onNothingSelected(android.widget.AdapterView<?> parent) {}
        });

        if (lowPerfChk != null) {
            lowPerfChk.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
                @Override
                public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                    UikitConfig.setLowPerf(context, isChecked);
                }
            });
        }
        if (chinChk != null) {
            chinChk.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
                @Override
                public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                    UikitConfig.setChinPaddingEnabled(context, isChecked);
                }
            });
        }
    }

    /**
     * Confirms and deletes all cached videos from external and internal storage.
     */
    private void showClearCacheDialog() {
        long used = VideoStorage.getUsedBytes(context);
        if (used <= 0) {
            Toast.makeText(context, R.string.clear_cache_empty, Toast.LENGTH_SHORT).show();
            return;
        }
        new AlertDialog.Builder(context)
                .setTitle(R.string.clear_video_cache)
                .setMessage(getString(R.string.clear_cache_confirm, formatSize(used)))
                .setPositiveButton(android.R.string.ok, new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        clearVideoCache();
                    }
                })
                .setNegativeButton(android.R.string.cancel, null)
                .show();
    }

    private void clearVideoCache() {
        new LegacyTask<Void, Void, Long>() {
            @Override
            protected Long doInBackground(Void... params) {
                return VideoStorage.clearAll(context);
            }

            @Override
            protected void onPostExecute(Long freed) {
                long bytes = freed != null ? freed : 0;
                if (bytes <= 0) {
                    Toast.makeText(context, R.string.clear_cache_empty, Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(context, getString(R.string.clear_cache_done, formatSize(bytes)), Toast.LENGTH_SHORT).show();
                }
            }
        }.execute();
    }

    private String formatSize(long bytes) {
        if (bytes >= 1024L * 1024L) {
            return String.format("%.1f MB", bytes / (1024.0 * 1024.0));
        }
        return String.format("%d KB", bytes / 1024L);
    }

    private void setCacheControlsVisibility(int visibility) {
        clearCacheButton.setVisibility(visibility);
        autoClearCacheChk.setVisibility(visibility);
        autoClearCacheDesc.setVisibility(visibility);
    }

    private void saveSettings() {
        config.setUpdateInstancesFromUrl(updateInstancesChk.isChecked());
        config.setInstancesUpdateUrl(instancesUrlEdit.getText().toString().trim());
        config.setUpdateFrequency(updateFreqSpinner.getSelectedItemPosition());
        config.setUseExternalPlayer(playerSpinner.getSelectedItemPosition() == 1);
        config.setStreamPlayback(streamPlaybackChk.isChecked());
        config.setPreferredQuality(((String) qualitySpinner.getSelectedItem()).replace("p", ""));
        config.setConvertVideos(convertVideosChk.isChecked());
        config.setConvertCodec(codecSpinner.getSelectedItemPosition());
        config.setAsyncSetVideoUri(asyncUriChk.isChecked());
        config.setFullscreenRotateLandscape(fullscreenRotateChk.isChecked());
        config.setHideShortsRecommendations(hideShortsRecChk.isChecked());
        config.setHideShortsSubscriptions(hideShortsSubsChk.isChecked());
        config.setAutoClearCache(autoClearCacheChk.isChecked());
        int shortLength = 90;
        try {
            shortLength = Integer.parseInt(shortLengthEdit.getText().toString().trim());
        } catch (Exception ignored) {}
        config.setShortLengthSeconds(shortLength);

        config.setInvidiousInstances(invidiousSection.getInstances());
        config.setYt2009Instances(yt2009Section.getInstances());
        config.setPipedInstances(pipedSection.getInstances());
        config.setTypeTypeInstances(typetypeSection.getInstances());
        config.setYtApiLegacyInstances(ytApiLegacySection.getInstances());

        configManager.saveConfig(config);
        Manager.getInstance().reloadInstances();
    }

    private void setSpinnerSelection(Spinner spinner, String value) {
        for (int i = 0; i < spinner.getCount(); i++) {
            if (spinner.getItemAtPosition(i).toString().equals(value)) {
                spinner.setSelection(i);
                return;
            }
        }
    }

    @Override
    public void onInstancesUpdated() {
        config = configManager.getConfig();
        invidiousSection.setInstances(config.getInvidiousInstances());
        yt2009Section.setInstances(config.getYt2009Instances());
        pipedSection.setInstances(config.getPipedInstances());
        typetypeSection.setInstances(config.getTypeTypeInstances());
        ytApiLegacySection.setInstances(config.getYtApiLegacyInstances());
        Toast.makeText(this, R.string.ins_upd, Toast.LENGTH_SHORT).show();
    }
}

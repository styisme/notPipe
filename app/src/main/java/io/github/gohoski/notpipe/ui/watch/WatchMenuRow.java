package io.github.gohoski.notpipe.ui.watch;

import android.content.Context;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

/**
 * Created on 2026-12-19.
 * 设置项行：左标题 + 副标题，右侧放控件（开关/箭头/文字）。
 * 对应哔哩终端 cell_setting_switch / cell_goto 那一套卡片行。
 */
public class WatchMenuRow extends LinearLayout {

    private final TextView titleView;
    private final TextView subtitleView;
    private final LinearLayout controlBox;
    private TextView arrowView;

    public WatchMenuRow(Context context, String title, String subtitle) {
        super(context);
        setOrientation(HORIZONTAL);
        setGravity(Gravity.CENTER_VERTICAL);
        setBackgroundDrawable(WatchUi.cardBackground(context));
        int h = WatchUi.dp(context, 10f);
        setPadding(h, WatchUi.dp(context, 7f), h, WatchUi.dp(context, 7f));
        setMinimumHeight(WatchUi.dp(context, 38f));

        LinearLayout textCol = new LinearLayout(context);
        textCol.setOrientation(VERTICAL);
        textCol.setLayoutParams(new LayoutParams(0, LayoutParams.WRAP_CONTENT, 1f));

        titleView = new TextView(context);
        titleView.setText(title);
        titleView.setTextSize(13f);
        titleView.setTextColor(WatchUi.textPrimary(context));
        titleView.setSingleLine(true);
        titleView.setEllipsize(TextUtils.TruncateAt.END);
        textCol.addView(titleView);

        subtitleView = new TextView(context);
        subtitleView.setTextSize(11f);
        subtitleView.setTextColor(WatchUi.textSecondary(context));
        subtitleView.setMaxLines(2);
        subtitleView.setVisibility(TextUtils.isEmpty(subtitle) ? View.GONE : View.VISIBLE);
        subtitleView.setText(subtitle);
        textCol.addView(subtitleView);

        addView(textCol);

        controlBox = new LinearLayout(context);
        controlBox.setOrientation(HORIZONTAL);
        controlBox.setGravity(Gravity.CENTER_VERTICAL);
        addView(controlBox);
    }

    public void addControl(View control) {
        if (control == null) return;
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT);
        lp.leftMargin = WatchUi.dp(getContext(), 6f);
        controlBox.addView(control, lp);
    }

    public void setValueText(CharSequence text) {
        TextView tv = new TextView(getContext());
        tv.setText(text);
        tv.setTextSize(12f);
        tv.setTextColor(WatchUi.textSecondary(getContext()));
        addControl(tv);
    }

    public void setArrow() {
        arrowView = new TextView(getContext());
        arrowView.setText(">");
        arrowView.setTextSize(15f);
        arrowView.setTextColor(WatchUi.textSecondary(getContext()));
        addControl(arrowView);
    }

    public void setTitle(CharSequence text) {
        titleView.setText(text);
    }

    public void setSubtitle(CharSequence text) {
        if (TextUtils.isEmpty(text)) {
            subtitleView.setVisibility(View.GONE);
        } else {
            subtitleView.setVisibility(View.VISIBLE);
            subtitleView.setText(text);
        }
    }
}

package io.github.gohoski.notpipe.ui.watch;

import android.content.Context;
import android.graphics.drawable.GradientDrawable;
import android.util.AttributeSet;
import android.view.Gravity;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

import org.uikit.UikitColor;

import io.github.gohoski.notpipe.R;

import java.util.ArrayList;
import java.util.List;

/**
 * Created on 2026-12-19.
 * 手表分页条：一颗药丸里的若干等分页签，选中项填主色。
 * 用来替换手机版的 TabWidget（哔哩终端在手表上也没有原生 TabHost）。
 */
public class WatchTabStrip extends LinearLayout {

    public interface OnTabChangedListener {
        void onTabChanged(int index);
    }

    private final List<TextView> items = new ArrayList<TextView>();
    private int currentIndex = 0;
    private OnTabChangedListener listener;

    public WatchTabStrip(Context context) {
        super(context);
        init();
    }

    public WatchTabStrip(Context context, AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    private void init() {
        setOrientation(HORIZONTAL);
        setBackgroundResource(R.drawable.watch_pill);
        int p = WatchUi.dp(getContext(), 3f);
        setPadding(p, p, p, p);
    }

    public void setTabs(String[] tabs) {
        removeAllViews();
        items.clear();
        if (tabs == null) return;
        int h = WatchUi.dp(getContext(), 26f);
        for (int i = 0; i < tabs.length; i++) {
            final int index = i;
            TextView tv = new TextView(getContext());
            tv.setText(tabs[i]);
            tv.setTextSize(12f);
            tv.setGravity(Gravity.CENTER);
            tv.setSingleLine(true);
            tv.setLayoutParams(new LayoutParams(0, h, 1f));
            tv.setOnClickListener(new OnClickListener() {
                @Override
                public void onClick(View v) {
                    setCurrentTab(index);
                }
            });
            items.add(tv);
            addView(tv);
        }
        currentIndex = 0;
        applySelection();
    }

    public void setCurrentTab(int index) {
        if (index < 0 || index >= items.size()) return;
        boolean changed = index != currentIndex;
        currentIndex = index;
        applySelection();
        if (changed && listener != null) {
            listener.onTabChanged(index);
        }
    }

    public int getCurrentTab() {
        return currentIndex;
    }

    public void setOnTabChangedListener(OnTabChangedListener l) {
        listener = l;
    }

    private void applySelection() {
        int accent = UikitColor.getPrimaryColor(getContext());
        int onAccent = UikitColor.getOnPrimaryColor(getContext());
        for (int i = 0; i < items.size(); i++) {
            TextView tv = items.get(i);
            if (i == currentIndex) {
                GradientDrawable bg = new GradientDrawable();
                bg.setCornerRadius(WatchUi.dp(getContext(), 13f));
                bg.setColor(accent);
                tv.setBackgroundDrawable(bg);
                tv.setTextColor(onAccent);
            } else {
                tv.setBackgroundDrawable(null);
                tv.setTextColor(WatchUi.textSecondary(getContext()));
            }
        }
    }
}

package io.github.gohoski.notpipe.ui.watch;

import android.content.Context;
import android.graphics.drawable.GradientDrawable;
import android.view.View;
import android.widget.AbsListView;
import android.widget.LinearLayout;

import org.uikit.UikitColor;
import org.uikit.UikitScreenUtils;
import org.uikit.WearHardwareUtils;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

import io.github.gohoski.notpipe.R;

/**
 * Created on 2026-12-19.
 * 手表 UI 的尺寸/配色/边距工具，逻辑对齐哔哩终端：
 * 圆屏留边、卡片圆角、列表内边距、小屏字号换算。
 */
public final class WatchUi {

    private WatchUi() {
    }

    public static int dp(Context ctx, float value) {
        return UikitScreenUtils.dp2px(ctx, value);
    }

    public static boolean isRound(View view) {
        return WearHardwareUtils.isRoundScreen(view);
    }

    public static boolean isRound(Context ctx) {
        // 没有窗口句柄时用屏幕宽高比近似判断，与 wear-uikit 的兜底逻辑一致
        float ratio = (float) ctx.getResources().getDisplayMetrics().widthPixels
                / (float) ctx.getResources().getDisplayMetrics().heightPixels;
        return ratio >= 0.95f && ratio <= 1.05f;
    }

    /**
     * 列表左右内边距：圆屏多留一点，避免卡片被表盘切边。
     */
    public static int listPaddingHorizontal(Context ctx) {
        return dp(ctx, isRound(ctx) ? 18f : 10f);
    }

    public static void applyListInsets(AbsListView list, int extraTop, int extraBottom) {
        if (list == null) return;
        Context ctx = list.getContext();
        int h = listPaddingHorizontal(ctx);
        list.setClipToPadding(false);
        list.setPadding(h, dp(ctx, 4) + extraTop, h, dp(ctx, 12) + extraBottom);
        list.setScrollBarStyle(View.SCROLLBARS_INSIDE_OVERLAY);
        list.setVerticalScrollBarEnabled(false);
        if (list instanceof android.widget.ListView) {
            ((android.widget.ListView) list).setDivider(null);
            ((android.widget.ListView) list).setDividerHeight(0);
        }
        // 卡片自带按下态，列表不再叠一层高亮
        list.setSelector(new android.graphics.drawable.ColorDrawable(0x00000000));
    }

    /**
     * 与哔哩终端 cell_goto 一致的卡片底板：圆角 + 描边 + 深灰底。
     */
    public static GradientDrawable cardBackground(Context ctx) {
        GradientDrawable bg = new GradientDrawable();
        bg.setShape(GradientDrawable.RECTANGLE);
        bg.setCornerRadius(dp(ctx, 14f));
        bg.setColor(UikitColor.getCardBgColor(ctx));
        bg.setStroke(dp(ctx, 1f), UikitColor.getCardStrokeColor(ctx));
        return bg;
    }

    public static GradientDrawable accentBackground(Context ctx, float radiusDp) {
        GradientDrawable bg = new GradientDrawable();
        bg.setShape(GradientDrawable.RECTANGLE);
        bg.setCornerRadius(dp(ctx, radiusDp));
        bg.setColor(UikitColor.getPrimaryColor(ctx));
        return bg;
    }

    public static int textPrimary(Context ctx) {
        return ctx.getResources().getColor(R.color.text_primary);
    }

    public static int textSecondary(Context ctx) {
        return ctx.getResources().getColor(R.color.text_secondary);
    }

    public static LinearLayout cardLayout(Context ctx) {
        LinearLayout box = new LinearLayout(ctx);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setBackgroundDrawable(cardBackground(ctx));
        int p = dp(ctx, 8f);
        box.setPadding(p, p, p, p);
        return box;
    }

    public static String formatClock() {
        return new SimpleDateFormat("HH:mm", Locale.US).format(new Date());
    }
}

package io.github.gohoski.notpipe.ui.watch;

import android.content.Context;
import android.os.Handler;
import android.text.TextUtils;
import android.util.AttributeSet;
import android.view.Gravity;
import android.view.View;
import android.widget.ImageView;
import android.widget.RelativeLayout;
import android.widget.TextView;

import io.github.gohoski.notpipe.R;

/**
 * Created on 2026-12-19.
 * 手表顶栏：返回箭头 + 页码 + 表盘时钟。
 * 结构与哔哩终端的 activity_base.xml 一致（pageName 在左、timeText 在右），
 * 圆屏时自动改为居中单行，避免被表盘切角。
 */
public class WatchTopBar extends RelativeLayout {

    private ImageView backView;
    private TextView titleView;
    private TextView clockView;
    private final Handler clockHandler = new Handler();
    private final Runnable clockTicker = new Runnable() {
        @Override
        public void run() {
            if (clockView != null) {
                clockView.setText(WatchUi.formatClock());
            }
            clockHandler.postDelayed(this, 30000L);
        }
    };

    public WatchTopBar(Context context) {
        super(context);
        init(context);
    }

    public WatchTopBar(Context context, AttributeSet attrs) {
        super(context, attrs);
        init(context);
    }

    private void init(Context ctx) {
        setClipChildren(false);
        int h = WatchUi.dp(ctx, 36f);
        setLayoutParams(new android.widget.LinearLayout.LayoutParams(
                android.widget.LinearLayout.LayoutParams.MATCH_PARENT, h));

        backView = new ImageView(ctx);
        backView.setId(R.id.watch_topbar_back);
        backView.setImageResource(org.uikit.R.drawable.ic_uikit_arrow_back);
        backView.setScaleType(ImageView.ScaleType.FIT_CENTER);
        backView.setPadding(WatchUi.dp(ctx, 2f), WatchUi.dp(ctx, 6f),
                WatchUi.dp(ctx, 2f), WatchUi.dp(ctx, 6f));
        LayoutParams backLp = new LayoutParams(WatchUi.dp(ctx, 24f), h);
        backLp.addRule(ALIGN_PARENT_LEFT);
        addView(backView, backLp);
        backView.setOnClickListener(new OnClickListener() {
            @Override
            public void onClick(View v) {
                if (getContext() instanceof android.app.Activity) {
                    ((android.app.Activity) getContext()).finish();
                }
            }
        });

        clockView = new TextView(ctx);
        clockView.setId(R.id.watch_topbar_clock);
        clockView.setText(WatchUi.formatClock());
        clockView.setTextSize(11f);
        clockView.setTextColor(WatchUi.textSecondary(ctx));
        clockView.setGravity(Gravity.CENTER_VERTICAL | Gravity.RIGHT);
        LayoutParams clockLp = new LayoutParams(LayoutParams.WRAP_CONTENT, h);
        clockLp.addRule(ALIGN_PARENT_RIGHT);
        clockLp.rightMargin = WatchUi.dp(ctx, 4f);
        addView(clockView, clockLp);

        titleView = new TextView(ctx);
        titleView.setId(R.id.watch_topbar_title);
        titleView.setTextSize(13f);
        titleView.setTypeface(android.graphics.Typeface.DEFAULT_BOLD);
        titleView.setTextColor(WatchUi.textPrimary(ctx));
        titleView.setSingleLine(true);
        titleView.setEllipsize(TextUtils.TruncateAt.END);
        titleView.setGravity(Gravity.CENTER_VERTICAL);
        LayoutParams titleLp = new LayoutParams(LayoutParams.MATCH_PARENT, h);
        titleLp.addRule(RIGHT_OF, R.id.watch_topbar_back);
        titleLp.addRule(LEFT_OF, R.id.watch_topbar_clock);
        titleLp.leftMargin = WatchUi.dp(ctx, 6f);
        titleLp.rightMargin = WatchUi.dp(ctx, 4f);
        addView(titleView, titleLp);

        setOnClickListener(new OnClickListener() {
            @Override
            public void onClick(View v) {
                if (getContext() instanceof android.app.Activity) {
                    ((android.app.Activity) getContext()).finish();
                }
            }
        });
    }

    public void setTitle(CharSequence title) {
        if (titleView != null) {
            titleView.setText(title);
        }
    }

    public void setShowBack(boolean show) {
        if (backView != null) {
            backView.setVisibility(show ? View.VISIBLE : View.GONE);
        }
        if (titleView != null && titleView.getLayoutParams() instanceof LayoutParams) {
            LayoutParams lp = (LayoutParams) titleView.getLayoutParams();
            lp.leftMargin = WatchUi.dp(getContext(), show ? 6f : 10f);
            titleView.setLayoutParams(lp);
        }
    }

    public void setOnBackClick(OnClickListener listener) {
        if (backView != null) {
            backView.setOnClickListener(listener);
        }
    }

    /**
     * 圆屏：页码居中、隐藏右侧时钟，避免落到表盘弧线上。
     */
    @Override
    protected void onSizeChanged(int w, int h, int oldw, int oldh) {
        super.onSizeChanged(w, h, oldw, oldh);
        if (w <= 0) return;
        boolean round = WatchUi.isRound(this);
        if (titleView != null) {
            LayoutParams lp;
            if (round) {
                lp = new LayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.MATCH_PARENT);
                lp.addRule(CENTER_HORIZONTAL);
                titleView.setGravity(Gravity.CENTER);
            } else {
                lp = new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT);
                lp.addRule(RIGHT_OF, R.id.watch_topbar_back);
                lp.addRule(LEFT_OF, R.id.watch_topbar_clock);
                lp.leftMargin = WatchUi.dp(getContext(), 6f);
                titleView.setGravity(Gravity.CENTER_VERTICAL);
            }
            titleView.setLayoutParams(lp);
        }
        if (clockView != null) {
            clockView.setVisibility(round ? View.GONE : View.VISIBLE);
        }
        int side = round ? (int) (w * 0.04f) : WatchUi.dp(getContext(), 4f);
        setPadding(side, 0, side, 0);
    }

    @Override
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        clockHandler.removeCallbacks(clockTicker);
        clockHandler.post(clockTicker);
    }

    @Override
    protected void onDetachedFromWindow() {
        clockHandler.removeCallbacks(clockTicker);
        super.onDetachedFromWindow();
    }
}

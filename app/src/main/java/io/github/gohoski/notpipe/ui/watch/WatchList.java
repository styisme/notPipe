package io.github.gohoski.notpipe.ui.watch;

import android.content.Context;
import android.os.Build;
import android.util.AttributeSet;
import android.view.InputDevice;
import android.view.MotionEvent;
import android.widget.ListView;

import org.uikit.WearHardwareUtils;

/**
 * Created on 2026-12-19.
 * 支持表冠（旋转编码器）滚动的 ListView，行为对齐哔哩终端的 RotaryScrollView：
 * 表冠转动 → 平滑滚动 + 轻震动刻度反馈。
 */
public class WatchList extends ListView {

    private long lastHapticTime = 0L;

    public WatchList(Context context) {
        super(context);
        init();
    }

    public WatchList(Context context, AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    private void init() {
        setVerticalScrollBarEnabled(false);
        setClipToPadding(false);
        setSelector(new android.graphics.drawable.ColorDrawable(0x00000000));
        setDivider(null);
//        setFadingEdgeLength(WatchUi.dp(getContext(), 18f));
    }

    @Override
    public boolean onGenericMotionEvent(MotionEvent event) {
        if (Build.VERSION.SDK_INT >= 18 && event.getAction() == MotionEvent.ACTION_SCROLL) {
            boolean fromRotary = false;
            try {
                fromRotary = event.isFromSource(InputDevice.SOURCE_ROTARY_ENCODER);
            } catch (Exception ignored) {
            }
            if (fromRotary) {
                float axis = event.getAxisValue(MotionEvent.AXIS_SCROLL);
                int distance = (int) (-axis * WatchUi.dp(getContext(), 56f));
                if (distance != 0) {
                    smoothScrollBy(distance, 120);
                    long now = System.currentTimeMillis();
                    if (now - lastHapticTime > 45L) {
                        WearHardwareUtils.vibrate(getContext(), WearHardwareUtils.HAPTIC_LIGHT);
                        lastHapticTime = now;
                    }
                    return true;
                }
            }
        }
        return super.onGenericMotionEvent(event);
    }
}

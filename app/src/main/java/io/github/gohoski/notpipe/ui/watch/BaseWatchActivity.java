package io.github.gohoski.notpipe.ui.watch;

import android.app.Activity;
import android.content.Context;
import android.os.Bundle;
import android.view.KeyEvent;
import android.view.MotionEvent;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.TextView;

import org.uikit.UikitTheme;
import org.uikit.UikitUi;

import io.github.gohoski.notpipe.R;

/**
 * Created on 2026-12-19.
 * 所有手表页面的基类，把哔哩终端 BaseActivity 的三件事搬过来：
 * 1. attachBaseContext 里做 DPI 缩放（这里交给 wear-uikit 的 wrapScale）；
 * 2. 强制全屏、无标题栏、纯黑底（不再依赖系统 ActionBar）；
 * 3. 圆屏内容留边 + 滑动手势返回 + 表冠键退出。
 */
public class BaseWatchActivity extends Activity {

    private View topBarView;
    private boolean swipeBackEnabled = true;

    @Override
    protected void attachBaseContext(Context newBase) {
        super.attachBaseContext(UikitUi.wrapScale(newBase));
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        super.onCreate(savedInstanceState);
        getWindow().setBackgroundDrawableResource(R.color.bg);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN);
        UikitTheme.applyTheme(this);
        UikitUi.applyEntryAnimation(this);
    }

    /**
     * 主界面有横向频道条，默认关闭滑动返回，避免手势冲突。
     */
    protected void setSwipeBackEnabled(boolean enabled) {
        swipeBackEnabled = enabled;
    }

    protected void bindTopBar(int topBarId, int titleResId) {
        bindTopBar(topBarId, titleResId, true);
    }

    /**
     * @param showBack 首页传 false：顶栏不显示返回箭头（照哔哩终端首页的处理），
     *                 其余页面显示箭头，点箭头或整条顶栏都能退出。
     */
    protected void bindTopBar(int topBarId, int titleResId, boolean showBack) {
        topBarView = findViewById(topBarId);
        if (topBarView instanceof WatchTopBar) {
            WatchTopBar bar = (WatchTopBar) topBarView;
            if (titleResId != 0) {
                bar.setTitle(getString(titleResId));
            }
            bar.setShowBack(showBack);
            // 首页不响应整条顶栏点击，避免误触直接退出应用
            bar.setClickable(showBack);
        }
    }

    protected void setPageTitle(CharSequence title) {
        if (topBarView instanceof WatchTopBar) {
            ((WatchTopBar) topBarView).setTitle(title);
        } else {
            setTitle(title);
        }
    }

    protected void setPageTitle(int titleResId) {
        setPageTitle(getString(titleResId));
    }

    /**
     * 圆屏留边：左右 24dp，方屏 12dp，带下巴的设备底部再加 32dp。
     */
    protected void applyRoundPagePadding() {
        UikitUi.applyRoundPadding(this, findViewById(android.R.id.content));
    }

    @Override
    public boolean dispatchTouchEvent(MotionEvent ev) {
        if (swipeBackEnabled && UikitUi.handleSwipeBack(this, ev)) {
            return true;
        }
        return super.dispatchTouchEvent(ev);
    }

    /**
     * 表冠键 / 菜单键 = 返回，与哔哩终端 onKeyDown 的处理一致。
     */
    @Override
    public boolean onKeyDown(int keyCode, KeyEvent event) {
        if (keyCode == KeyEvent.KEYCODE_MENU || keyCode == 285) { // 285 = KEYCODE_STEM_PRIMARY
            finish();
            return true;
        }
        return super.onKeyDown(keyCode, event);
    }

}

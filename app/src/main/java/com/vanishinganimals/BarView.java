package com.vanishinganimals;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Shader;
import android.os.Bundle;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.View;
import android.view.accessibility.AccessibilityNodeInfo;
import java.util.function.IntConsumer;

/** One color's gradient, with a white line at the player's level and a dot at the goal. */
public final class BarView extends View {
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final float dp = getResources().getDisplayMetrics().density;
    private int fullColor, level, goal;
    private boolean showGoal;
    private IntConsumer onLevel;

    public BarView(Context context, AttributeSet attrs) {
        super(context, attrs);
        setFocusable(true);
    }

    void setUp(int fullColor, IntConsumer onLevel) {
        this.fullColor = fullColor;
        this.onLevel = onLevel;
    }

    void show(int level, int goal, boolean showGoal) {
        this.level = level;
        this.goal = goal;
        this.showGoal = showGoal;
        invalidate();
    }

    private float top() { return 10 * dp; }
    private float bottom() { return getHeight() - 10 * dp; }
    private float yFor(int level) { return bottom() - (bottom() - top()) * level / Game.MAX; }

    @Override protected void onSizeChanged(int w, int h, int oldW, int oldH) {
        paint.setShader(new LinearGradient(0, top(), 0, bottom(), fullColor, Color.BLACK, Shader.TileMode.CLAMP));
    }

    @Override protected void onDraw(Canvas canvas) {
        float x = getWidth() / 2f;
        Shader gradient = paint.getShader();
        paint.setShader(null);
        rect(canvas, 0xFF555555, x, 27, top() - dp, bottom() + dp);
        paint.setShader(gradient);
        rect(canvas, Color.BLACK, x, 26, top(), bottom());
        paint.setShader(null);
        float y = yFor(level);
        rect(canvas, 0xFF111111, x, 36, y - 5 * dp, y + 5 * dp);
        rect(canvas, Color.WHITE, x, 34, y - 3 * dp, y + 3 * dp);
        if (showGoal) {
            paint.setColor(0xFF111111);
            canvas.drawCircle(x, yFor(goal), 11 * dp, paint);
            paint.setColor(0xFFFFD60A);
            canvas.drawCircle(x, yFor(goal), 8 * dp, paint);
        }
        paint.setShader(gradient);
    }

    private void rect(Canvas canvas, int color, float x, float halfWidth, float top, float bottom) {
        paint.setColor(color);
        canvas.drawRect(x - halfWidth * dp, top, x + halfWidth * dp, bottom, paint);
    }

    @Override public boolean onTouchEvent(MotionEvent e) {
        if (e.getActionMasked() == MotionEvent.ACTION_DOWN || e.getActionMasked() == MotionEvent.ACTION_MOVE) {
            onLevel.accept(Math.round(Game.MAX * (bottom() - e.getY()) / (bottom() - top())));
        }
        return true;
    }

    @Override public void onInitializeAccessibilityNodeInfo(AccessibilityNodeInfo info) {
        super.onInitializeAccessibilityNodeInfo(info);
        info.setClassName("android.widget.SeekBar");
        info.setRangeInfo(AccessibilityNodeInfo.RangeInfo.obtain(
                AccessibilityNodeInfo.RangeInfo.RANGE_TYPE_INT, 0, Game.MAX, level));
        info.addAction(AccessibilityNodeInfo.AccessibilityAction.ACTION_SCROLL_FORWARD);
        info.addAction(AccessibilityNodeInfo.AccessibilityAction.ACTION_SCROLL_BACKWARD);
    }

    @Override public boolean performAccessibilityAction(int action, Bundle args) {
        if (action == AccessibilityNodeInfo.ACTION_SCROLL_FORWARD) onLevel.accept(level + 16);
        else if (action == AccessibilityNodeInfo.ACTION_SCROLL_BACKWARD) onLevel.accept(level - 16);
        else return super.performAccessibilityAction(action, args);
        return true;
    }
}

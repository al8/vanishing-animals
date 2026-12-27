package com.vanishinganimals;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.drawable.Drawable;
import android.util.AttributeSet;
import android.view.View;
import java.util.Arrays;

/** The circle of light and the animal in it. */
public final class StageView extends View {
    /** Per animal, in Game.Animal order: body (animal color), details (background color), eyes and nails. */
    private static final int[][] LAYERS = {
        {R.drawable.elephant_body, R.drawable.elephant_detail, R.drawable.elephant_fixed},
        {R.drawable.whale_body, R.drawable.whale_detail, R.drawable.whale_fixed},
        {R.drawable.cat_body, R.drawable.cat_detail, R.drawable.cat_fixed},
        {R.drawable.bird_body, R.drawable.bird_detail, R.drawable.bird_fixed},
    };

    private static final float ANIMAL_SCALE = 0.7f;

    private final Paint light = new Paint(Paint.ANTI_ALIAS_FLAG);
    private Game.Animal animal;
    private Drawable body, detail, fixed;
    private boolean vanished;

    public StageView(Context context, AttributeSet attrs) {
        super(context, attrs);
    }

    void show(Game game) {
        if (animal != game.animal) {
            animal = game.animal;
            int[] ids = LAYERS[animal.ordinal()];
            body = load(ids[0]);
            detail = load(ids[1]);
            fixed = load(ids[2]);
        }
        int background = Color.rgb(game.mix[0], game.mix[1], game.mix[2]);
        light.setColor(background);
        detail.setTint(background);
        body.setTint(Color.rgb(game.target[0], game.target[1], game.target[2]));
        vanished = Arrays.equals(game.mix, game.target);
        invalidate();
    }

    private Drawable load(int id) {
        return getContext().getDrawable(id).mutate();
    }

    @Override protected void onDraw(Canvas canvas) {
        if (animal == null) return;
        float center = getWidth() / 2f;
        canvas.drawCircle(center, center, center - 2, light);
        int inset = Math.round(getWidth() * (1 - ANIMAL_SCALE) / 2);
        for (Drawable layer : new Drawable[] {body, detail, fixed}) {
            // Smoothed edges round to slightly different colors, which would leave a faint outline.
            if (vanished && layer != fixed) continue;
            layer.setBounds(inset, inset, getWidth() - inset, getHeight() - inset);
            layer.draw(canvas);
        }
    }
}

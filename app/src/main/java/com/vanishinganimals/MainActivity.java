package com.vanishinganimals;

import android.app.Activity;
import android.os.Bundle;
import android.os.SystemClock;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.WindowManager;
import android.widget.GridLayout;
import android.widget.TextView;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Random;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;

public final class MainActivity extends Activity {
    private static final int[] BARS = {R.id.bar_red, R.id.bar_green, R.id.bar_blue};
    private static final int[] MORE = {R.id.more_red, R.id.more_green, R.id.more_blue};
    private static final int[] LESS = {R.id.less_red, R.id.less_green, R.id.less_blue};
    private static final int[] FULL = {0xFFFF0000, 0xFF00FF00, 0xFF0000FF};
    private static final int[] NAMES = {R.string.red, R.string.green, R.string.blue};

    private enum Calc { NONE, LOCKED, LIVE }

    private final Game game = new Game();
    private final Random random = new Random();
    private final BarView[] bars = new BarView[3];
    private final TextView[][] cells = new TextView[3][4];
    private final List<Runnable> stops = new ArrayList<>();
    private boolean comparing;
    private Calc calc = Calc.NONE;
    private View warning;

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        setContentView(R.layout.activity_main);
        warning = findViewById(R.id.warning);

        for (int i = 0; i < 3; i++) {
            int color = i;
            bars[i] = findViewById(BARS[i]);
            bars[i].setUp(FULL[i], level -> setLevel(color, level));
            setUpStep(findViewById(MORE[i]), color, 1);
            setUpStep(findViewById(LESS[i]), color, -1);
        }
        setUpHold(findViewById(R.id.compare), this::compare, () -> comparing);
        setUpHold(findViewById(R.id.locked_score), on -> showCalc(on ? Calc.LOCKED : Calc.NONE), () -> calc == Calc.LOCKED);
        setUpHold(findViewById(R.id.live_score), on -> showCalc(on ? Calc.LIVE : Calc.NONE), () -> calc == Calc.LIVE);

        findViewById(R.id.new_animal).setOnClickListener(v -> {
            if (game.hasUnscoredWork()) warn(true); else newRound();
        });
        findViewById(R.id.warning_yes).setOnClickListener(v -> { warn(false); newRound(); });
        findViewById(R.id.warning_no).setOnClickListener(v -> warn(false));
        warning.setOnClickListener(v -> warn(false));

        buildCalcTable();
        newRound();
    }

    private void newRound() {
        stopHolds();
        game.newRound(random);
        render();
    }

    private void setLevel(int color, int level) {
        // A finger already on a bar keeps sending moves after the warning opens.
        if (warning.getVisibility() == View.VISIBLE) return;
        game.setLevel(color, level);
        render();
    }

    private void compare(boolean on) {
        comparing = on;
        if (on) game.lockScore();
        render();
    }

    private void showCalc(Calc which) {
        calc = which;
        render();
    }

    private void warn(boolean show) {
        stopHolds();
        warning.setVisibility(show ? View.VISIBLE : View.GONE);
        findViewById(R.id.game).setImportantForAccessibility(show
                ? View.IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS : View.IMPORTANT_FOR_ACCESSIBILITY_AUTO);
        if (show) findViewById(R.id.warning_no).requestFocus();
    }

    private void stopHolds() {
        stops.forEach(Runnable::run);
        comparing = false;
        calc = Calc.NONE;
        if (game.animal != null) render();
    }

    /** One level per tap. Holding repeats and speeds up, covering the full range in about 3 seconds. */
    private void setUpStep(View button, int color, int direction) {
        Repeat repeat = new Repeat(button, color, direction);
        stops.add(repeat::stop);
        // Touches are handled below, so a click only comes from a keyboard or screen reader.
        button.setOnClickListener(v -> setLevel(color, game.mix[color] + direction));
        button.setOnTouchListener((v, e) -> {
            if (e.getActionMasked() == MotionEvent.ACTION_DOWN) {
                v.setPressed(true);
                repeat.start();
            } else if (isRelease(e)) {
                v.setPressed(false);
                repeat.stop();
            }
            return true;
        });
    }

    private final class Repeat implements Runnable {
        private final View button;
        private final int color, direction;
        private long start;
        private int done;

        Repeat(View button, int color, int direction) {
            this.button = button;
            this.color = color;
            this.direction = direction;
        }

        void start() {
            start = SystemClock.uptimeMillis();
            done = 0;
            setLevel(color, game.mix[color] + direction);
            button.postOnAnimation(this);
        }

        void stop() {
            button.removeCallbacks(this);
        }

        @Override public void run() {
            double t = Math.max(0, (SystemClock.uptimeMillis() - start) / 1000.0 - 0.35);
            int due = (int) (15 * t + 34 * t * t);
            if (due > done) setLevel(color, game.mix[color] + direction * (due - done));
            done = due;
            button.postOnAnimation(this);
        }
    }

    /** On while a finger is down. A click only comes from a keyboard or screen reader, so it toggles. */
    private void setUpHold(View view, Consumer<Boolean> set, BooleanSupplier isOn) {
        view.setOnClickListener(v -> set.accept(!isOn.getAsBoolean()));
        view.setOnTouchListener((v, e) -> {
            if (e.getActionMasked() == MotionEvent.ACTION_DOWN) {
                v.setPressed(true);
                set.accept(true);
            } else if (isRelease(e)) {
                v.setPressed(false);
                set.accept(false);
            }
            return true;
        });
    }

    private static boolean isRelease(MotionEvent e) {
        return e.getActionMasked() == MotionEvent.ACTION_UP || e.getActionMasked() == MotionEvent.ACTION_CANCEL;
    }

    private void render() {
        this.<StageView>findViewById(R.id.stage).show(game);
        for (int i = 0; i < 3; i++) bars[i].show(game.mix[i], game.target[i], comparing);

        boolean locked = game.lockedMix != null;
        boolean won = locked && game.score(game.lockedMix) == 100;
        String animal = game.animal.name().toLowerCase(Locale.ROOT);
        TextView prompt = findViewById(R.id.prompt);
        prompt.setText(getString(won ? R.string.won : R.string.prompt, animal));
        prompt.setTextColor(getColor(won ? R.color.yellow : R.color.cream));

        findViewById(R.id.scores).setVisibility(locked ? View.VISIBLE : View.INVISIBLE);
        if (locked) {
            setText(R.id.locked_value, getString(R.string.percent, game.score(game.lockedMix)));
            setText(R.id.live_value, getString(R.string.percent, game.score(game.mix)));
        }
        findViewById(R.id.calc).setVisibility(calc == Calc.NONE ? View.INVISIBLE : View.VISIBLE);
        if (calc != Calc.NONE) renderCalc(calc == Calc.LOCKED ? game.lockedMix : game.mix);
    }

    private void setText(int id, String text) {
        TextView view = findViewById(id);
        if (!text.contentEquals(view.getText())) view.setText(text);
    }

    private void buildCalcTable() {
        GridLayout grid = findViewById(R.id.calc_grid);
        int[] headings = {R.string.blank, R.string.you, R.string.goal, R.string.off_by, R.string.points};
        for (int heading : headings) addCell(grid, R.layout.calc_heading).setText(heading);
        for (int row = 0; row < 3; row++) {
            TextView name = addCell(grid, R.layout.calc_cell);
            name.setText(NAMES[row]);
            name.setGravity(Gravity.START);
            for (int column = 0; column < 4; column++) cells[row][column] = addCell(grid, R.layout.calc_cell);
        }
    }

    private TextView addCell(GridLayout grid, int layout) {
        TextView cell = (TextView) getLayoutInflater().inflate(layout, grid, false);
        grid.addView(cell);
        return cell;
    }

    private void renderCalc(int[] color) {
        for (int i = 0; i < 3; i++) {
            int[] values = {color[i], game.target[i], game.off(color, i), game.points(color, i)};
            for (int column = 0; column < 4; column++) cells[i][column].setText(String.valueOf(values[column]));
        }
        setText(R.id.calc_sum, getString(R.string.calc_sum,
                game.points(color, 0), game.points(color, 1), game.points(color, 2), game.score(color)));
    }

    @Override public void onBackPressed() {
        if (warning.getVisibility() == View.VISIBLE) warn(false); else super.onBackPressed();
    }

    @Override protected void onPause() {
        super.onPause();
        stopHolds();
    }

    @Override public void onWindowFocusChanged(boolean hasFocus) {
        super.onWindowFocusChanged(hasFocus);
        if (hasFocus) getWindow().getDecorView().setSystemUiVisibility(
                View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY | View.SYSTEM_UI_FLAG_FULLSCREEN
                | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION | View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION);
    }
}

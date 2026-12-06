package de.pythonfitness.pumppause;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.SharedPreferences;
import android.graphics.Insets;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.view.WindowInsets;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.TextView;

import de.pythonfitness.pumppause.TrainingScene.Pose;

public final class MainActivity extends Activity {
    private SharedPreferences savedGame;
    private PumpGame game;
    private Pose pose;
    private String lastMessage;

    private TextView dayView;
    private TextView actionsView;
    private TextView captionView;
    private TextView statusView;
    private TrainingScene scene;
    private Button trainButton;
    private Button eatButton;
    private Button sleepButton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        accountForSystemBars(findViewById(R.id.game_scroll));

        dayView = findViewById(R.id.day);
        actionsView = findViewById(R.id.actions);
        captionView = findViewById(R.id.scene_caption);
        statusView = findViewById(R.id.status);
        scene = findViewById(R.id.scene);
        trainButton = findViewById(R.id.train);
        eatButton = findViewById(R.id.eat);
        sleepButton = findViewById(R.id.sleep);

        savedGame = getSharedPreferences("pump_pause", MODE_PRIVATE);
        restoreGame();

        trainButton.setOnClickListener(view -> updateAfterAction(Pose.TRAINING, game.train()));
        eatButton.setOnClickListener(view -> updateAfterAction(Pose.EATING, game.eat()));
        sleepButton.setOnClickListener(view -> updateAfterAction(Pose.RESTING, game.sleep()));
        findViewById(R.id.restart).setOnClickListener(view -> {
            game = new PumpGame();
            updateAfterAction(Pose.READY, getString(R.string.status_start));
        });
        findViewById(R.id.rules).setOnClickListener(view -> new AlertDialog.Builder(this)
                .setTitle(R.string.rules)
                .setMessage(R.string.rules_text)
                .setPositiveButton(R.string.close, null)
                .show());

        renderGame();
    }

    private void accountForSystemBars(View content) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            getWindow().setDecorFitsSystemWindows(false);
            content.setOnApplyWindowInsetsListener((view, windowInsets) -> {
                Insets bars = windowInsets.getInsets(
                        WindowInsets.Type.systemBars() | WindowInsets.Type.displayCutout());
                view.setPadding(bars.left, bars.top, bars.right, bars.bottom);
                return WindowInsets.CONSUMED;
            });
            content.requestApplyInsets();
        }
    }

    private void restoreGame() {
        try {
            if (savedGame.contains("day")) {
                game = new PumpGame(
                        savedGame.getInt("day", 1),
                        savedGame.getInt("energy", 100),
                        savedGame.getInt("hunger", 20),
                        savedGame.getInt("points", 0),
                        savedGame.getInt("actions", 0),
                        savedGame.getBoolean("finished", false));
                pose = Pose.valueOf(savedGame.getString("pose", Pose.READY.name()));
                lastMessage = savedGame.getString("message", getString(R.string.status_start));
                return;
            }
        } catch (IllegalArgumentException | ClassCastException invalidSave) {
            // Fall back to the first day if the stored values are unreadable.
        }
        game = new PumpGame();
        pose = Pose.READY;
        lastMessage = getString(R.string.status_start);
    }

    private void updateAfterAction(Pose nextPose, String message) {
        pose = nextPose;
        lastMessage = message;
        savedGame.edit()
                .putInt("day", game.day())
                .putInt("energy", game.energy())
                .putInt("hunger", game.hunger())
                .putInt("points", game.points())
                .putInt("actions", game.actionsUsed())
                .putBoolean("finished", game.isFinished())
                .putString("pose", pose.name())
                .putString("message", lastMessage)
                .apply();
        renderGame();
    }

    private void renderGame() {
        dayView.setText(game.isFinished()
                ? getString(R.string.week_over)
                : getString(R.string.day_format, game.day(), PumpGame.DAYS));
        actionsView.setVisibility(game.isFinished() ? View.GONE : View.VISIBLE);
        actionsView.setText(getResources().getQuantityString(
                R.plurals.actions_left, game.actionsLeft(), game.actionsLeft()));

        renderMeter(R.id.energy_value, R.id.energy_meter, game.energy(), 100);
        renderMeter(R.id.hunger_value, R.id.hunger_meter, game.hunger(), 100);
        renderMeter(R.id.points_value, R.id.points_meter, game.points(), PumpGame.GOAL);

        scene.setPose(pose);
        captionView.setText(switch (pose) {
            case READY -> R.string.pose_ready;
            case TRAINING -> R.string.pose_training;
            case EATING -> R.string.pose_eating;
            case RESTING -> R.string.pose_resting;
        });
        statusView.setText(lastMessage);

        trainButton.setEnabled(game.canTrain());
        eatButton.setEnabled(game.canEat());
        sleepButton.setEnabled(!game.isFinished());
        sleepButton.setText(game.day() == PumpGame.DAYS ? R.string.finish_week : R.string.sleep);
    }

    private void renderMeter(int valueId, int meterId, int value, int maximum) {
        TextView valueView = findViewById(valueId);
        ProgressBar meter = findViewById(meterId);
        valueView.setText(getString(R.string.meter_format, value, maximum));
        meter.setMax(maximum);
        meter.setProgress(Math.min(value, maximum));
    }
}

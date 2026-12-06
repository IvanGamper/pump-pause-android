package de.pythonfitness.pumppause;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Shader;
import android.util.AttributeSet;
import android.view.View;

public final class TrainingScene extends View {
    public enum Pose {
        READY, TRAINING, EATING, RESTING
    }

    private static final float SCENE_HEIGHT = 190f;
    private static final float CENTER_X = 180f;
    private static final int WALL = 0xff193437;
    private static final int WINDOW_LIGHT = 0xff315c58;
    private static final int WINDOW_FRAME = 0xff46736b;
    private static final int FLOOR = 0xff142b2e;
    private static final int FLOOR_LINE = 0xff254447;
    private static final int GOLD = 0xffffe082;
    private static final int MINT = 0xffa4e5be;
    private static final int SKIN = 0xffefa980;
    private static final int HAIR = 0xff263238;
    private static final int TROUSERS = 0xff78a3b2;
    private static final int SHOE = 0xffe6f4eb;

    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Shader wallLight = new LinearGradient(
            0, 0, 0, 142, new int[] { WALL, 0xff264d4c }, null, Shader.TileMode.CLAMP);
    private Pose pose = Pose.READY;

    public TrainingScene(Context context, AttributeSet attrs) {
        super(context, attrs);
        setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
    }

    public void setPose(Pose pose) {
        if (this.pose != pose) {
            this.pose = pose;
            invalidate();
        }
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        float scale = Math.min(getWidth() / 268f, getHeight() / SCENE_HEIGHT);
        if (scale <= 0f) {
            return;
        }

        canvas.drawColor(WALL);
        float side = getWidth() / (2 * scale);
        canvas.save();
        canvas.translate(getWidth() / 2f, (getHeight() - SCENE_HEIGHT * scale) / 2f);
        canvas.scale(scale, scale);
        canvas.translate(-CENTER_X, 0);
        drawStudio(canvas, CENTER_X - side, CENTER_X + side);

        if (pose == Pose.RESTING) {
            drawBench(canvas);
            canvas.save();
            canvas.translate(0, 14);
            canvas.rotate(-90, CENTER_X, 104);
            drawAthlete(canvas, Pose.READY);
            canvas.restore();
            drawRestDetails(canvas);
        } else {
            fill(0x540d1f20);
            canvas.drawOval(118, 148, 242, 163, paint);
            drawAthlete(canvas, pose);
            if (pose == Pose.TRAINING) {
                drawSpark(canvas, 125, 45, 4);
                drawSpark(canvas, 234, 45, 4);
            } else {
                drawDumbbell(canvas, 105, 149, -12);
                drawDumbbell(canvas, 255, 149, 12);
            }
        }
        canvas.restore();
    }

    private void drawStudio(Canvas canvas, float left, float right) {
        fill(WALL);
        paint.setShader(wallLight);
        canvas.drawRect(left, 0, right, 141, paint);
        paint.setShader(null);

        float windowLeft = Math.max(left + 15, 44);
        float windowRight = Math.min(right - 15, 316);
        fill(0xff224346);
        canvas.drawRoundRect(windowLeft, 17, windowRight, 116, 10, 10, paint);
        fill(WINDOW_LIGHT);
        canvas.drawRoundRect(windowLeft + 4, 21, windowRight - 4, 112, 7, 7, paint);
        fill(0xff527b69);
        canvas.drawOval(169, 30, 191, 52, paint);
        line(canvas, WINDOW_FRAME, 2, windowLeft + 5, 64, windowRight - 5, 64);
        line(canvas, WINDOW_FRAME, 3, 117, 21, 117, 112);
        line(canvas, WINDOW_FRAME, 3, 243, 21, 243, 112);

        fill(FLOOR);
        canvas.drawRect(left, 139, right, SCENE_HEIGHT, paint);
        line(canvas, WINDOW_FRAME, 1, left, 139, right, 139);
        line(canvas, FLOOR_LINE, 1, left, 170, right, 170);
        line(canvas, FLOOR_LINE, 1, 142, 139, 90, SCENE_HEIGHT);
        line(canvas, FLOOR_LINE, 1, 218, 139, 270, SCENE_HEIGHT);
    }

    private void drawAthlete(Canvas canvas, Pose currentPose) {
        line(canvas, TROUSERS, 12, 173, 114, 166, 148);
        line(canvas, TROUSERS, 12, 187, 114, 194, 148);
        fill(SHOE);
        canvas.drawRoundRect(154, 147, 171, 155, 4, 4, paint);
        canvas.drawRoundRect(189, 147, 206, 155, 4, 4, paint);

        if (currentPose == Pose.TRAINING) {
            drawArm(canvas, 165, 77, 152, 62, 146, 38);
            drawArm(canvas, 195, 77, 208, 62, 214, 38);
            drawDumbbell(canvas, 146, 34, -8);
            drawDumbbell(canvas, 214, 34, 8);
        } else if (currentPose == Pose.EATING) {
            drawArm(canvas, 165, 77, 157, 93, 154, 106);
            drawArm(canvas, 195, 77, 209, 94, 204, 65);
            fill(GOLD);
            canvas.drawOval(196, 50, 212, 65, paint);
            line(canvas, MINT, 3, 204, 51, 208, 47);
        } else {
            drawArm(canvas, 165, 77, 157, 93, 154, 106);
            drawArm(canvas, 195, 77, 203, 93, 206, 106);
        }

        fill(MINT);
        canvas.drawRoundRect(163, 70, 197, 120, 10, 10, paint);
        fill(0xff7acda4);
        canvas.drawRoundRect(167, 112, 193, 118, 3, 3, paint);
        fill(SKIN);
        canvas.drawRoundRect(175, 65, 185, 75, 4, 4, paint);
        canvas.drawRoundRect(168, 43, 192, 69, 10, 10, paint);
        fill(HAIR);
        canvas.drawRoundRect(167, 41, 193, 52, 5, 5, paint);
        line(canvas, GOLD, 2, 169, 51, 191, 51);
        fill(HAIR);
        canvas.drawCircle(175, 57, 1.1f, paint);
        canvas.drawCircle(185, 57, 1.1f, paint);
    }

    private void drawArm(Canvas canvas, float shoulderX, float shoulderY, float elbowX,
                         float elbowY, float handX, float handY) {
        line(canvas, SKIN, 8, shoulderX, shoulderY, elbowX, elbowY);
        line(canvas, SKIN, 8, elbowX, elbowY, handX, handY);
    }

    private void drawDumbbell(Canvas canvas, float x, float y, float tilt) {
        canvas.save();
        canvas.rotate(tilt, x, y);
        line(canvas, GOLD, 3, x - 10, y, x + 10, y);
        fill(GOLD);
        canvas.drawRoundRect(x - 13, y - 6, x - 8, y + 6, 2, 2, paint);
        canvas.drawRoundRect(x + 8, y - 6, x + 13, y + 6, 2, 2, paint);
        canvas.restore();
    }

    private void drawBench(Canvas canvas) {
        line(canvas, TROUSERS, 5, 140, 136, 135, 154);
        line(canvas, TROUSERS, 5, 220, 136, 225, 154);
        fill(WINDOW_FRAME);
        canvas.drawRoundRect(119, 130, 241, 140, 5, 5, paint);
    }

    private void drawRestDetails(Canvas canvas) {
        drawSpark(canvas, 106, 92, 3);
        drawSpark(canvas, 116, 80, 5);
        drawSpark(canvas, 130, 67, 3);
    }

    private void drawSpark(Canvas canvas, float x, float y, float radius) {
        line(canvas, GOLD, 1.5f, x - radius, y, x + radius, y);
        line(canvas, GOLD, 1.5f, x, y - radius, x, y + radius);
    }

    private void fill(int color) {
        paint.setColor(color);
    }

    private void line(Canvas canvas, int color, float thickness, float x1, float y1,
                      float x2, float y2) {
        paint.setColor(color);
        paint.setStrokeWidth(thickness);
        paint.setStrokeCap(Paint.Cap.ROUND);
        canvas.drawLine(x1, y1, x2, y2, paint);
    }
}

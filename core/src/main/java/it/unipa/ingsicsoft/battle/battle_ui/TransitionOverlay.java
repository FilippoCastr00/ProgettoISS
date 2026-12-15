package it.unipa.ingsicsoft.battle.battle_ui;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Matrix4;

public class TransitionOverlay {
    private final ShapeRenderer shapeRenderer = new ShapeRenderer();
    private final Matrix4 projectionMatrix = new Matrix4();
    private boolean active = false;
    private float elapsed = 0f;
    private final float duration;
    private Runnable onComplete;

    public TransitionOverlay(float duration) {
        this.duration = Math.max(0.2f, duration);
    }

    public void start(Runnable onComplete) {
        this.active = true;
        this.elapsed = 0f;
        this.onComplete = onComplete;
    }

    public boolean isActive() {
        return active;
    }

    public void updateAndRender(float delta, float viewportWidth, float viewportHeight) {
        if (!active) return;

        elapsed += delta;
        float progress = MathUtils.clamp(elapsed / duration, 0f, 1f);

        Gdx.gl.glEnable(GL20.GL_BLEND);
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);

        // Set the projection matrix to match the viewport dimensions
        projectionMatrix.setToOrtho2D(0, 0, viewportWidth, viewportHeight);
        shapeRenderer.setProjectionMatrix(projectionMatrix);
        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
        if (progress < 0.45f) {
            float flashPhase = progress / 0.45f;
            float alpha = Math.abs(MathUtils.sin(flashPhase * MathUtils.PI * 4f)) * 0.75f;
            shapeRenderer.setColor(1f, 1f, 1f, alpha);
            shapeRenderer.rect(0f, 0f, viewportWidth, viewportHeight);
        } else {
            float fadeProgress = (progress - 0.45f) / 0.55f;
            shapeRenderer.setColor(0f, 0f, 0f, fadeProgress);
            shapeRenderer.rect(0f, 0f, viewportWidth, viewportHeight);
        }
        shapeRenderer.end();

        Gdx.gl.glDisable(GL20.GL_BLEND);

        if (elapsed >= duration) {
            active = false;
            Runnable callback = this.onComplete;
            this.onComplete = null;
            if (callback != null) {
                callback.run();
            }
        }
    }

    public void dispose() {
        shapeRenderer.dispose();
    }
}

package it.unipa.ingsicsoft.entities;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.Rectangle;
import it.unipa.ingsicsoft.commands.Command;
import it.unipa.ingsicsoft.screens.DepthRenderable;
import java.util.List;
import java.util.function.Supplier;

public class WorldProp implements Interactable, DepthRenderable {

    private final Rectangle bounds;
    private final Rectangle interactionZone;
    private final List<Rectangle> obstacles;
    private final Texture primaryTexture;
    private final Texture secondaryTexture;
    private final Supplier<String> promptSupplier;
    private final Runnable onInteract;
    private boolean solid;
    private boolean toggled;

    private WorldProp(Builder b) {
        this.bounds = new Rectangle(b.x, b.y, b.w, b.h);
        this.interactionZone = new Rectangle(
            b.x - b.margin,
            b.y - b.margin,
            b.w + b.margin * 2f,
            b.h + b.margin * 2f
        );
        this.obstacles = b.obstacles;
        this.primaryTexture = b.primaryTexture;
        this.secondaryTexture = b.secondaryTexture;
        this.promptSupplier = b.promptSupplier;
        this.onInteract = b.onInteract;
        this.solid = b.solid;

        if (this.solid && this.obstacles != null) {
            this.obstacles.add(this.bounds);
        }
    }

    public boolean isToggled() {
        return toggled;
    }

    public void setSolid(boolean solid) {
        if (this.solid == solid || obstacles == null) return;
        this.solid = solid;
        if (solid) {
            if (!obstacles.contains(bounds)) obstacles.add(bounds);
        } else {
            obstacles.remove(bounds);
        }
    }

    @Override
    public Rectangle getInteractionBounds() {
        return interactionZone;
    }

    @Override
    public void interact(Player player) {
        toggled = !toggled;
        if (onInteract != null) {
            onInteract.run();
        }
    }

    @Override
    public String getPromptText() {
        return promptSupplier != null ? promptSupplier.get() : null;
    }

    @Override
    public float getDepthY() {
        return bounds.y;
    }

    @Override
    public void render(SpriteBatch batch) {
        Texture tex = (toggled && secondaryTexture != null) ? secondaryTexture : primaryTexture;
        if (tex != null) {
            batch.draw(tex, bounds.x, bounds.y, bounds.width, bounds.height);
        }
    }

    public static class Builder {
        private final float x, y, w, h;
        private final Texture primaryTexture;
        private Texture secondaryTexture;
        private List<Rectangle> obstacles;
        private float margin = 20f;
        private boolean solid = false;
        private Supplier<String> promptSupplier;
        private Runnable onInteract;

        public Builder(float x, float y, float w, float h, Texture primaryTexture) {
            this.x = x;
            this.y = y;
            this.w = w;
            this.h = h;
            this.primaryTexture = primaryTexture;
        }

        public Builder solid(List<Rectangle> obstacles) {
            this.solid = true;
            this.obstacles = obstacles;
            return this;
        }

        public Builder secondaryTexture(Texture tex) {
            this.secondaryTexture = tex;
            return this;
        }

        public Builder interactionMargin(float margin) {
            this.margin = margin;
            return this;
        }

        public Builder prompt(Supplier<String> promptSupplier) {
            this.promptSupplier = promptSupplier;
            return this;
        }

        public Builder onInteract(Runnable onInteract) {
            this.onInteract = onInteract;
            return this;
        }

        public Builder onInteract(Command command) {
            this.onInteract = command != null ? command::execute : null;
            return this;
        }

        public WorldProp build() {
            return new WorldProp(this);
        }
    }
}

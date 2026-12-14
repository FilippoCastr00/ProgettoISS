package it.unipa.ingsicsoft.entities;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import it.unipa.ingsicsoft.collision.BoxCollision;
import it.unipa.ingsicsoft.collision.Collision;
import it.unipa.ingsicsoft.screens.DepthRenderable;

import java.util.List;

public class Player implements DepthRenderable {
    private static final float DEFAULT_SIZE = 32f;
    private static final float DEFAULT_SPEED = 240f;
    
    // GabriellaMovement.png configuration
    // Image is 512x512 pixels
    // Frame layout (each frame is 64x128, 8 columns per row):
    // Row 0 (frames 0-7): DOWN (columns 0-3) and UP (columns 4-7)
    // Row 1 (frames 8-15): LEFT (8 frames, columns 0-7)
    // Row 2 (frames 16-23): RIGHT (8 frames, columns 0-7)
    // Row 3 (Y=384-511): EMPTY/BLANK - ignored
    // Total: 24 frames (4 DOWN + 4 UP + 8 LEFT + 8 RIGHT)
    private static final String SPRITE_PATH = "objects/GabriellaMovement.png";
    private static final int FRAME_WIDTH = 64;
    private static final int FRAME_HEIGHT = 128;
    
    // Scale factor to adjust Gabriella size
    // Original: 64x128, Scaled: 48x64 (0.75x width, 0.5x height - shorter)
    private static final float SPRITE_SCALE_X = 0.75f;
    private static final float SPRITE_SCALE_Y = 0.5f;
    private static final int SCALED_WIDTH = (int)(FRAME_WIDTH * SPRITE_SCALE_X);   // 48
    private static final int SCALED_HEIGHT = (int)(FRAME_HEIGHT * SPRITE_SCALE_Y); // 64
    
    // Padding within each frame (also scaled)
    private static final int PADDING_TOP = (int)(6 * SPRITE_SCALE_Y);    // ~3 pixels
    private static final int PADDING_BOTTOM = (int)(3 * SPRITE_SCALE_Y); // ~2 pixels
    private static final int ACTUAL_HEIGHT = (int)((FRAME_HEIGHT - PADDING_TOP - PADDING_BOTTOM) * SPRITE_SCALE_Y); // ~60 pixels
    
    // Frame indices for each direction
    // DOWN: 4 frames (indices 0-3)
    // UP: 4 frames (indices 4-7)
    // LEFT: 8 frames (indices 8-15)
    // RIGHT: 8 frames (indices 16-23)
    private static final int DOWN_NUM_FRAMES = 4;
    private static final int UP_NUM_FRAMES = 4;
    private static final int LEFT_NUM_FRAMES = 8;
    private static final int RIGHT_NUM_FRAMES = 8;


    private final Vector2 position;
    private final Texture texture;
    private final TextureRegion[] allFrames;
    private float speed = DEFAULT_SPEED;
    private float animationTimer = 0f;
    private int currentFrame = 0; // Start with DOWN frame 0
    private String currentDirection = "down";
    private int currentAnimationFrame = 0; // Track current frame within the direction's animation
    private boolean isMoving = false;
    
    // Frame indices arrays for each direction (different lengths)
    private final int[] downFrames = {0, 1, 2, 3}; // 4 frames
    private final int[] upFrames = {4, 5, 6, 7};   // 4 frames
    private final int[] leftFrames = {8, 9, 10, 11, 12, 13, 14, 15}; // 8 frames
    private final int[] rightFrames = {16, 17, 18, 19, 20, 21, 22, 23}; // 8 frames

    // --- Collision ---
    private final Rectangle bounds;
    private final Collision collisionStrategy;
    private final List<Rectangle> obstacles; // Only these boxes are solid

    public Player(float x, float y, List<Rectangle> obstacles) {
        this.position = new Vector2(x, y);
        this.obstacles = obstacles;
        // Adjust bounds height to match actual character height
        // Collision box size - make much smaller for easier navigation
        // Bounds: 16x30 (very small, easy to fit through doorways)
        this.bounds = new Rectangle(x, y, 16f, 30f);
        this.collisionStrategy = new BoxCollision();

        // Load GabriellaMovement.png sprite sheet (512x512)
        this.texture = new Texture(Gdx.files.internal(SPRITE_PATH));
        
        // Split sprite sheet into 24 animation frames (64x128 each)
        // Row 0: DOWN (0-3) and UP (4-7) - 8 frames total
        // Row 1: LEFT (8-15) - 8 frames
        // Row 2: RIGHT (16-23) - 8 frames
        // Row 3: EMPTY - ignored
        int totalFrames = 24;
        allFrames = new TextureRegion[totalFrames];
        for (int i = 0; i < totalFrames; i++) {
            // Calculate row and column for each frame
            // 8 columns per row (512 / 64 = 8)
            int row = i / 8; // 0=DOWN/UP row, 1=LEFT row, 2=RIGHT row, 3=empty
            int col = i % 8; // 0-7 within each row
            
            // Only load frames from rows 0, 1, 2 (ignore row 3)
            if (row < 3) {
                allFrames[i] = new TextureRegion(texture, col * FRAME_WIDTH, row * FRAME_HEIGHT, FRAME_WIDTH, FRAME_HEIGHT);
            }
        }
    }

    public Vector2 getPosition() { return position; }
    public Rectangle getBounds() { return bounds; }
    public float getCenterX() { return position.x + (DEFAULT_SIZE * SPRITE_SCALE_X) / 2f; }
    
    public float getBoundsWidth() { return bounds.width; }
    public float getBoundsHeight() { return bounds.height; }
    public float getCenterY() { return position.y + ACTUAL_HEIGHT / 2f; }

    public float getSpeed() { return speed; }
    public void setSpeed(float speed) { this.speed = Math.max(0f, speed); }
    
    public float getCurrentSpeed() {
        return speed;
    }
    
    public void setSpeedMultiplier(float multiplier) {
        this.speed = DEFAULT_SPEED * Math.max(0f, multiplier);
    }
    
    public boolean isRunning() {
        return speed > DEFAULT_SPEED * 1.5f;
    }

    /**
     * Moves the player, resolving collisions only against the registered obstacles.
     * There are no world limits: the world is unbounded.
     */
    public void move(float dx, float dy) {
        float nextX = position.x + dx;
        float nextY = position.y + dy;

        Rectangle nextBounds = new Rectangle(nextX, nextY, bounds.width, bounds.height);
        Vector2 resolvedPosition = new Vector2(nextX, nextY);

        for (Rectangle obstacle : obstacles) {
            if (nextBounds.overlaps(obstacle)) {
                // Fresh velocity for each obstacle: the strategy modifies it
                Vector2 velocity = new Vector2(dx, dy);
                resolvedPosition = collisionStrategy.resolve(bounds, nextBounds, obstacle, velocity);
                nextBounds.setPosition(resolvedPosition);
            }
        }

        position.set(resolvedPosition);
        bounds.setPosition(position);
    }

    /**
     * Updates animation state and marks whether player is moving.
     * Call this method and pass the isMoving parameter from input handling.
     */
    /**
     * Updates animation state and direction.
     * @param delta Time since last frame
     * @param isMoving Whether player is moving
     * @param moveX Horizontal movement (-1 left, 0 none, 1 right)
     * @param moveY Vertical movement (-1 down, 0 none, 1 up)
     */
    public void update(float delta, boolean isMoving, float moveX, float moveY) {
        this.isMoving = isMoving;
        
        // Determine direction based on movement
        if (isMoving) {
            // Priority: UP/DOWN first, then LEFT/RIGHT
            if (moveY < 0) {
                currentDirection = "down";
            } else if (moveY > 0) {
                currentDirection = "up";
            } else if (moveX > 0) {
                currentDirection = "right";
            } else if (moveX < 0) {
                currentDirection = "left";
            }
            
            // Animation update - toggle frames every 0.2 seconds
            animationTimer += delta;
            while (animationTimer >= 0.2f) {
                // Find current frame index in the direction array
                int[] currentDirectionFrames;
                switch (currentDirection) {
                    case "up": currentDirectionFrames = upFrames; break;
                    case "right": currentDirectionFrames = rightFrames; break;
                    case "left": currentDirectionFrames = leftFrames; break;
                    case "down":
                    default: currentDirectionFrames = downFrames; break;
                }
                
                // Find current frame position
                int currentPos = -1;
                for (int i = 0; i < currentDirectionFrames.length; i++) {
                    if (currentDirectionFrames[i] == currentFrame) {
                        currentPos = i;
                        break;
                    }
                }
                
                if (currentPos == -1) {
                    currentPos = 0; // Reset to first frame if not found
                }
                
                currentFrame = currentDirectionFrames[(currentPos + 1) % currentDirectionFrames.length];
                                currentFrame = currentDirectionFrames[(currentPos + 1) % currentDirectionFrames.length];
                animationTimer -= 0.2f; // Keep steady rhythm
            }
        } else {
            // When not moving, reset to first frame of current direction
            int[] currentDirectionFrames;
            switch (currentDirection) {
                case "up": currentDirectionFrames = upFrames; break;
                case "right": currentDirectionFrames = rightFrames; break;
                case "left": currentDirectionFrames = leftFrames; break;
                case "down":
                default: currentDirectionFrames = downFrames; break;
            }
            currentFrame = currentDirectionFrames[0];
        }
    }
    
    /**
     * Overloaded update method for compatibility.
     */
    public void update(float delta) {
        update(delta, false, 0f, 0f);
    }

    @Override
    public float getDepthY() { return position.y; }

    @Override
    public void render(SpriteBatch batch) {
        // Draw with animation - account for top padding in rendering position
        // Each frame is 64x128, scaled to 48x64 (0.75x width, 0.5x height)
        // We render at position.y + PADDING_TOP so the character appears at the correct vertical position
        float renderX = position.x;
        float renderY = position.y + PADDING_TOP;
        batch.draw(allFrames[currentFrame], renderX, renderY, 0, 0, 
                   allFrames[currentFrame].getRegionWidth(), allFrames[currentFrame].getRegionHeight(),
                   SPRITE_SCALE_X, SPRITE_SCALE_Y, 0);
    }

    public void dispose() { texture.dispose(); }
}

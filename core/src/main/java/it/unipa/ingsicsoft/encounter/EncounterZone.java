package it.unipa.ingsicsoft.encounter;

import com.badlogic.gdx.math.Rectangle;

public class EncounterZone {
    private final String name;
    private final String biome;
    private final Rectangle bounds;
    private final float encounterChancePerStep;

    public EncounterZone(String name, String biome, Rectangle bounds, float encounterChancePerStep) {
        this.name = name;
        this.biome = biome;
        this.bounds = bounds;
        this.encounterChancePerStep = encounterChancePerStep;
    }

    public boolean contains(Rectangle playerBounds) {
        return bounds.overlaps(playerBounds);
    }

    public String getName() {
        return name;
    }

    public String getBiome() {
        return biome;
    }

    public Rectangle getBounds() {
        return bounds;
    }

    public float getEncounterChancePerStep() {
        return encounterChancePerStep;
    }
}

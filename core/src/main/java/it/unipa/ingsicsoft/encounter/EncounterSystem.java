package it.unipa.ingsicsoft.encounter;

import com.badlogic.gdx.maps.MapLayer;
import com.badlogic.gdx.maps.MapObject;
import com.badlogic.gdx.maps.MapProperties;
import com.badlogic.gdx.maps.objects.RectangleMapObject;
import com.badlogic.gdx.maps.tiled.TiledMap;
import com.badlogic.gdx.maps.tiled.TiledMapTileLayer;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Rectangle;

import java.util.ArrayList;
import java.util.List;

public class EncounterSystem {
    private final List<EncounterZone> zones = new ArrayList<>();
    private final float defaultChancePerStep;
    private final EncounterListener listener;

    private int lastTileX = Integer.MIN_VALUE;
    private int lastTileY = Integer.MIN_VALUE;
    private boolean initializedLastTile = false;

    public EncounterSystem(float defaultChancePerStep, EncounterListener listener) {
        this.defaultChancePerStep = MathUtils.clamp(defaultChancePerStep, 0f, 1f);
        this.listener = listener;
    }

    public void loadZonesFromMap(TiledMap map, String layerName) {
        zones.clear();
        if (map == null) return;

        MapLayer layer = map.getLayers().get(layerName);
        if (layer == null) return;

        for (MapObject obj : layer.getObjects()) {
            if (obj instanceof RectangleMapObject) {
                Rectangle rect = new Rectangle(((RectangleMapObject) obj).getRectangle());
                MapProperties props = obj.getProperties();
                String name = obj.getName() != null ? obj.getName() : "grass_zone";
                String biome = props.get("biome", "kepler_red_grass", String.class);
                float chance = props.get("encounterChance", defaultChancePerStep, Float.class);
                zones.add(new EncounterZone(name, biome, rect, chance));
            }
        }
    }

    /**
     * Valuta l'incontro solo quando il giocatore entra in una nuova cella (tileX, tileY).
     */
    public void updateOnPlayerMove(Rectangle playerBounds, int currentTileX, int currentTileY) {
        if (!initializedLastTile) {
            lastTileX = currentTileX;
            lastTileY = currentTileY;
            initializedLastTile = true;
            return;
        }

        if (currentTileX == lastTileX && currentTileY == lastTileY) {
            return;
        }

        lastTileX = currentTileX;
        lastTileY = currentTileY;

        for (EncounterZone zone : zones) {
            if (zone.contains(playerBounds)) {
                if (MathUtils.random() < zone.getEncounterChancePerStep()) {
                    if (listener != null) {
                        listener.onEncounterTriggered(zone);
                    }
                }
                return;
            }
        }
    }

    /**
     * Alternativa basata su proprietà del tile ("grass" = true) sul layer indicato.
     */
    public void checkTilePropertyEncounter(TiledMapTileLayer tileLayer, int currentTileX, int currentTileY) {
        if (tileLayer == null) return;

        if (!initializedLastTile) {
            lastTileX = currentTileX;
            lastTileY = currentTileY;
            initializedLastTile = true;
            return;
        }

        if (currentTileX == lastTileX && currentTileY == lastTileY) {
            return;
        }

        lastTileX = currentTileX;
        lastTileY = currentTileY;

        TiledMapTileLayer.Cell cell = tileLayer.getCell(currentTileX, currentTileY);
        if (cell == null || cell.getTile() == null) return;

        Boolean isGrass = cell.getTile().getProperties().get("grass", Boolean.class);
        if (Boolean.TRUE.equals(isGrass) && MathUtils.random() < defaultChancePerStep) {
            if (listener != null) {
                Rectangle tileRect = new Rectangle(
                    currentTileX * tileLayer.getTileWidth(),
                    currentTileY * tileLayer.getTileHeight(),
                    tileLayer.getTileWidth(),
                    tileLayer.getTileHeight()
                );
                listener.onEncounterTriggered(
                    new EncounterZone("tile_grass", "kepler_red_grass", tileRect, defaultChancePerStep)
                );
            }
        }
    }

    public void resetLastTile() {
        initializedLastTile = false;
    }

    public List<EncounterZone> getZones() {
        return zones;
    }
}

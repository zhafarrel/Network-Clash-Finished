package com.NCFrontend.logic.abilities;

import com.NCFrontend.logic.CardAbility;
import com.NCFrontend.models.ProgramData;
import com.NCFrontend.screens.GameplayScreen;
import com.NCFrontend.ui.CardActor;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.math.Interpolation;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.actions.Actions;
import com.badlogic.gdx.utils.ObjectMap;

public class BackdoorBreachAbility implements CardAbility {
    @Override
    public void onDeath(CardActor owner, GameplayScreen screen) {
        // Tentukan apakah kartu yang mati milik player atau musuh
        boolean isPlayer = screen.activeCards.containsValue(owner, true);
        ObjectMap<String, CardActor> board = isPlayer ? screen.activeCards : screen.enemyActiveCards;

        // Cari index lane kartu yang mati di antara activeLanes
        int deadIdx = -1;
        for (int i = 0; i < screen.activeLanes.size; i++) {
            String lane = screen.activeLanes.get(i);
            if (board.get(lane) == owner) {
                deadIdx = i;
                break;
            }
        }

        if (deadIdx != -1) {
            Gdx.app.log("Skill", "BACKDOOR BREACH! Menyebarkan virus ke jaringan sekitar...");

            // Iterasi ke lane saat ini, kiri, dan kanan — hanya di antara activeLanes
            for (int i = deadIdx - 1; i <= deadIdx + 1; i++) {
                if (i >= 0 && i < screen.activeLanes.size) {
                    spawnWormAtLane(screen.activeLanes.get(i), isPlayer, screen, owner);
                }
            }
        }
    }

    private void spawnWormAtLane(String laneName, boolean isPlayer, GameplayScreen screen, CardActor owner) {
        ObjectMap<String, CardActor> board = isPlayer ? screen.activeCards : screen.enemyActiveCards;

        // Syarat 1: Lane harus ada di activeLanes (tidak terkunci)
        if (!screen.activeLanes.contains(laneName, false)) return;

        // Syarat 2: Lane harus kosong (agar tidak menimpa kartu teman sendiri)
        if (board.containsKey(laneName) && board.get(laneName) != owner) return;

        // Cari drop zone actor di stage untuk mendapatkan posisi X yang akurat
        int slotIdx = -1;
        for (int i = 0; i < screen.boardLanes.length; i++) {
            if (laneName.equals(screen.boardLanes[i])) {
                slotIdx = i;
                break;
            }
        }
        if (slotIdx == -1) return;

        Actor dropZone = screen.stage.getRoot().findActor("Slot " + slotIdx);
        if (dropZone == null) return;

        ProgramData wormData = new ProgramData("Worm Token", 0, 1, 1, "MALWARE", "Virus hasil replikasi Trojan Knight.");

        Texture tex;
        try {
            tex = new Texture(Gdx.files.internal("images/trojan.png"));
        } catch (Exception e) {
            tex = new Texture(Gdx.files.internal("libgdx.png"));
        }

        CardActor worm = new CardActor(wormData, tex);
        worm.isOnBoard = true;
        worm.isFaceUp = true;

        // Hitung posisi agar visual center tepat di tengah drop zone (sama dgn placeCardInSlot)
        float targetX = dropZone.getX() + (dropZone.getWidth() - worm.getWidth()) / 2f;
        float targetY;
        if (isPlayer) {
            targetY = dropZone.getY() + (dropZone.getHeight() - worm.getHeight()) / 2f;
        } else {
            targetY = dropZone.getY() + dropZone.getHeight() + 20f - worm.getOriginY() * (1f - 0.55f);
        }

        // Set posisi awal di tempat Trojan mati agar ada transisi visual
        worm.setPosition(owner.getX(), owner.getY());
        worm.setScale(0);
        worm.setColor(1, 1, 1, 0);

        // Tambahkan ke sistem logika
        board.put(laneName, worm);
        screen.stage.addActor(worm);

        // Animasi masuk ke drop zone
        worm.addAction(Actions.parallel(
            Actions.moveTo(targetX, targetY, 0.5f, Interpolation.pow3Out),
            Actions.scaleTo(0.55f, 0.55f, 0.5f, Interpolation.pow3Out),
            Actions.fadeIn(0.5f)
        ));
    }
}

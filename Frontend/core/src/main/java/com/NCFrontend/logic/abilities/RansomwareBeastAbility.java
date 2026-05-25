package com.NCFrontend.logic.abilities;

import com.NCFrontend.logic.CardAbility;
import com.NCFrontend.screens.GameplayScreen;
import com.NCFrontend.ui.CardActor;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.scenes.scene2d.actions.Actions;
import com.badlogic.gdx.utils.ObjectMap;

public class RansomwareBeastAbility implements CardAbility {
    @Override
    public void onFloop(CardActor owner, GameplayScreen screen) {
        boolean isPlayer = screen.activeCards.containsValue(owner, true);
        ObjectMap<String, CardActor> myBoard = isPlayer ? screen.activeCards : screen.enemyActiveCards;
        ObjectMap<String, CardActor> enemyBoard = isPlayer ? screen.enemyActiveCards : screen.activeCards;

        String myLane = null;
        for (ObjectMap.Entry<String, CardActor> entry : myBoard.entries()) {
            if (entry.value == owner) myLane = entry.key;
        }

        if (myLane != null && enemyBoard.containsKey(myLane)) {
            CardActor targetEnemy = enemyBoard.get(myLane);
            
            // Cek apakah dilindungi oleh Shadow Instance (Ghost Process)
            if (isProtectedByShadowInstance(targetEnemy, enemyBoard, screen.boardLanes)) {
                Gdx.app.log("Skill", "ENCRYPT Gagal: Target dilindungi oleh Shadow Instance (Ghost Process)!");
                targetEnemy.addAction(Actions.sequence(Actions.color(Color.GRAY, 0.1f), Actions.color(Color.WHITE, 0.1f)));
                return;
            }

            targetEnemy.isStunned = true;
            targetEnemy.isFlooped = true; // Kunci juga floopnya
            Gdx.app.log("Skill", "ENCRYPT! Ransomware Beast memberikan efek STUN pada " + targetEnemy.getData().name);

            targetEnemy.addAction(Actions.sequence(
                Actions.color(Color.YELLOW, 0.2f),
                Actions.moveBy(5, 0, 0.05f), Actions.moveBy(-10, 0, 0.05f), Actions.moveBy(5, 0, 0.05f),
                Actions.color(Color.LIGHT_GRAY, 0.5f)
            ));
        } else {
            Gdx.app.log("Skill", "ENCRYPT gagal: Tidak ada Program musuh di depan.");
        }
    }

    private boolean isProtectedByShadowInstance(CardActor target, ObjectMap<String, CardActor> board, String[] lanes) {
        String targetLane = null;
        for (ObjectMap.Entry<String, CardActor> entry : board.entries()) {
            if (entry.value == target) targetLane = entry.key;
        }
        if (targetLane == null) return false;

        int targetIndex = -1;
        for (int i = 0; i < lanes.length; i++) {
            if (lanes[i] != null && lanes[i].equalsIgnoreCase(targetLane)) {
                targetIndex = i;
                break;
            }
        }
        if (targetIndex == -1) return false;

        // Cek kiri
        if (targetIndex > 0 && lanes[targetIndex - 1] != null) {
            CardActor leftNeighbor = board.get(lanes[targetIndex - 1]);
            if (leftNeighbor != null && hasShadowInstance(leftNeighbor)) return true;
        }
        // Cek kanan
        if (targetIndex < lanes.length - 1 && lanes[targetIndex + 1] != null) {
            CardActor rightNeighbor = board.get(lanes[targetIndex + 1]);
            if (rightNeighbor != null && hasShadowInstance(rightNeighbor)) return true;
        }
        return false;
    }

    private boolean hasShadowInstance(CardActor card) {
        if (card.getData().abilities == null) return false;
        for (CardAbility ability : card.getData().abilities) {
            if (ability instanceof ShadowInstanceAbility) return true;
        }
        return false;
    }
}

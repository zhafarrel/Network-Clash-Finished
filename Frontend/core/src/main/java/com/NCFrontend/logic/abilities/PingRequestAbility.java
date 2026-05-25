package com.NCFrontend.logic.abilities;

import com.NCFrontend.logic.CardAbility;
import com.NCFrontend.logic.CombatResolver;
import com.NCFrontend.screens.GameplayScreen;
import com.NCFrontend.ui.CardActor;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.scenes.scene2d.actions.Actions;
import com.badlogic.gdx.utils.ObjectMap;

public class PingRequestAbility implements CardAbility {
    @Override
    public void onPlayScript(CardActor owner, String targetLane, GameplayScreen screen) {
        boolean isPlayer = screen.phaseManager.currentPhase == com.NCFrontend.managers.GamePhaseManager.GamePhase.PLAYER_MAIN;
        ObjectMap<String, CardActor> targetBoard = isPlayer ? screen.enemyActiveCards : screen.activeCards;

        if (targetBoard.containsKey(targetLane)) {
            CardActor target = targetBoard.get(targetLane);

            // --- CEK GHOST PROCESS (SHADOW INSTANCE) ---
            if (isProtectedByGhostProcess(targetLane, targetBoard)) {
                Gdx.app.log("Script", "PING REQUEST Diblokir: Target dilindungi Ghost Process Shadow Instance!");
                screen.uiManager.showNotification("PING REQUEST DIBLOKIR!\nShadow Instance melindungi target.");
                target.addAction(Actions.sequence(Actions.color(Color.PURPLE, 0.15f), Actions.color(Color.WHITE, 0.15f)));
                return;
            }
            // -------------------------------------------

            // Kurangi HP musuh sebanyak 2
            int currentHp = CombatResolver.getHp(target.getData());
            CombatResolver.setHp(target.getData(), currentHp - 2);

            Gdx.app.log("Script", "PING REQUEST! Menembak " + target.getData().name + " sebesar 2 Damage.");

            target.addAction(Actions.sequence(
                Actions.color(Color.RED, 0.1f),
                Actions.moveBy(10, 0, 0.05f), Actions.moveBy(-20, 0, 0.05f), Actions.moveBy(10, 0, 0.05f),
                Actions.color(Color.WHITE, 0.1f)
            ));

            if (CombatResolver.getHp(target.getData()) <= 0) {
                if (target.getData().abilities != null) {
                    for (CardAbility ability : target.getData().abilities) {
                        ability.onDeath(target, screen);
                    }
                }
                target.addAction(Actions.sequence(
                    Actions.parallel(Actions.scaleTo(0, 0, 0.3f), Actions.fadeOut(0.3f)),
                    Actions.removeActor()
                ));
                targetBoard.remove(targetLane);
            }

        } else {
            Gdx.app.log("Script", "PING REQUEST Gagal: Tidak ada target musuh di " + targetLane);
        }
    }

    /** Periksa apakah ada Shadow Instance di lane bersebelahan yang melindungi target */
    public static boolean isProtectedByGhostProcess(String targetLane, ObjectMap<String, CardActor> targetBoard) {
        String[] lanes = {"Localhost", "Cloud Storage", "DMZ", "Dark Node"};
        int targetIdx = -1;
        for (int i = 0; i < lanes.length; i++) {
            if (lanes[i].equalsIgnoreCase(targetLane)) { targetIdx = i; break; }
        }
        if (targetIdx == -1) return false;
        for (int delta = -1; delta <= 1; delta += 2) {
            int adjIdx = targetIdx + delta;
            if (adjIdx >= 0 && adjIdx < lanes.length) {
                CardActor adjCard = targetBoard.get(lanes[adjIdx]);
                if (adjCard != null && adjCard.getData().abilities != null) {
                    for (CardAbility ability : adjCard.getData().abilities) {
                        if (ability instanceof ShadowInstanceAbility) return true;
                    }
                }
            }
        }
        return false;
    }
}

package com.NCFrontend.logic.abilities;

import com.NCFrontend.logic.CardAbility;
import com.NCFrontend.screens.GameplayScreen;
import com.NCFrontend.ui.CardActor;
import com.NCFrontend.managers.AudioManager;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.utils.ObjectMap;

public class VanguardAbility implements CardAbility {
    @Override
    public CardActor onTargeting(CardActor owner, CardActor attacker, CardActor originalTarget, GameplayScreen screen) {
        // Periksa apakah penyerang memiliki Deep Infection (menembus Vanguard)
        if (attacker.getData().abilities != null) {
            for (CardAbility atkSkill : attacker.getData().abilities) {
                if (atkSkill instanceof DeepInfectionAbility) return originalTarget;
            }
        }

        com.badlogic.gdx.utils.Array<String> activeLanes = screen.activeLanes;
        int ownerIdx = -1, attackerIdx = -1;

        boolean isOwnerPlayer = screen.activeCards.containsValue(owner, true);
        boolean isAttackerPlayer = screen.activeCards.containsValue(attacker, true);

        if (isOwnerPlayer == isAttackerPlayer) return originalTarget;

        for (int i = 0; i < activeLanes.size; i++) {
            String lane = activeLanes.get(i);
            if ((isOwnerPlayer ? screen.activeCards.get(lane) : screen.enemyActiveCards.get(lane)) == owner) ownerIdx = i;
            if ((isAttackerPlayer ? screen.activeCards.get(lane) : screen.enemyActiveCards.get(lane)) == attacker) attackerIdx = i;
        }

        if (ownerIdx != -1 && attackerIdx != -1 && Math.abs(ownerIdx - attackerIdx) == 1) {
            // Vanguard selalu menarik serangan dari musuh yang berada di lane bersebelahan
            Gdx.app.log("Skill", "VANGUARD AKTIF! Serangan ditarik oleh " + owner.getData().name);
            AudioManager.getInstance().playShield();
            return owner;
        }

        return originalTarget;
    }
}

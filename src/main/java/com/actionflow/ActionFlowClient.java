package com.actionflow;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.ItemStack;

// NOTA: estos imports de Player Animation Library salen de su documentacion,
// pero no pude compilarlos aqui. Si alguno falla, deja el cursor sobre la clase
// en IntelliJ y usa "Import class": el nombre de la clase es el correcto.
import com.zigythebird.playeranim.api.PlayerAnimationAccess;
import com.zigythebird.playeranim.api.PlayerAnimationFactory;
import com.zigythebird.playeranim.animation.PlayerAnimationController;
import com.zigythebird.playeranimcore.enums.PlayState;
import com.zigythebird.playeranimcore.api.firstPerson.FirstPersonMode;
import com.zigythebird.playeranimcore.api.firstPerson.FirstPersonConfiguration;

public class ActionFlowClient implements ClientModInitializer {

    public static final String MOD_ID = "actionflow";

    // Identificador de nuestra capa de animacion (una por jugador).
    public static final Identifier LAYER_ID =
            Identifier.fromNamespaceAndPath(MOD_ID, "combat_layer");

    // Nombres de animaciones definidas en player_animations/combat.json
    private static final String ANIM_SLASH = "slash_right";
    private static final String ANIM_OVERHEAD = "overhead_smash";
    private static final String ANIM_PUNCH = "punch_right";

    // Guarda si cada jugador estaba golpeando en el tick anterior,
    // para detectar el momento exacto en que EMPIEZA el golpe.
    private final Map<UUID, Boolean> wasSwinging = new HashMap<>();

    @Override
    public void onInitializeClient() {
        registerAnimationLayer();
        ClientTickEvents.END_CLIENT_TICK.register(client -> onClientTick(client));
    }

    // Se registra una capa para CADA jugador (tu y los demas que veas).
    private void registerAnimationLayer() {
        PlayerAnimationFactory.ANIMATION_DATA_FACTORY.registerFactory(LAYER_ID, 1500, avatar -> {
            // El manejador de estado siempre devuelve STOP: solo reproducimos
            // animaciones disparadas a mano con triggerAnimation().
            PlayerAnimationController controller = new PlayerAnimationController(
                    avatar,
                    (ctrl, state, animSetter) -> PlayState.STOP);

            // --- PRIMERA PERSONA ---
            // THIRD_PERSON_MODEL dibuja partes del modelo de tercera persona
            // en primera persona, para que la animacion completa se vea.
            controller.setFirstPersonMode(FirstPersonMode.THIRD_PERSON_MODEL);
            controller.setFirstPersonConfiguration(
                    new FirstPersonConfiguration()
                            .setShowRightArm(true)
                            .setShowLeftArm(true)
                            .setShowRightItem(true)
                            .setShowLeftItem(true));
            return controller;
        });
    }

    private void onClientTick(Minecraft client) {
        if (client.level == null) {
            wasSwinging.clear();
            return;
        }

        for (AbstractClientPlayer player : client.level.players()) {
            boolean swingingNow = player.swinging;
            boolean swingingBefore = wasSwinging.getOrDefault(player.getUUID(), false);

            // Flanco de subida: antes no golpeaba, ahora si.
            if (swingingNow && !swingingBefore) {
                playAttackAnimation(player);
            }
            wasSwinging.put(player.getUUID(), swingingNow);
        }
    }

    private void playAttackAnimation(AbstractClientPlayer player) {
        PlayerAnimationController controller = (PlayerAnimationController)
                PlayerAnimationAccess.getPlayerAnimationLayer(player, LAYER_ID);
        if (controller == null) {
            return;
        }

        controller.triggerAnimation(
                Identifier.fromNamespaceAndPath(MOD_ID, chooseAnimation(player)));
    }

    // Elige la animacion segun lo que tenga el jugador en la mano.
    private String chooseAnimation(AbstractClientPlayer player) {
        ItemStack stack = player.getMainHandItem();

        if (stack.is(ItemTags.AXES)) {
            return ANIM_OVERHEAD;
        }
        if (stack.is(ItemTags.SWORDS)) {
            return ANIM_SLASH;
        }
        return ANIM_PUNCH;
    }
}

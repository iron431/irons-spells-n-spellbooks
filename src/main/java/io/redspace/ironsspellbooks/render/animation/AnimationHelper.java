package io.redspace.ironsspellbooks.render.animation;

import com.zigythebird.playeranim.animation.PlayerAnimationController;
import com.zigythebird.playeranim.api.PlayerAnimationAccess;
import com.zigythebird.playeranim.api.PlayerAnimationFactory;
import com.zigythebird.playeranimcore.animation.layered.modifier.AbstractFadeModifier;
import com.zigythebird.playeranimcore.api.firstPerson.FirstPersonConfiguration;
import com.zigythebird.playeranimcore.api.firstPerson.FirstPersonMode;
import com.zigythebird.playeranimcore.enums.PlayState;
import com.zigythebird.playeranimcore.easing.EasingType;
import io.redspace.ironsspellbooks.api.spells.SpellAnimations;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Player;

import static io.redspace.ironsspellbooks.config.ClientConfigs.SHOW_FIRST_PERSON_ARMS;
import static io.redspace.ironsspellbooks.config.ClientConfigs.SHOW_FIRST_PERSON_ITEMS;

/** Bridges Iron's Spells casting animations to the 26.3 Player Animation Library API. */
public final class AnimationHelper {
    private AnimationHelper() {}

    public static void initializePlayerAnimationFactory() {
        PlayerAnimationFactory.ANIMATION_DATA_FACTORY.registerFactory(
                SpellAnimations.ANIMATION_RESOURCE,
                42,
                avatar -> new PlayerAnimationController(avatar,
                        (controller, animationData, animationSetter) -> controller.getTriggeredAnimation() == null ? PlayState.STOP : PlayState.CONTINUE));
    }

    private static PlayerAnimationController getController(AbstractClientPlayer player) {
        var layer = PlayerAnimationAccess.getPlayerAnimationLayer(player, SpellAnimations.ANIMATION_RESOURCE);
        return layer instanceof PlayerAnimationController controller ? controller : null;
    }

    public static void cancelPlayerAnimation(AbstractClientPlayer player) {
        var controller = getController(player);
        if (controller != null) {
            // Clear the triggered clip and stop the controller so its last frame
            // cannot remain posed after a spell finishes or is cancelled.
            controller.stopTriggeredAnimation();
            controller.stop();
            controller.setFirstPersonMode(FirstPersonMode.DISABLED);
        }
    }
    public static void animatePlayerStart(Player player, Identifier animation) {
        if (!(player instanceof AbstractClientPlayer clientPlayer))
            return;

        var controller = getController(clientPlayer);
        if (controller == null)
            return;

        boolean showArms = SHOW_FIRST_PERSON_ARMS.get();
        boolean showItems = SHOW_FIRST_PERSON_ITEMS.get();
        if (showArms || showItems) {
            controller.setFirstPersonMode(FirstPersonMode.THIRD_PERSON_MODEL);
            controller.setFirstPersonConfiguration(new FirstPersonConfiguration(showArms, showArms, showItems, showItems));
        } else {
            controller.setFirstPersonMode(FirstPersonMode.DISABLED);
        }

        controller.triggerAnimation(animation);
    }
}
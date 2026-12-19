package io.redspace.ironsspellbooks.util;

import com.geckolib.animation.AnimationController;

public final class GeckoCompat {
    private GeckoCompat() {}

    public static boolean isStopped(AnimationController<?> controller) {
        return controller.getCurrentRawAnimation() == null || controller.hasAnimationFinished();
    }

    public static boolean isRunning(AnimationController<?> controller) {
        // GeckoLib 5 keeps the last AnimationPoint and timeline available after
        // a clip finishes. isAnimatingBones() only reports that bone data exists,
        // not that the animation is still running; use the actual playback state.
        return controller.getCurrentRawAnimation() != null && !controller.hasAnimationFinished();
    }
}
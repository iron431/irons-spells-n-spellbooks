package io.redspace.ironsspellbooks.render;

import io.redspace.ironsspellbooks.entity.spells.fireball.FireballRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;

/** Uses the new shared projectile render pipeline for vanilla ghast and blaze fireballs. */
public class ReplacedFireballRenderer extends FireballRenderer {
    public ReplacedFireballRenderer(EntityRendererProvider.Context context, float scale, float backupScale) {
        super(context, scale);
    }
}

package net.galak.vohasar.client.render;

import net.galak.vohasar.client.model.HumanoidAnimations;
import net.galak.vohasar.client.model.HumanoidVohasarModel;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Mob;

/**
 * Renderer of a mob on the shared humanoid rig (unified mob plan, §8.5): the concrete renderer only
 * supplies its texture and shadow size, since rig and animations are shared.
 */
public abstract class HumanoidVohasarRenderer<T extends Mob>
        extends MobRenderer<T, HumanoidVohasarModel<T>> {

    private final ResourceLocation texture;

    protected HumanoidVohasarRenderer(EntityRendererProvider.Context context, ResourceLocation texture,
                                      float shadowRadius) {
        this(context, texture, shadowRadius,
                new HumanoidVohasarModel<>(context.bakeLayer(HumanoidVohasarModel.LAYER_LOCATION),
                        HumanoidAnimations.create()));
    }

    /**
     * Variant for a mob with its own humanoid-shaped rig: the geometry is baked from the given layer
     * while the part names (and therefore the shared animations) stay the same.
     */
    protected HumanoidVohasarRenderer(EntityRendererProvider.Context context, ResourceLocation texture,
                                      float shadowRadius, HumanoidVohasarModel<T> model) {
        super(context, model, shadowRadius);
        this.texture = texture;
    }

    @Override
    public ResourceLocation getTextureLocation(T entity) {
        return this.texture;
    }
}

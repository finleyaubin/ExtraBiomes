package net.winepicfin.extrabiomes.entity.client;

import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.world.entity.Mob;
import net.winepicfin.extrabiomes.entity.client.layers.WitchHatLayer;

public abstract class WitchHatMobRenderer<T extends Mob, M extends HierarchicalModel<T>> extends MobRenderer<T, M> {
    protected WitchHatMobRenderer(EntityRendererProvider.Context context, M model, float shadowRadius,
                                  LayerDefinition hatShape, String... hatWearingPath) {
        super(context, model, shadowRadius);
        this.addLayer(new WitchHatLayer<>(this, hatShape.bakeRoot(), hatWearingPath));
    }
}

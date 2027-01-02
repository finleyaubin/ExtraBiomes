package net.winepicfin.extrabiomes.entity.client;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.world.entity.Mob;
import net.winepicfin.extrabiomes.entity.WitchHatSeason;
import net.winepicfin.extrabiomes.entity.client.layers.WitchHatLayer;
import net.winepicfin.extrabiomes.entity.client.state.WitchHatRenderState;

import java.time.LocalDate;

public abstract class WitchHatMobRenderer<T extends Mob, S extends WitchHatRenderState, M extends EntityModel<? super S>>
        extends MobRenderer<T, S, M> {
    protected WitchHatMobRenderer(EntityRendererProvider.Context context, M model, float shadowRadius,
                                  LayerDefinition hatShape, String... hatWearingPath) {
        super(context, model, shadowRadius);
        this.addLayer(new WitchHatLayer<>(this, hatShape.bakeRoot(), hatWearingPath));
    }

    @Override
    public void extractRenderState(T entity, S state, float partialTick) {
        super.extractRenderState(entity, state, partialTick);
        state.wearsWitchHat = WitchHatSeason.wearsWitchHat(entity.getName().getString(), LocalDate.now());
        state.entityType = entity.getType();
    }
}

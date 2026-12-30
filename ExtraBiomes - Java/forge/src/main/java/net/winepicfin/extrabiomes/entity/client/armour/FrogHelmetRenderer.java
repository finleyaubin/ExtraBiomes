package net.winepicfin.extrabiomes.entity.client.armour;

import net.winepicfin.extrabiomes.forge.item.custom.FrogHelmetItem;
import software.bernie.geckolib3.renderers.geo.GeoArmorRenderer;

public class FrogHelmetRenderer extends GeoArmorRenderer<FrogHelmetItem> {
    public FrogHelmetRenderer(){
        super(new FrogHelmetModel());
    }
}

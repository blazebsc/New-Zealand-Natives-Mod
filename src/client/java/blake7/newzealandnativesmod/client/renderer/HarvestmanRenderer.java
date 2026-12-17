package blake7.newzealandnativesmod.client.renderer;

import blake7.newzealandnativesmod.NativesId;
import blake7.newzealandnativesmod.entity.NativesEntity;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.util.Identifier;
//? if >=1.21.5 {
/*import net.minecraft.client.render.entity.state.EntityRenderState;
*///?}
import software.bernie.geckolib.renderer.GeoEntityRenderer;
//? if >=1.21.2 && <1.21.5 {
/*import software.bernie.geckolib.renderer.GeoRenderer;
*///?}
//? if >=1.21.5 {
/*import software.bernie.geckolib.renderer.base.GeoRenderState;
*///?}

//? if <=1.21.4 {
public class HarvestmanRenderer extends GeoEntityRenderer<NativesEntity> {
//?} else {
/*public class HarvestmanRenderer extends GeoEntityRenderer<NativesEntity, EntityRenderState> {
*///?}
    public HarvestmanRenderer(EntityRendererFactory.Context ctx) {
        super(ctx, new HarvestmanModel());
    }
}

class HarvestmanModel extends software.bernie.geckolib.model.GeoModel<NativesEntity> {
    @Override
//? if <=1.21.1 {
    public Identifier getModelResource(NativesEntity object) {
        return NativesId.of("geo/harvestman.geo.json");
//?}
//? if >=1.21.2 && <1.21.5 {
    /*public Identifier getModelResource(NativesEntity object, GeoRenderer<NativesEntity> renderer) {
        return NativesId.of("geo/harvestman.geo.json");
*///?}
//? if >=1.21.5 {
    /*public Identifier getModelResource(GeoRenderState renderState) {
        return NativesId.of("geo/harvestman");
*///?}
    }

    @Override
//? if <=1.21.1 {
    public Identifier getTextureResource(NativesEntity object) {
//?}
//? if >=1.21.2 && <1.21.5 {
    /*public Identifier getTextureResource(NativesEntity object, GeoRenderer<NativesEntity> renderer) {
*///?}
//? if >=1.21.5 {
    /*public Identifier getTextureResource(GeoRenderState renderState) {
*///?}
        return NativesId.of("textures/entity/harvestman/harvestman.png");
    }

    @Override
    public Identifier getAnimationResource(NativesEntity animatable) {
//? if <=1.21.4 {
        return NativesId.of("animations/harvestman.animation.json");
//?} else {
        /*return NativesId.of("harvestman");
*///?}
    }
}

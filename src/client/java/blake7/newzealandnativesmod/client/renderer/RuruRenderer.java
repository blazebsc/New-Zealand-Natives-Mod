package blake7.newzealandnativesmod.client.renderer;

import blake7.newzealandnativesmod.NativesId;
import blake7.newzealandnativesmod.entity.RuruEntity;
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
public class RuruRenderer extends GeoEntityRenderer<RuruEntity> {
//?} else {
/*public class RuruRenderer extends GeoEntityRenderer<RuruEntity, EntityRenderState> {
*///?}
    public RuruRenderer(EntityRendererFactory.Context ctx) {
        super(ctx, new RuruModel());
    }
}

class RuruModel extends software.bernie.geckolib.model.GeoModel<RuruEntity> {
    @Override
//? if <=1.21.1 {
    public Identifier getModelResource(RuruEntity object) {
        return NativesId.of("geo/ruru.geo.json");
//?}
//? if >=1.21.2 && <1.21.5 {
    /*public Identifier getModelResource(RuruEntity object, GeoRenderer<RuruEntity> renderer) {
        return NativesId.of("geo/ruru.geo.json");
*///?}
//? if >=1.21.5 {
    /*public Identifier getModelResource(GeoRenderState renderState) {
        return NativesId.of("geo/ruru");
*///?}
    }

    @Override
//? if <=1.21.1 {
    public Identifier getTextureResource(RuruEntity object) {
//?}
//? if >=1.21.2 && <1.21.5 {
    /*public Identifier getTextureResource(RuruEntity object, GeoRenderer<RuruEntity> renderer) {
*///?}
//? if >=1.21.5 {
    /*public Identifier getTextureResource(GeoRenderState renderState) {
*///?}
        return NativesId.of("textures/entity/ruru/ruru.png");
    }

    @Override
    public Identifier getAnimationResource(RuruEntity animatable) {
//? if <=1.21.4 {
        return NativesId.of("animations/ruru.animation.json");
//?} else {
        /*return NativesId.of("ruru");
*///?}
    }
}

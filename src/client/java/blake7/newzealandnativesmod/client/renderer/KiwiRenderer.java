package blake7.newzealandnativesmod.client.renderer;

import blake7.newzealandnativesmod.NativesId;
import blake7.newzealandnativesmod.entity.KiwiEntity;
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
public class KiwiRenderer extends GeoEntityRenderer<KiwiEntity> {
//?} else {
/*public class KiwiRenderer extends GeoEntityRenderer<KiwiEntity, EntityRenderState> {
*///?}
    public KiwiRenderer(EntityRendererFactory.Context ctx) {
        super(ctx, new KiwiModel());
    }
}

class KiwiModel extends software.bernie.geckolib.model.GeoModel<KiwiEntity> {
    @Override
//? if <=1.21.1 {
    public Identifier getModelResource(KiwiEntity object) {
        return NativesId.of("geo/kiwi.geo.json");
//?}
//? if >=1.21.2 && <1.21.5 {
    /*public Identifier getModelResource(KiwiEntity object, GeoRenderer<KiwiEntity> renderer) {
        return NativesId.of("geo/kiwi.geo.json");
*///?}
//? if >=1.21.5 {
    /*public Identifier getModelResource(GeoRenderState renderState) {
        return NativesId.of("geo/kiwi");
*///?}
    }

    @Override
//? if <=1.21.1 {
    public Identifier getTextureResource(KiwiEntity object) {
//?}
//? if >=1.21.2 && <1.21.5 {
    /*public Identifier getTextureResource(KiwiEntity object, GeoRenderer<KiwiEntity> renderer) {
*///?}
//? if >=1.21.5 {
    /*public Identifier getTextureResource(GeoRenderState renderState) {
*///?}
        return NativesId.of("textures/entity/kiwi/kiwi.png");
    }

    @Override
    public Identifier getAnimationResource(KiwiEntity animatable) {
//? if <=1.21.4 {
        return NativesId.of("animations/kiwi.animation.json");
//?} else {
        /*return NativesId.of("kiwi");
*///?}
    }
}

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
public class RedAdmiralRenderer extends GeoEntityRenderer<NativesEntity> {
//?} else {
/*public class RedAdmiralRenderer extends GeoEntityRenderer<NativesEntity, EntityRenderState> {
*///?}
    public RedAdmiralRenderer(EntityRendererFactory.Context ctx) {
        super(ctx, new RedAdmiralModel());
    }
}

class RedAdmiralModel extends software.bernie.geckolib.model.GeoModel<NativesEntity> {
    @Override
//? if <=1.21.1 {
    public Identifier getModelResource(NativesEntity object) {
        return NativesId.of("geo/red_admiral.geo.json");
//?}
//? if >=1.21.2 && <1.21.5 {
    /*public Identifier getModelResource(NativesEntity object, GeoRenderer<NativesEntity> renderer) {
        return NativesId.of("geo/red_admiral.geo.json");
*///?}
//? if >=1.21.5 {
    /*public Identifier getModelResource(GeoRenderState renderState) {
        return NativesId.of("geo/red_admiral");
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
        return NativesId.of("textures/entity/red_admiral/red_admiral.png");
    }

    @Override
    public Identifier getAnimationResource(NativesEntity animatable) {
//? if <=1.21.4 {
        return NativesId.of("animations/monarch.animation.json");
//?} else {
        /*return NativesId.of("monarch");
*///?}
    }
}

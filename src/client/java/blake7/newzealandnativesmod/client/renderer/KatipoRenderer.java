package blake7.newzealandnativesmod.client.renderer;

import blake7.newzealandnativesmod.NativesId;
import blake7.newzealandnativesmod.entity.KatipoEntity;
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
public class KatipoRenderer extends GeoEntityRenderer<KatipoEntity> {
//?} else {
/*public class KatipoRenderer extends GeoEntityRenderer<KatipoEntity, EntityRenderState> {
*///?}
    public KatipoRenderer(EntityRendererFactory.Context ctx) {
        super(ctx, new KatipoModel());
    }
}

class KatipoModel extends software.bernie.geckolib.model.GeoModel<KatipoEntity> {
    @Override
//? if <=1.21.1 {
    public Identifier getModelResource(KatipoEntity object) {
        return NativesId.of("geo/katipo.geo.json");
//?}
//? if >=1.21.2 && <1.21.5 {
    /*public Identifier getModelResource(KatipoEntity object, GeoRenderer<KatipoEntity> renderer) {
        return NativesId.of("geo/katipo.geo.json");
*///?}
//? if >=1.21.5 {
    /*public Identifier getModelResource(GeoRenderState renderState) {
        return NativesId.of("geo/katipo");
*///?}
    }

    @Override
//? if <=1.21.1 {
    public Identifier getTextureResource(KatipoEntity object) {
//?}
//? if >=1.21.2 && <1.21.5 {
    /*public Identifier getTextureResource(KatipoEntity object, GeoRenderer<KatipoEntity> renderer) {
*///?}
//? if >=1.21.5 {
    /*public Identifier getTextureResource(GeoRenderState renderState) {
*///?}
        return NativesId.of("textures/entity/katipo/katipo.png");
    }

    @Override
    public Identifier getAnimationResource(KatipoEntity animatable) {
//? if <=1.21.4 {
        return NativesId.of("animations/katipo.animation.json");
//?} else {
        /*return NativesId.of("katipo");
*///?}
    }
}

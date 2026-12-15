package cn.mlus.bettervannilafishes.client.animator;

import cn.mlus.bettervannilafishes.entity.dermochelyscoriacea.DermochelysCoriacea;
import net.minecraft.util.Mth;
import software.bernie.geckolib.core.animation.AnimationState;
import software.bernie.geckolib.model.GeoModel;

public class DermochelysCoriaceaAnimator extends GeneralAnimator<DermochelysCoriacea> {
    private boolean yawInitialized;
    private float previousYaw;
    private float continuousYaw;

    public DermochelysCoriaceaAnimator(DermochelysCoriacea entity) {
        super(entity);
    }

    @Override
    public void tick() {
        super.tick();
        float yaw = -entity.yBodyRot;
        if (!this.yawInitialized) {
            this.yawInitialized = true;
            this.continuousYaw = yaw;
            yawTrail.fill(yaw);
        } else {
            // Unwrap before interpolation so crossing a full turn cannot create a roll spike.
            this.continuousYaw += Mth.wrapDegrees(yaw - this.previousYaw);
        }
        this.previousYaw = yaw;
        yawTrail.set(this.continuousYaw);
    }

    @Override
    public void animate(GeoModel<DermochelysCoriacea> model, AnimationState<DermochelysCoriacea> animationState) {
        if (!entity.isInWater()) return;

        float turn = Mth.wrapDegrees(yawTrail.get(partialTicks, 0, 3));
        float headYaw = Mth.clamp(-turn * 0.975F, -5.0F, 5.0F) * Mth.DEG_TO_RAD;
        float tailYaw = Mth.clamp(turn * 0.9F, -12.0F, 12.0F) * Mth.DEG_TO_RAD;
        float roll = Mth.clamp(-turn * (11.0F / 12.0F), -11.0F, 11.0F) * Mth.DEG_TO_RAD;

        model.getBone("head").ifPresent(head -> head.setRotY(head.getRotY() + headYaw));
        model.getBone("tail").ifPresent(tail -> tail.setRotY(tail.getRotY() + tailYaw));
        model.getBone("root").ifPresent(root -> root.setRotZ(root.getRotZ() + roll));
    }
}

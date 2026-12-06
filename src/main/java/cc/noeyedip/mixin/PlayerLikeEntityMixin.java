package cc.noeyedip.mixin;

import net.minecraft.entity.EntityDimensions;
import net.minecraft.entity.EntityPose;
import net.minecraft.entity.PlayerLikeEntity;
import net.minecraft.entity.player.PlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * 蹲下时不再降低眼睛高度。
 *
 * 原版里玩家蹲下（CROUCHING）时，碰撞箱是 0.6 x 1.5，眼睛高度被改成 1.27，
 * 相机正是读这个眼睛高度，所以视角会往下沉。
 *
 * 这里在“基础尺寸”这一层把蹲下姿势的眼睛高度换回站立时的值（1.62），
 * 碰撞箱（0.6 x 1.5）保持不变，只影响眼睛/相机高度。
 */
@Mixin(PlayerLikeEntity.class)
public abstract class PlayerLikeEntityMixin {

	@Inject(method = "getBaseDimensions", at = @At("RETURN"), cancellable = true)
	private void noEyeDip$keepStandingEyeHeight(EntityPose pose, CallbackInfoReturnable<EntityDimensions> cir) {
		if (pose != EntityPose.CROUCHING || !((Object) this instanceof PlayerEntity)) {
			return;
		}

		EntityDimensions crouching = cir.getReturnValue();
		float standingEyeHeight = 1.62F / 1.27F * crouching.eyeHeight();
		cir.setReturnValue(crouching.withEyeHeight(standingEyeHeight));
	}
}

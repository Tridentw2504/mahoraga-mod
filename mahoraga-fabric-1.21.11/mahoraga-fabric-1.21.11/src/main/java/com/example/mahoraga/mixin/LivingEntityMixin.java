package com.example.mahoraga.mixin;

import com.example.mahoraga.MahoragaMod;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(LivingEntity.class)
public abstract class LivingEntityMixin {

    // Giam sat thuong TRUOC khi tru mau that
    // Luu y: tu Minecraft 1.21.2+, ham LivingEntity.damage co tham so ServerWorld o dau
    @ModifyVariable(method = "damage", at = @At("HEAD"), argsOnly = true)
    private float mahoraga$adaptDamage(float amount, ServerWorld world, DamageSource source) {
        LivingEntity self = (LivingEntity) (Object) this;
        if (!(self instanceof PlayerEntity player)) return amount;
        if (!MahoragaMod.isEnabled(player)) return amount;

        String cause = source.getName();
        int currentStacks = MahoragaMod.getStacks(player, cause);
        float reduction = currentStacks * 0.16f; // Moi tang giam 16%
        float modifiedAmount = amount * (1.0f - reduction);

        int nextStacks = MahoragaMod.incrementAdaptation(player, cause);
        int pct = nextStacks * 16;
        player.sendMessage(
            Text.literal("§7[Dharma] Thich nghi §f" + cause + "§7: §e" + nextStacks + "/" + MahoragaMod.MAX_STACKS + " §7(-" + pct + "% sat thuong)"),
            true
        );

        // Dat toi da tang -> day lui ke tan cong
        if (nextStacks == MahoragaMod.MAX_STACKS && source.getAttacker() instanceof Entity attacker) {
            double dx = attacker.getX() - player.getX();
            double dz = attacker.getZ() - player.getZ();
            attacker.addVelocity(dx * 0.5, 0.35, dz * 0.5);
            attacker.velocityModified = true;
        }

        return modifiedAmount;
    }
}

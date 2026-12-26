package antan.championsparity.mixin;

import antan.championsparity.battle.ShowdownPatch;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

@Pseudo
@Mixin(targets = "com.cobblemon.mod.common.battles.runner.graal.GraalShowdownService", remap = false)
public abstract class GraalShowdownServiceMixin {
    @ModifyExpressionValue(
            method = "boot",
            at = @At(
                    value = "INVOKE",
                    target = "Lkotlin/io/FilesKt;readText$default(Ljava/io/File;Ljava/nio/charset/Charset;ILjava/lang/Object;)Ljava/lang/String;"
            ),
            remap = false
    )
    private String championsparity$patchEntryScript(String source) {
        return ShowdownPatch.apply(source);
    }
}

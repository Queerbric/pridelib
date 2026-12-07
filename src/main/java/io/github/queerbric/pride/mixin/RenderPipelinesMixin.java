package io.github.queerbric.pride.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.blaze3d.pipeline.PipelineCache;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.renderpearl.api.pipeline.RenderPassLayout;
import io.github.queerbric.pride.PrideClient;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.renderer.RenderPassLayouts;
import net.minecraft.client.renderer.pipeline.RenderPipelines;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

import java.util.List;
import java.util.stream.Stream;

@Environment(EnvType.CLIENT)
@Mixin(RenderPipelines.class)
public class RenderPipelinesMixin {
	@Shadow
	private static void precompiledDynamic(List<PipelineCache.Key> dynamicPipelines, RenderPipeline pipeline, RenderPassLayout firstLayout, RenderPassLayout... renderPassLayouts) {throw new UnsupportedOperationException("Implemented via mixin");}

	@WrapOperation(method = "dynamicPipelinesToPrecompile", at = @At(value = "INVOKE", target = "Ljava/util/List;stream()Ljava/util/stream/Stream;"))
	private static Stream<PipelineCache.Key> pride$wrapDynamicPipelines(List<PipelineCache.Key> instance, Operation<Stream<PipelineCache.Key>> original) {
		precompiledDynamic(instance, PrideClient.FLAG_SHAPE_CIRCLE_PRECOMPILED_PIPELINE, RenderPassLayouts.COLOR_DEPTH);
		return original.call(instance);
	}
}

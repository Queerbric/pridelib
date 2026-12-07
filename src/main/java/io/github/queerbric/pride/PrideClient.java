package io.github.queerbric.pride;

import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.renderpearl.api.pipeline.ColorTargetState;
import com.mojang.renderpearl.api.pipeline.CompareOp;
import com.mojang.renderpearl.api.pipeline.DepthStencilState;
import com.mojang.renderpearl.api.pipeline.PrimitiveTopology;
import io.github.queerbric.pride.impl.platform.Platform;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.renderer.BindGroupLayouts;
import net.minecraft.client.renderer.pipeline.RenderPipelines;
import net.minecraft.resources.Identifier;

@Environment(EnvType.CLIENT)
public final class PrideClient {
	public static final String NAMESPACE = "pride";

	public static final GuiPipeline FLAG_SHAPE_TRIANGLE_RENDER_PIPELINE = GuiPipeline.of(() -> RenderPipeline.builder(RenderPipelines.GLOBALS_SNIPPET)
			.withBindGroupLayout(BindGroupLayouts.PROJECTION)
			.withBindGroupLayout(BindGroupLayouts.DYNAMIC_TRANSFORMS)
			.withLocation(id("flag_shape/triangle"))
			.withColorTargetState(ColorTargetState.DEFAULT)
			.withDepthStencilState(new DepthStencilState(CompareOp.LESS_THAN_OR_EQUAL, true))
			.withPrimitiveTopology(PrimitiveTopology.TRIANGLES)
			.withVertexBinding(0, DefaultVertexFormat.POSITION_COLOR)
			.build());
	public static final RenderPipeline FLAG_SHAPE_CIRCLE_PRECOMPILED_PIPELINE =
			RenderPipeline.builder(RenderPipelines.GLOBALS_SNIPPET)
					.withBindGroupLayout(BindGroupLayouts.PROJECTION)
					.withBindGroupLayout(BindGroupLayouts.DYNAMIC_TRANSFORMS)
					.withLocation(id("flag_shape/circle"))
					.withVertexShader(id("core/flag_shape_circle"))
					.withFragmentShader(id("core/flag_shape_circle"))
					.withColorTargetState(ColorTargetState.DEFAULT)
					.withDepthStencilState(new DepthStencilState(CompareOp.GREATER_THAN_OR_EQUAL, true))
					.withPrimitiveTopology(PrimitiveTopology.QUADS)
					.withVertexBinding(0, DefaultVertexFormat.POSITION_COLOR_TEX_LIGHTMAP)
					.build();
	public static final GuiPipeline FLAG_SHAPE_CIRCLE_PIPELINE = GuiPipeline.of(() -> FLAG_SHAPE_CIRCLE_PRECOMPILED_PIPELINE);

	public static Identifier id(String path) {
		return Identifier.fromNamespaceAndPath(NAMESPACE, path);
	}

	public static void init(Platform platform) {
		platform.registerReloader(new PrideLoader());
	}
}

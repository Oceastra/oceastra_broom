package com.oceastra.oceastra_broom;

import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.client.event.RegisterShadersEvent;

import java.io.IOException;

public class ModShaders {
    public static ShaderInstance magicTrailShader;

    public static void registerShaders(RegisterShadersEvent event) throws IOException {
        event.registerShader(
                new ShaderInstance(
                        event.getResourceProvider(),
                        ResourceLocation.fromNamespaceAndPath(ModMain.MODID, "magic_trail"),
                        DefaultVertexFormat.POSITION_TEX_COLOR
                ),
                shader -> magicTrailShader = shader
        );
    }
}
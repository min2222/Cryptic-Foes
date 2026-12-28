package com.min01.crypticfoes.api.util;

import org.joml.Matrix4f;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;

import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.texture.OverlayTexture;

public class ClientUtil
{
	private static final Matrix4f INVERSE_MAT = new Matrix4f();
    
	//shader stuff;
	public static Matrix4f getInverseTransformMatrix(Matrix4f modelView)
    {
		return INVERSE_MAT.identity().mul(RenderSystem.getProjectionMatrix()).mul(modelView).invert();
    }
    
	//flat quad;
    public static void drawQuad(PoseStack stack, VertexConsumer consumer, float xSize, float ySize, float red, float green, float blue, float alpha, int light) 
    {
        float minU = 0;
        float minV = 0;
        float maxU = 1;
        float maxV = 1;
        PoseStack.Pose pose = stack.last();
        consumer.addVertex(pose, xSize, ySize, 0).setColor(red, green, blue, alpha).setUv(minU, minV).setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(pose, 0.0F, 1.0F, 0.0F);
        consumer.addVertex(pose, xSize, -ySize, 0).setColor(red, green, blue, alpha).setUv(minU, maxV).setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(pose, 0.0F, 1.0F, 0.0F);
        consumer.addVertex(pose, -xSize, -ySize, 0).setColor(red, green, blue, alpha).setUv(maxU, maxV).setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(pose, 0.0F, 1.0F, 0.0F);
        consumer.addVertex(pose, -xSize, ySize, 0).setColor(red, green, blue, alpha).setUv(maxU, minV).setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(pose, 0.0F, 1.0F, 0.0F);
    }
    
	public static void animateHead(ModelPart head, float netHeadYaw, float headPitch)
	{
		head.yRot += Math.toRadians(netHeadYaw);
		head.xRot += Math.toRadians(headPitch);
	}
}

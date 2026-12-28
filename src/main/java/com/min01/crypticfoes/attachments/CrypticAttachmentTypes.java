package com.min01.crypticfoes.attachments;

import java.util.function.Supplier;

import com.min01.crypticfoes.CrypticFoes;

import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

public class CrypticAttachmentTypes
{
	public static final DeferredRegister<AttachmentType<?>> ATTACHMENT_TYPES = DeferredRegister.create(NeoForgeRegistries.ATTACHMENT_TYPES, CrypticFoes.MOD_ID);

	public static final Supplier<AttachmentType<SilencingBlendHandler>> SILENCING_BLEND = ATTACHMENT_TYPES.register("silencing_blend", () -> AttachmentType.serializable(() -> new SilencingBlendHandler()).build());
}

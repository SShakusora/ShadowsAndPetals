package com.sshakusora.shadowsandpetals.init;

import com.sshakusora.registration.RegistryHub;
import com.sshakusora.shadowsandpetals.ShadowsAndPetals;
import com.sshakusora.shadowsandpetals.common.gameplay.excavation.SandExcavationCooldownData;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.registries.DeferredHolder;

public final class ModAttachments {
    private static final RegistryHub REGISTRIES = ShadowsAndPetals.getRegistries();

    public static final DeferredHolder<AttachmentType<?>, AttachmentType<SandExcavationCooldownData>>
            SAND_EXCAVATION_COOLDOWNS = REGISTRIES.attachments().register(
            "sand_excavation_cooldowns",
            () -> AttachmentType.builder(SandExcavationCooldownData::new)
                    .serialize(SandExcavationCooldownData.CODEC.codec(), data -> !data.isEmpty())
                    .build()
    );

    private ModAttachments() {
    }

    public static void init() {
    }
}

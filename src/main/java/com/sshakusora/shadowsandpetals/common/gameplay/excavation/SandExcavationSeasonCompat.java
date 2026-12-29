package com.sshakusora.shadowsandpetals.common.gameplay.excavation;

import com.mojang.logging.LogUtils;
import net.minecraft.server.level.ServerLevel;
import net.neoforged.fml.ModList;
import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;

public final class SandExcavationSeasonCompat {
    private static final String SERENE_SEASONS_MOD_ID = "sereneseasons";
    private static final String SERENE_SEASONS_MODIFIER_CLASS =
            "com.sshakusora.shadowsandpetals.compat.sereneseasons.SereneSeasonsSeasonModifier";
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final SandExcavationSeasonModifier NO_OP = (level, currentChance) -> currentChance;
    private static volatile @Nullable SandExcavationSeasonModifier loadedModifier;

    private SandExcavationSeasonCompat() {
    }

    public static float modifySeafoodChance(ServerLevel level, float currentChance) {
        if (!ModList.get().isLoaded(SERENE_SEASONS_MOD_ID)) {
            return currentChance;
        }

        SandExcavationSeasonModifier modifier = loadedModifier;
        if (modifier == null) {
            modifier = createModifier();
            loadedModifier = modifier;
        }
        return modifier.modifySeafoodChance(level, currentChance);
    }

    private static SandExcavationSeasonModifier createModifier() {
        try {
            Class<?> modifierClass = Class.forName(
                    SERENE_SEASONS_MODIFIER_CLASS,
                    true,
                    SandExcavationSeasonCompat.class.getClassLoader()
            );
            return (SandExcavationSeasonModifier) modifierClass
                    .getDeclaredConstructor()
                    .newInstance();
        } catch (ReflectiveOperationException | LinkageError exception) {
            LOGGER.warn(
                    "Unable to initialize the optional Serene Seasons Sand Excavation integration; "
                            + "seasonal adjustments are disabled.",
                    exception
            );
            return NO_OP;
        }
    }
}

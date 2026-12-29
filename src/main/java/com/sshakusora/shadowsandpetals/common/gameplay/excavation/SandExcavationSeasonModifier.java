package com.sshakusora.shadowsandpetals.common.gameplay.excavation;

import net.minecraft.server.level.ServerLevel;

@FunctionalInterface
public interface SandExcavationSeasonModifier {
    float modifySeafoodChance(ServerLevel level, float currentChance);
}

package com.sshakusora.shadowsandpetals.common.datamap;

import net.minecraft.util.StringRepresentable;

public enum SandExcavationDropCategory implements StringRepresentable {
    SEAFOOD("seafood"),
    TRASH("trash");

    public static final StringRepresentable.EnumCodec<SandExcavationDropCategory> CODEC =
            StringRepresentable.fromEnum(SandExcavationDropCategory::values);

    private final String serializedName;

    SandExcavationDropCategory(String serializedName) {
        this.serializedName = serializedName;
    }

    @Override
    public String getSerializedName() {
        return serializedName;
    }
}

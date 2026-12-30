package net.winepicfin.extrabiomes.gametest.shared;

import net.minecraft.gametest.framework.GameTestHelper;

public final class GameTestAssertions {
    private GameTestAssertions() {
    }

    public static void assertTrue(GameTestHelper helper, boolean condition, String failureMessage) {
        if (!condition) {
            helper.fail(failureMessage);
        }
    }
}

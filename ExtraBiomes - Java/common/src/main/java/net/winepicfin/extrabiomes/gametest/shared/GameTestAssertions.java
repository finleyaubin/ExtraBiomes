package net.winepicfin.extrabiomes.gametest.shared;

import net.minecraft.gametest.framework.GameTestHelper;

final class GameTestAssertions {
    private GameTestAssertions() {
    }

    static void assertTrue(GameTestHelper helper, boolean condition, String failureMessage) {
        if (!condition) {
            helper.fail(failureMessage);
        }
    }
}

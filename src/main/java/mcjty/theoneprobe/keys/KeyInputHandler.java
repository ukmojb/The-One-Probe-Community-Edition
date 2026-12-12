package mcjty.theoneprobe.keys;

import mcjty.theoneprobe.config.Config;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.InputEvent;

public class KeyInputHandler {

    @SubscribeEvent
    public void onKeyInput(InputEvent.KeyInputEvent event) {
        if (KeyBindings.toggleLiquids.isPressed()) {
            Config.setLiquids(!Config.showsLiquids());
        } else if (KeyBindings.toggleVisible.isPressed()) {
            if (!Config.requiresVisibilityKey()) {
                Config.setVisible(!(Config.isJadeTheme() ? Config.jade.displayTooltip : Config.isVisible));
            }
        }
    }
}

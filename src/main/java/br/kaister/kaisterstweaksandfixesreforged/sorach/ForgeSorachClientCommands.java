package br.kaister.kaisterstweaksandfixesreforged.sorach;

import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterClientCommandsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import static net.minecraft.commands.Commands.literal;

@Mod.EventBusSubscriber(modid = "kaisterstweaksandfixesreforged", value = Dist.CLIENT)
public final class ForgeSorachClientCommands {
    private ForgeSorachClientCommands() {}

    @SubscribeEvent
    public static void register(RegisterClientCommandsEvent event) {
        event.getDispatcher().register(literal("sorach")
                .then(literal("translate")
                        .then(literal("toggle").executes(context -> {
                            boolean enabled = SorachTranslationState.toggle();
                            Minecraft.getInstance().gui.getChat().addMessage(Component.literal(
                                    "Sorach translation " + (enabled ? "enabled" : "disabled") + "."
                            ));
                            return 1;
                        }))));
    }
}

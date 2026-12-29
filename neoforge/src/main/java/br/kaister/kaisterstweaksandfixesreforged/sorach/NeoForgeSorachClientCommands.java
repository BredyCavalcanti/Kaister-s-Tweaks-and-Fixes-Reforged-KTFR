package br.kaister.kaisterstweaksandfixesreforged.sorach;

import br.kaister.kaisterstweaksandfixesreforged.sorach.SorachTranslationState;
import net.minecraft.network.chat.Component;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.neoforge.client.event.RegisterClientCommandsEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.bus.api.SubscribeEvent;

import static net.minecraft.commands.Commands.literal;

@EventBusSubscriber(modid = "kaisterstweaksandfixesreforged", value = Dist.CLIENT)
public final class NeoForgeSorachClientCommands {
    private NeoForgeSorachClientCommands() {}

    @SubscribeEvent
    public static void register(RegisterClientCommandsEvent event) {
        event.getDispatcher().register(literal("sorach")
                .then(literal("translate")
                        .then(literal("toggle").executes(context -> {
                            boolean enabled = SorachTranslationState.toggle();
                            context.getSource().sendSuccess(
                                    () -> Component.literal("Sorach translation " + (enabled ? "enabled" : "disabled") + "."),
                                    false
                            );
                            return 1;
                        }))));
    }
}

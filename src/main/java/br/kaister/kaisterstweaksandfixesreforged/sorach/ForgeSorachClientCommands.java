package br.kaister.kaisterstweaksandfixesreforged.sorach;

import com.mojang.brigadier.CommandDispatcher;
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
        CommandDispatcher<?> dispatcher = event.getDispatcher();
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

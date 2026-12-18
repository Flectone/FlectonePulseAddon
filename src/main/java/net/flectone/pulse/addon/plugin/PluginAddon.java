package net.flectone.pulse.addon.plugin;

import net.flectone.pulse.AddonInitializer;
import net.flectone.pulse.FlectonePulse;
import net.flectone.pulse.annotation.Addon;
import net.flectone.pulse.annotation.Pulse;
import net.flectone.pulse.config.AddonConfig;
import net.flectone.pulse.constant.AddonFileTarget;
import net.flectone.pulse.library.adventure.text.Component;
import net.flectone.pulse.library.adventure.text.minimessage.tag.Tag;
import net.flectone.pulse.library.adventure.text.minimessage.tag.resolver.TagResolver;
import net.flectone.pulse.listener.PulseListener;
import net.flectone.pulse.model.event.Event;
import net.flectone.pulse.model.event.message.MessageFormattingEvent;
import net.flectone.pulse.model.event.message.context.MessageContext;
import net.flectone.pulse.pipeline.MessagePipeline;
import net.flectone.pulse.platform.registry.AddonConfigRegistry;
import net.flectone.pulse.platform.registry.ListenerRegistry;

@Addon(
        id = "example_plugin",
        name = "ExamplePlugin",
        version = "1.0.0",
        authors = {"TheFaser"}
)
public class PluginAddon implements AddonInitializer, PulseListener {

    private final ExamplePlugin plugin;
    private AddonConfig<PluginConfig> config;
    private MessagePipeline pipeline;

    public PluginAddon(ExamplePlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public void onLoad(FlectonePulse flectonePulse) {
        config = flectonePulse.get(AddonConfigRegistry.class).register(
                AddonFileTarget.MESSAGE,
                "example_plugin",
                PluginConfig.class,
                new PluginConfig(true, "<fcolor:2>[Example]</fcolor:2>")
        );
    }

    @Override
    public void onEnable(FlectonePulse flectonePulse) {
        if (!config.get().enable()) return;

        pipeline = flectonePulse.get(MessagePipeline.class);
        flectonePulse.get(ListenerRegistry.class).register(this);

        plugin.getLogger().info("ExamplePlugin addon enabled");
    }

    @Pulse
    public Event onFormatting(MessageFormattingEvent event) {
        MessageContext context = event.context();
        if (!context.hasTag("example")) return event;

        TagResolver resolver = pipeline.resolver("example", (queue, ctx) -> {
            Component rendered = pipeline.build(MessageContext.builder()
                    .sender(context.sender())
                    .receiver(context.receiver())
                    .message(config.get().tag())
                    .build()
            );
            return Tag.selfClosingInserting(rendered);
        });

        return event.withContext(context.addTagResolver(resolver));
    }

}

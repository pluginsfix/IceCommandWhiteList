package pluginsfix.icecommandwhitelist;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.TextDecoration;
import org.junit.jupiter.api.Test;
import pluginsfix.icecommandwhitelist.config.MessageService;
import pluginsfix.icecommandwhitelist.config.WhitelistConfig;

import static org.assertj.core.api.Assertions.assertThat;

class WhitelistFilterTest {

    @Test
    void extractsCommandLabelWithoutSlashOrArgs() {
        assertThat(WhitelistConfig.extractLabel("/Spawn arg1")).isEqualTo("spawn");
        assertThat(WhitelistConfig.extractLabel("/bukkit:pl")).isEqualTo("bukkit:pl");
        assertThat(WhitelistConfig.normalizeCommand("/Fly")).isEqualTo("fly");
    }

    @Test
    void formatsHexWithoutItalic() {
        Component component = MessageService.format("&#00BDFF&lICEWORLD &8| &fНеизвестная команда.");
        assertThat(component.decoration(TextDecoration.ITALIC)).isEqualTo(TextDecoration.State.FALSE);
    }
}

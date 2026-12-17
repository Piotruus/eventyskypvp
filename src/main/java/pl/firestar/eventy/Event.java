package pl.firestar.eventy;

import net.kyori.adventure.text.Component;

import java.util.List;

public record Event(String id, String name, String c1, String c2, List<String> commands) {

    /** Nazwa eventu: ᴍᴀłe ᴋᴀᴘɪᴛᴀʟᴋɪ + gradient + pogrubienie. */
    public Component display() {
        return Fmt.gradient(name, c1, c2);
    }
}

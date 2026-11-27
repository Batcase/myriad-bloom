package com.myriadbloom.client.dialogue;

import com.google.gson.JsonObject;
import java.util.ArrayList;
import java.util.List;

/** 一份完整对话：说话人 + 若干条对话。 */
public record Dialogue(String speakerZh, String speakerEn, List<DialogueLine> lines) {

    public static Dialogue fromJson(JsonObject json) {
        var speaker = json.getAsJsonObject("speaker");
        List<DialogueLine> lines = new ArrayList<>();
        for (var element : json.getAsJsonArray("lines")) {
            lines.add(DialogueLine.fromJson(element.getAsJsonObject()));
        }
        return new Dialogue(
                speaker.has("zh") ? speaker.get("zh").getAsString() : "",
                speaker.has("en") ? speaker.get("en").getAsString() : "",
                List.copyOf(lines));
    }
}

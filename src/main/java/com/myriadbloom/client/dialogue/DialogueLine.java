package com.myriadbloom.client.dialogue;

import com.google.gson.JsonObject;
import java.util.List;

/** 一条对话：一段文本 + 若干选项。 */
public record DialogueLine(String textZh, String textEn, List<DialogueOption> options) {

    /** 一个选项：文本 + 跳转到的节点下标（-1 表示结束对话）。 */
    public record DialogueOption(String textZh, String textEn, int next) {
    }

    public static DialogueLine fromJson(JsonObject json) {
        var text = json.getAsJsonObject("text");
        var options = new java.util.ArrayList<DialogueOption>();
        if (json.has("options")) {
            for (var element : json.getAsJsonArray("options")) {
                var option = element.getAsJsonObject();
                var optionText = option.getAsJsonObject("text");
                options.add(new DialogueOption(
                        optionText.has("zh") ? optionText.get("zh").getAsString() : "",
                        optionText.has("en") ? optionText.get("en").getAsString() : "",
                        option.has("next") ? option.get("next").getAsInt() : -1));
            }
        }
        return new DialogueLine(
                text.has("zh") ? text.get("zh").getAsString() : "",
                text.has("en") ? text.get("en").getAsString() : "",
                List.copyOf(options));
    }
}

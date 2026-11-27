package com.myriadbloom.client.dialogue;

import com.google.gson.JsonParser;
import com.myriadbloom.MyriadBloom;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimplePreparableReloadListener;
import net.minecraft.util.profiling.ProfilerFiller;

/**
 * 读取 {@code assets/myriadbloom/dialogue/*.json} 里的对话文本。
 *
 * <p>文件名就是对话 ID，例如 {@code maiden_intro.json} 对应 {@code maiden_intro}。</p>
 */
public final class DialogueManager extends SimplePreparableReloadListener<Map<String, Dialogue>> {
    public static final String DIRECTORY = "dialogue";
    private static Map<String, Dialogue> dialogues = Map.of();

    public static Dialogue get(String id) {
        return dialogues.get(id);
    }

    public static Map<String, Dialogue> all() {
        return dialogues;
    }

    @Override
    protected Map<String, Dialogue> prepare(ResourceManager manager, ProfilerFiller profiler) {
        Map<String, Dialogue> found = new HashMap<>();
        var resources = manager.listResources(DIRECTORY,
                path -> path.getNamespace().equals(MyriadBloom.MODID) && path.getPath().endsWith(".json"));
        for (Map.Entry<ResourceLocation, Resource> entry : resources.entrySet()) {
            ResourceLocation location = entry.getKey();
            String path = location.getPath();
            String id = path.substring(DIRECTORY.length() + 1, path.length() - ".json".length());
            try (var reader = entry.getValue().openAsReader()) {
                var json = JsonParser.parseReader(reader).getAsJsonObject();
                found.put(id, Dialogue.fromJson(json));
            } catch (Exception exception) {
                MyriadBloom.LOGGER.error("Failed to read dialogue {}", location, exception);
            }
        }
        MyriadBloom.LOGGER.info("Loaded {} dialogue files", found.size());
        return found;
    }

    @Override
    protected void apply(Map<String, Dialogue> prepared, ResourceManager manager, ProfilerFiller profiler) {
        dialogues = Map.copyOf(prepared);
    }
}

package com.myriadbloom.client.dialogue;

import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.entity.Entity;
import org.lwjgl.glfw.GLFW;

/**
 * Galgame 风格的对话框。
 *
 * <p>进入时把镜头锁到对话对象身上、冻结玩家移动；A/D 切换选项，F 确认。</p>
 */
public class DialogueScreen extends Screen {
    private static final int BOX_MARGIN = 24;
    private static final int BOX_HEIGHT = 96;
    private static final int OPTION_HEIGHT = 12;

    private final Dialogue dialogue;
    private final Entity cameraTarget;
    private final Entity previousCamera;

    private int lineIndex;
    private int selected;

    public DialogueScreen(Dialogue dialogue, Entity cameraTarget) {
        super(Component.literal(dialogue.speakerZh()));
        this.dialogue = dialogue;
        this.cameraTarget = cameraTarget;
        Minecraft minecraft = Minecraft.getInstance();
        this.previousCamera = minecraft.getCameraEntity();
        if (cameraTarget != null) {
            minecraft.setCameraEntity(cameraTarget);
        }
    }

    private boolean chinese() {
        return Minecraft.getInstance().options.languageCode.startsWith("zh");
    }

    private DialogueLine line() {
        return this.dialogue.lines().get(this.lineIndex);
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        // 底部对话框
        int width = this.width - BOX_MARGIN * 2;
        int top = this.height - BOX_HEIGHT - 16;
        graphics.fill(BOX_MARGIN - 2, top - 2, BOX_MARGIN + width + 2, top + BOX_HEIGHT + 2, 0xF0101010);
        graphics.fill(BOX_MARGIN, top, BOX_MARGIN + width, top + BOX_HEIGHT, 0xE0202030);

        DialogueLine line = line();
        String speaker = chinese() ? this.dialogue.speakerZh() : this.dialogue.speakerEn();
        graphics.drawString(this.font, speaker, BOX_MARGIN + 8, top + 8, 0xFFFFD24A, false);

        String body = chinese() ? line.textZh() : line.textEn();
        List<FormattedCharSequence> wrapped = this.font.split(Component.literal(body), width - 16);
        int y = top + 24;
        for (FormattedCharSequence sequence : wrapped) {
            graphics.drawString(this.font, sequence, BOX_MARGIN + 8, y, 0xFFEEEEEE, false);
            y += 10;
        }

        // 选项
        List<DialogueLine.DialogueOption> options = line.options();
        if (!options.isEmpty()) {
            int optionsTop = top + BOX_HEIGHT - 18 - options.size() * OPTION_HEIGHT;
            for (int i = 0; i < options.size(); i++) {
                var option = options.get(i);
                String text = chinese() ? option.textZh() : option.textEn();
                boolean chosen = i == this.selected;
                int colour = chosen ? 0xFFFFE066 : 0xFFAAAAAA;
                String marker = chosen ? "▶ " : "   ";
                graphics.drawString(this.font, marker + text, BOX_MARGIN + 14,
                        optionsTop + i * OPTION_HEIGHT, colour, false);
            }
        } else {
            graphics.drawString(this.font,
                    chinese() ? "[F] 继续" : "[F] Continue",
                    BOX_MARGIN + width - 60, top + BOX_HEIGHT - 16, 0xFFAAAAAA, false);
        }
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        List<DialogueLine.DialogueOption> options = line().options();
        switch (keyCode) {
            case GLFW.GLFW_KEY_A -> {
                if (!options.isEmpty()) {
                    this.selected = (this.selected - 1 + options.size()) % options.size();
                }
                return true;
            }
            case GLFW.GLFW_KEY_D -> {
                if (!options.isEmpty()) {
                    this.selected = (this.selected + 1) % options.size();
                }
                return true;
            }
            case GLFW.GLFW_KEY_F -> {
                this.confirm();
                return true;
            }
            case GLFW.GLFW_KEY_ESCAPE -> {
                this.onClose();
                return true;
            }
            default -> {
                // 对话期间屏蔽其它按键（移动、背包、丢弃等）
                return true;
            }
        }
    }

    private void confirm() {
        List<DialogueLine.DialogueOption> options = line().options();
        int next;
        if (options.isEmpty()) {
            next = this.lineIndex + 1;
        } else {
            next = options.get(this.selected).next();
        }
        if (next < 0 || next >= this.dialogue.lines().size()) {
            this.onClose();
            return;
        }
        this.lineIndex = next;
        this.selected = 0;
    }

    @Override
    public void onClose() {
        Minecraft minecraft = Minecraft.getInstance();
        if (this.previousCamera != null) {
            minecraft.setCameraEntity(this.previousCamera);
        }
        super.onClose();
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}

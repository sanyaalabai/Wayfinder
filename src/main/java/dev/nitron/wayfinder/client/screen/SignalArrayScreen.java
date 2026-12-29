package dev.nitron.wayfinder.client.screen;

import dev.nitron.wayfinder.Wayfinder;
import dev.nitron.wayfinder.block_entity.SignalArrayBlockEntity;
import dev.nitron.wayfinder.client.screen.widgets.TextFieldWidgetColorable;
import dev.nitron.wayfinder.client.screen.widgets.TransparentButtonWidget;
import dev.nitron.wayfinder.networking.c2s.SignalArrayC2SPayload;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextWidget;
import net.minecraft.screen.ScreenTexts;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.Vec3i;

public class SignalArrayScreen extends Screen {
    private final SignalArrayBlockEntity blockEntity;

    private TextFieldWidgetColorable nameWidget;
    private TextFieldWidgetColorable redWidget;
    private TextFieldWidgetColorable greenWidget;
    private TextFieldWidgetColorable blueWidget;
    private TransparentButtonWidget cycleMusicStateBtn;
    private TransparentButtonWidget cycleFreqStateBtn;
    private TextWidget typeField;
    private TextWidget freqField;

    public SignalArrayScreen(SignalArrayBlockEntity entity) {
        this(Text.translatable("block.wayfinder.signal_array"), entity);
        if (blockEntity.frequency<3) blockEntity.frequency=3;
        if (blockEntity.frequency>12) blockEntity.frequency=12;
    }

    public SignalArrayScreen(Text title, SignalArrayBlockEntity entity) {
        super(title);
        this.blockEntity = entity;
        if (blockEntity.frequency<3) blockEntity.frequency=3;
        if (blockEntity.frequency>12) blockEntity.frequency=12;
    }

    @Override
    public void renderBackground(DrawContext context, int mouseX, int mouseY, float delta) {
        super.renderBackground(context, mouseX, mouseY, delta);
        context.drawText(
                client.textRenderer,
                this.title,
                context.getScaledWindowWidth() / 2 - (client.textRenderer.getWidth(this.title) / 2),
                context.getScaledWindowHeight() / 2 - 50,
                0xFFf4e063,
                true
        );
        context.drawTexture(
                Identifier.of(Wayfinder.MOD_ID, "textures/gui/signal_array.png"),
                context.getScaledWindowWidth() / 2 - (184 / 2),
                context.getScaledWindowHeight() / 2 - ((65) / 2) - 78,
                0,
                0,
                184,
                150,
                256,
                256
        );
    }

    @Override
    protected void init() {
        super.init();
        int x = this.client.getWindow().getScaledWidth() / 2;
        int y = this.client.getWindow().getScaledHeight() / 2;

        this.addDrawableChild(ButtonWidget.builder(ScreenTexts.DONE, (button) -> this.finishEditing()).dimensions(x - 50, y + 40, 100, 20).build());

        this.cycleMusicStateBtn = TransparentButtonWidget.transparentBuilder(ScreenTexts.SPACE, (button) -> {
            if (Screen.hasControlDown()) cycleBackType(); else cycleType();
        }).dimensions(x - 65, y - 14, 43, 20).build();
        this.addDrawableChild(cycleMusicStateBtn);

        this.cycleFreqStateBtn = TransparentButtonWidget.transparentBuilder(ScreenTexts.SPACE, (button) -> {
            if (Screen.hasControlDown()) cycleBackFreq(); else cycleFreq();
        }).dimensions(x - 65, y + 4, 43, 20).build();
        this.addDrawableChild(cycleFreqStateBtn);

        typeField = new TextWidget(x - 65, y - 14, 20, 20, Text.literal(String.valueOf(blockEntity.type)).withColor(0xf4e063), client.textRenderer);
        this.addDrawableChild(typeField);

        freqField = new TextWidget(x - 65, y + 4, 20, 20, Text.literal(String.valueOf(blockEntity.frequency)).withColor(0xf4e063), client.textRenderer);
        this.addDrawableChild(freqField);

        x += 2;
        y += 5;

        this.nameWidget = new TextFieldWidgetColorable(client.textRenderer, x - 23, y - 14, 100, 17, Text.literal("Signal"), 0xFFf4e063);
        this.nameWidget.setDrawsBackground(false);
        this.nameWidget.setMaxLength(15);
        this.nameWidget.setText(this.blockEntity.name);
        this.addDrawableChild(this.nameWidget);

        this.redWidget = new TextFieldWidgetColorable(client.textRenderer, x - 23, y + 4, 26, 17, Text.literal("Signal"), 0xFFf4e063);
        this.redWidget.setDrawsBackground(false);
        this.redWidget.setMaxLength(3);
        this.redWidget.setText(String.valueOf(this.blockEntity.color.getX()));

        this.addDrawableChild(this.redWidget);

        this.greenWidget = new TextFieldWidgetColorable(client.textRenderer, x - 23 + 37, y + 4, 26, 17, Text.literal("Signal"), 0xFFf4e063);
        this.greenWidget.setDrawsBackground(false);
        this.greenWidget.setMaxLength(3);
        this.greenWidget.setText(String.valueOf(this.blockEntity.color.getY()));
        this.addDrawableChild(this.greenWidget);

        this.blueWidget = new TextFieldWidgetColorable(client.textRenderer, x - 23 + 37 + 37, y + 4, 26, 17, Text.literal("Signal"), 0xFFf4e063);
        this.blueWidget.setDrawsBackground(false);
        this.blueWidget.setMaxLength(3);
        this.blueWidget.setText(String.valueOf(this.blockEntity.color.getZ()));
        this.addDrawableChild(this.blueWidget);

    }

    private void cycleFreq() {
        int value = Integer.parseInt(this.freqField.getMessage().getString());
        value++;
        if (value > 12){
            value = 3;
        }
        this.freqField.setMessage(Text.literal(String.valueOf(value)).withColor(0xf4e063));
    }
    private void cycleBackFreq() {
        int value = Integer.parseInt(this.freqField.getMessage().getString());
        value--;
        if (value < 3){
            value = 12;
        }
        this.freqField.setMessage(Text.literal(String.valueOf(value)).withColor(0xf4e063));
    }

    private void cycleType() {
        int value = Integer.parseInt(this.typeField.getMessage().getString());
        value++;
        if (value > 6){
            value = 0;
        }
        this.typeField.setMessage(Text.literal(String.valueOf(value)).withColor(0xf4e063));
    }

    private void cycleBackType() {
        int value = Integer.parseInt(this.typeField.getMessage().getString());
        value--;
        if (value < 0){
            value = 6;
        }
        this.typeField.setMessage(Text.literal(String.valueOf(value)).withColor(0xf4e063));
    }

    @Override
    public void removed() {
        int value = Integer.parseInt(this.typeField.getMessage().getString());
        int fr=Integer.parseInt(this.freqField.getMessage().getString());
        Vec3i intFromValues = new Vec3i(
                parseIntSafe(this.redWidget.getText(), 255),
                parseIntSafe(this.greenWidget.getText(), 255),
                parseIntSafe(this.blueWidget.getText(), 255)
        );
        SignalArrayC2SPayload.send(this.nameWidget.getText(), intFromValues, this.blockEntity.getPos(), value, fr);
        super.removed();
    }

    private void finishEditing() {
        int value = Integer.parseInt(this.typeField.getMessage().getString());
        int fr=Integer.parseInt(this.freqField.getMessage().getString());
        Vec3i intFromValues = new Vec3i(
                parseIntSafe(this.redWidget.getText(), 255),
                parseIntSafe(this.greenWidget.getText(), 255),
                parseIntSafe(this.blueWidget.getText(), 255)
        );
        SignalArrayC2SPayload.send(this.nameWidget.getText(), intFromValues, this.blockEntity.getPos(), value, fr);
        this.client.setScreen(null);
    }

    private int parseIntSafe(String text, int fallback){
        try {
            return Math.clamp(Integer.parseInt(text), 0, 255);
        } catch (NumberFormatException e){
            return fallback;
        }
    }
}

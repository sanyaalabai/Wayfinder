package dev.nitron.wayfinder.client.render;

import dev.nitron.wayfinder.Wayfinder;
import foundry.veil.api.client.render.VeilRenderSystem;
import foundry.veil.api.client.render.post.PostPipeline;
import foundry.veil.api.client.render.post.PostProcessingManager;
import foundry.veil.api.client.render.shader.program.ShaderProgram;
import foundry.veil.api.client.render.shader.uniform.ShaderUniform;
import net.minecraft.util.Identifier;
import org.joml.Vector3f;

public class ShaderController {
    public static final Identifier LENS_SHADER = Identifier.of(Wayfinder.MOD_ID, "lens");

    public static void enable(Identifier shader) {
        PostProcessingManager postManager = VeilRenderSystem.renderer().getPostProcessingManager();
        PostPipeline pipeline = postManager.getPipeline(shader);

        if (pipeline != null && !postManager.isActive(shader))
            postManager.add(shader);
    }

    public static void disable(Identifier shader) {
        PostProcessingManager postManager = VeilRenderSystem.renderer().getPostProcessingManager();
        if (postManager.isActive(shader))
            postManager.remove(shader);
    }

    public static void setUniform(Identifier shader, String name, Vector3f value) {
        ShaderProgram prog = VeilRenderSystem.renderer().getShaderManager().getShader(shader);
        if (prog == null) return;
        ShaderUniform uniform = prog.getUniform(name);
        if (uniform == null) return;
        uniform.setVector(value);
    }

    public static void setUniform(Identifier shader, String name, float value) {
        ShaderProgram prog = VeilRenderSystem.renderer().getShaderManager().getShader(shader);
        if (prog == null) return;
        ShaderUniform uniform = prog.getUniform(name);
        if (uniform == null) return;
        uniform.setFloat(value);
    }

    public static void setUniform(Identifier shader, String name, int value) {
        ShaderProgram prog = VeilRenderSystem.renderer().getShaderManager().getShader(shader);
        if (prog == null) return;
        ShaderUniform uniform = prog.getUniform(name);
        if (uniform == null) return;
        uniform.setInt(value);
    }
}

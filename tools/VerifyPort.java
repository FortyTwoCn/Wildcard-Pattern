package org.leodreamer.wildcard_pattern.gui;

import java.nio.charset.StandardCharsets;
import java.util.Objects;
import java.util.zip.ZipFile;
import org.leodreamer.wildcard_pattern.util.MathUtils;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.tree.*;
import static org.objectweb.asm.Opcodes.GETSTATIC;

/** Offline build checks. No world, game bootstrap or network access is required. */
public final class VerifyPort {
    private static final String PREFIX = "com/gregtechceu/gtceu/api/data/tag/TagPrefix";
    private static final String MATERIALS = "com/gregtechceu/gtceu/common/data/GTMaterials";

    private static void check(boolean ok, String message) {
        if (!ok) throw new AssertionError(message);
    }

    private static void prefix(String stored, String expected) {
        var id = GenericGTTag.prefixId(stored);
        check(Objects.equals(id == null ? null : id.toString(), expected), stored);
    }

    public static void main(String[] args) throws Exception {
        prefix("dust", "gtceu:dust");
        prefix("plateDouble", "gtceu:plate_double");
        prefix("wire_gt_single", "gtceu:wire_gt_single");
        prefix("addon:custom_type", "addon:custom_type");
        prefix("", null);
        prefix("null", null);
        prefix("invalid prefix", null);
        check(MathUtils.saturatedCast(Long.MAX_VALUE) == Integer.MAX_VALUE, "positive overflow");
        check(MathUtils.saturatedCast(Long.MIN_VALUE) == Integer.MIN_VALUE, "negative overflow");
        int classes = 0, holders = 0, registries = 0;
        try (var jar = new ZipFile(args[0])) {
            check(jar.getEntry("META-INF/neoforge.mods.toml") != null, "Missing NeoForge metadata");
            check(jar.getEntry("META-INF/licenses/wildcard_pattern/LICENSE") != null, "Missing MIT license");
            for (var entry : java.util.Collections.list(jar.entries())) {
                if (!entry.getName().endsWith(".class")) continue;
                byte[] bytes = jar.getInputStream(entry).readAllBytes();
                String raw = new String(bytes, StandardCharsets.ISO_8859_1);
                check(!raw.contains("dev/fortytwo/gtl547/PortAPI"), "Unexpected external bridge dependency");
                ClassNode node = new ClassNode();
                new ClassReader(bytes).accept(node, ClassReader.SKIP_DEBUG);
                Class.forName(node.name.replace('/', '.'), false, VerifyPort.class.getClassLoader());
                classes++;
                for (var method : node.methods) {
                    for (var op : method.instructions) {
                        if (op instanceof MethodInsnNode call && call.owner.equals(PREFIX)) {
                            check(!call.name.equals("values") && !call.name.equals("get"), "Obsolete TagPrefix call");
                        }
                        if (!(op instanceof FieldInsnNode field) || op.getOpcode() != GETSTATIC) continue;
                        if (field.owner.equals(PREFIX) || field.owner.equals(MATERIALS)) {
                            String kind = field.owner.equals(PREFIX) ? "TagPrefixEntry" : "MaterialRegistryEntry";
                            check(field.desc.endsWith("/" + kind + ";"), field.name + " is not a registry entry");
                            holders++;
                        }
                        if (field.owner.endsWith("/GTRegistries") && field.name.equals("TAG_PREFIXES")) registries++;
                    }
                }
            }
        }
        check(classes == 59 && holders == 5 && registries >= 2,
                "Unexpected classes / holders / registry reads: " + classes + "/" + holders + "/" + registries);
        System.out.println("Validated " + classes + " classes, " + holders + " holder reads, "
                + registries + " prefix registry reads, saved prefix names and numeric bounds.");
    }
}

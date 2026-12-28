import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.util.HashMap;
import java.util.HexFormat;
import java.util.Map;
import java.util.TreeMap;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;
import java.util.zip.ZipOutputStream;

import org.objectweb.asm.ClassReader;
import org.objectweb.asm.ClassWriter;
import org.objectweb.asm.Type;
import org.objectweb.asm.tree.*;

import static org.objectweb.asm.Opcodes.*;

/** Reproduce the compatibility artifact used with the GTMThings 5475d72 bridge.
 * The normal Java source build does not need this adapter. */
public final class Rebuild269 {
    private static final String GT = "com/gregtechceu/gtceu/";
    private static final String PREFIX = GT + "api/data/tag/TagPrefix";
    private static final String MATERIALS = GT + "common/data/GTMaterials";
    private static final String ENTRY = "L" + GT + "api/registry/registrate/entry/";
    private static final String BRIDGE = "dev/fortytwo/gtl547/PortAPI";
    private static final String ORIGINAL = "c3b8f8d87d7bcaa52a88af27a0797997ccb9ce3019a8f9f850e880276c01202d";
    private static final String PAYLOAD = "1144c66e4a1e60aa590e86ada206ecaca465f34f0d6b0921401b9064b398d3c3";
    private static final Map<String, String> FIELDS = Map.of(
            PREFIX + ".dust", ENTRY + "TagPrefixEntry;",
            PREFIX + ".plate", ENTRY + "TagPrefixEntry;",
            MATERIALS + ".Aluminium", ENTRY + "MaterialRegistryEntry;",
            MATERIALS + ".Polyethylene", ENTRY + "MaterialRegistryEntry;");
    private int edits;

    // Keep resolution lazy. The GTCEu registries are not bound during class loading.
    private static MethodNode accessor(FieldInsnNode field, String name, String descriptor) {
        var method = new MethodNode(ACC_PRIVATE | ACC_STATIC | ACC_SYNTHETIC, name, "()" + field.desc, null, null);
        method.visitFieldInsn(GETSTATIC, field.owner, field.name, descriptor);
        method.visitMethodInsn(INVOKEINTERFACE, "net/minecraft/core/Holder", "value", "()Ljava/lang/Object;", true);
        method.visitTypeInsn(CHECKCAST, Type.getType(field.desc).getInternalName());
        method.visitInsn(ARETURN);
        return method;
    }

    private byte[] adapt(byte[] bytes) {
        var node = new ClassNode();
        new ClassReader(bytes).accept(node, ClassReader.EXPAND_FRAMES);
        var accessors = new HashMap<String, MethodNode>();
        for (var method : node.methods) {
            for (var op : method.instructions.toArray()) {
                if (op instanceof FieldInsnNode field && op.getOpcode() == GETSTATIC) {
                    String desc = FIELDS.get(field.owner + "." + field.name);
                    if (desc == null || desc.equals(field.desc)) continue;
                    String name = "gtl547$" + field.owner.substring(field.owner.lastIndexOf('/') + 1) + "$" + field.name;
                    var target = accessors.computeIfAbsent(name, key -> accessor(field, key, desc));
                    method.instructions.set(op, new MethodInsnNode(INVOKESTATIC, node.name, name, target.desc, false));
                    edits++;
                } else if (op instanceof MethodInsnNode call && op.getOpcode() == INVOKESTATIC
                        && call.owner.equals(PREFIX) && (call.name.equals("get") || call.name.equals("values"))) {
                    call.owner = BRIDGE;
                    call.name = "prefix" + call.name;
                    edits++;
                }
            }
        }
        node.methods.addAll(accessors.values());
        var writer = new ClassWriter(ClassWriter.COMPUTE_MAXS);
        node.accept(writer);
        return writer.toByteArray();
    }

    public static void main(String[] args) throws Exception {
        Path input = Path.of(args[0]);
        Path output = Path.of(args[1]);
        var sha = MessageDigest.getInstance("SHA-256");
        if (!HexFormat.of().formatHex(sha.digest(Files.readAllBytes(input))).equals(ORIGINAL)) {
            throw new IOException("Expected the unmodified NeoForge 0.1.2-gtl.1 input");
        }
        if (input.toRealPath().equals(output.toAbsolutePath().normalize())) throw new IOException("Use another output file");
        var adapter = new Rebuild269();
        var entries = new TreeMap<String, byte[]>();
        try (var zip = new ZipFile(input.toFile())) {
            for (var entry : java.util.Collections.list(zip.entries())) {
                if (entry.isDirectory()) continue;
                var data = zip.getInputStream(entry).readAllBytes();
                var name = entry.getName();
                entries.put(name, name.endsWith(".class") ? adapter.adapt(data) : data);
            }
        }
        var payload = MessageDigest.getInstance("SHA-256");
        entries.forEach((name, bytes) -> {
            payload.update(name.getBytes(java.nio.charset.StandardCharsets.UTF_8));
            payload.update((byte) 0);
            payload.update(sha.digest(bytes));
        });
        String digest = HexFormat.of().formatHex(payload.digest());
        if (adapter.edits != 7 || !digest.equals(PAYLOAD)) {
            throw new IOException("Unexpected payload " + digest + " after " + adapter.edits + " edits");
        }
        Files.createDirectories(output.toAbsolutePath().getParent());
        try (var zip = new ZipOutputStream(Files.newOutputStream(output))) {
            for (var file : entries.entrySet()) {
                var entry = new ZipEntry(file.getKey());
                entry.setTime(0);
                zip.putNextEntry(entry);
                zip.write(file.getValue());
                zip.closeEntry();
            }
        }
        System.out.println("Verified " + entries.size() + " entries, " + adapter.edits + " GTCEu changes");
    }
}

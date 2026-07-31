package com.flowingcode.vaadinversions.service;

import static org.springframework.asm.ClassReader.SKIP_DEBUG;
import static org.springframework.asm.ClassReader.SKIP_FRAMES;
import static org.springframework.asm.Opcodes.ASM9;
import static org.springframework.asm.Opcodes.BIPUSH;
import static org.springframework.asm.Opcodes.ICONST_0;
import static org.springframework.asm.Opcodes.ICONST_5;
import static org.springframework.asm.Opcodes.INVOKESPECIAL;
import static org.springframework.asm.Opcodes.NEW;
import static org.springframework.asm.Opcodes.PUTSTATIC;
import static org.springframework.asm.Opcodes.SIPUSH;
import com.flowingcode.vaadinversions.model.PatchVersion;
import com.flowingcode.vaadinversions.model.SupportedTools;
import com.flowingcode.vaadinversions.model.SupportedVersions;
import com.flowingcode.vaadinversions.model.VersionNumber;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Collectors;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;
import org.apache.commons.io.FileUtils;
import org.apache.commons.io.IOUtils;
import org.json.JSONObject;
import org.json.JSONTokener;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.asm.ClassReader;
import org.springframework.asm.ClassVisitor;
import org.springframework.asm.FieldVisitor;
import org.springframework.asm.MethodVisitor;

public class SupportedToolsService {

  private static final Logger logger = LoggerFactory.getLogger(SupportedToolsService.class);

  private static final String REPOSITORY = "https://repo1.maven.org/maven2/com/vaadin/";

  private static final String ARTIFACT = "flow-server";
  private static final String BUILD_TOOLS_ARTIFACT = "flow-build-tools";
  private static final String URL = REPOSITORY + ARTIFACT + "/";

  private static final String FRONTEND_TOOLS = "com/vaadin/flow/server/frontend/FrontendTools.class";

  /** First version in which {@link #FRONTEND_TOOLS} is part of {@link #BUILD_TOOLS_ARTIFACT}. */
  private static final VersionNumber BUILD_TOOLS_SINCE = new VersionNumber("25.1.0");

  private static InputStream open(String artifact, String version, String suffix)
      throws IOException {
    URL url =
        new URL(REPOSITORY + artifact + "/" + version + "/" + artifact + "-" + version + suffix);
    logger.info("open " + url);
    String userAgent = String.format("java/%s (%s; %s; %s)",
        System.getProperty("java.vm.specification.version"), System.getProperty("java.vm.name"),
        System.getProperty("java.vm.vendor"), System.getProperty("java.vm.version"));

    HttpURLConnection conn = (HttpURLConnection) url.openConnection();
    conn.setRequestMethod("GET");
    conn.addRequestProperty("User-Agent", userAgent);
    return conn.getInputStream();
  }

  /**
   * Returns the artifact that contains {@link #FRONTEND_TOOLS}. Up to 25.0 the class is part of
   * {@link #ARTIFACT}, and since {@link #BUILD_TOOLS_SINCE} the frontend build tooling was moved to
   * {@link #BUILD_TOOLS_ARTIFACT}.
   */
  private static String getArtifact(VersionNumber version) {
    return version.compareTo(BUILD_TOOLS_SINCE) < 0 ? ARTIFACT : BUILD_TOOLS_ARTIFACT;
  }

  private byte[] fetch(VersionNumber v) throws IOException {
    String artifact = getArtifact(v);
    String version = v.toString();

    byte[] data;
    try (InputStream in = open(artifact, version, ".jar")) {
      data = IOUtils.toByteArray(in);
    }

    String digest;
    try (InputStream in = open(artifact, version, ".jar.sha1")) {
      digest = IOUtils.toString(in, "UTF-8");
    }

    DigestUtils.validateDigest(digest, data);

    InputStream is = new ByteArrayInputStream(data);
    try (ZipInputStream zipIn = new ZipInputStream(is)) {
      for (ZipEntry ze; (ze = zipIn.getNextEntry()) != null;) {
        if (ze.getName().equals(FRONTEND_TOOLS)) {
          if (ze.getSize() > 0) {
            return IOUtils.readFully(zipIn, (int) ze.getSize());
          } else {
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            IOUtils.copy(zipIn, baos);
            return baos.toByteArray();
          }
        }
      }
    }

    throw new FileNotFoundException(FRONTEND_TOOLS);
  }

  private static final String MINOR_VERSION = "_MINOR_VERSION";
  private static final String MAJOR_VERSION = "_MAJOR_VERSION";
  private static final String VERSION = "_VERSION";

  private static final String DEFAULT = "DEFAULT_";
  private static final String SUPPORTED = "SUPPORTED_";
  private static final String SHOULD_WORK = "SHOULD_WORK_";

  private static final String NODE = "NODE";
  private static final String NPM = "NPM";
  private static final String PNPM = "PNPM";
  private static final String BUN = "BUN";

  /** Internal name of {@code com.vaadin.flow.internal.FrontendVersion}. */
  private static final String FRONTEND_VERSION = "com/vaadin/flow/internal/FrontendVersion";

  public synchronized static Map<VersionNumber, SupportedTools> getSupportedTools()
      throws IOException {

    logger.info("Update supported tools");

    File file = new File("supportedTools.json");
    Map<VersionNumber, SupportedTools> supportedToolsMap = new TreeMap<>();
    if (file.exists()) {
      String data = FileUtils.readFileToString(file, StandardCharsets.UTF_8);
      ((JSONObject) new JSONTokener(data).nextValue()).toMap().forEach((key, value) -> {
        supportedToolsMap.put(new VersionNumber(key),
            SupportedTools.fromJson(new JSONObject((Map<?, ?>) value)));
      });
    }

    boolean modified = false;
    List<PatchVersion> releases = MavenUtils.parseReleases(MavenUtils.open(URL));
    for (PatchVersion r : releases) {
      var v = r.getVersion();
      if (v.getMajor() >= 4 && !supportedToolsMap.containsKey(v)) {
        modified = true;
        supportedToolsMap.put(v, new SupportedToolsService().getSupportedTools(v));
      }
    }

    if (modified) {
      JSONObject obj = new JSONObject();
      supportedToolsMap.forEach((version, tools) -> {
        obj.put(version.toString(), tools.toJson());
      });

      FileUtils.write(file, obj.toString(2), StandardCharsets.UTF_8);
    }

    return supportedToolsMap;
  }

  private SupportedTools getSupportedTools(VersionNumber version) throws IOException {
    byte[] data = fetch(version);
    SupportedTools[] supportedTools = new SupportedTools[1];
    ClassVisitor cv = new ClassVisitor(ASM9) {

      Map<String, Object> fields = new HashMap<>();

      @Override
      public FieldVisitor visitField(int access, String name, String descriptor, String signature,
          Object value) {
        fields.put(name, value);
        return super.visitField(access, name, descriptor, signature, value);
      }

      @Override
      public MethodVisitor visitMethod(int access, String name, String descriptor,
          String signature, String[] exceptions) {
        MethodVisitor mv = super.visitMethod(access, name, descriptor, signature, exceptions);
        return "<clinit>".equals(name) ? new FrontendVersionTracer(mv) : mv;
      }

      /**
       * Recovers static fields assigned from {@code new FrontendVersion(...)} inside
       * {@code <clinit>}, such as {@code SUPPORTED_BUN_VERSION}. Unlike the primitive/String
       * constants captured by {@link #visitField}, these have no {@code ConstantValue} attribute,
       * so the only way to recover them is to trace the bytecode that constructs them.
       */
      private class FrontendVersionTracer extends MethodVisitor {

        private final List<Object> pendingArgs = new ArrayList<>();
        private String lastConstructedVersion;

        FrontendVersionTracer(MethodVisitor mv) {
          super(ASM9, mv);
        }

        @Override
        public void visitTypeInsn(int opcode, String type) {
          if (opcode == NEW && FRONTEND_VERSION.equals(type)) {
            pendingArgs.clear();
          }
          super.visitTypeInsn(opcode, type);
        }

        @Override
        public void visitInsn(int opcode) {
          if (opcode >= ICONST_0 && opcode <= ICONST_5) {
            pendingArgs.add(opcode - ICONST_0);
          }
          super.visitInsn(opcode);
        }

        @Override
        public void visitIntInsn(int opcode, int operand) {
          if (opcode == BIPUSH || opcode == SIPUSH) {
            pendingArgs.add(operand);
          }
          super.visitIntInsn(opcode, operand);
        }

        @Override
        public void visitLdcInsn(Object value) {
          if (value instanceof Integer || value instanceof String) {
            pendingArgs.add(value);
          }
          super.visitLdcInsn(value);
        }

        @Override
        public void visitMethodInsn(int opcode, String owner, String name, String descriptor,
            boolean isInterface) {
          if (opcode == INVOKESPECIAL && FRONTEND_VERSION.equals(owner) && "<init>".equals(name)) {
            lastConstructedVersion =
                pendingArgs.stream().map(String::valueOf).collect(Collectors.joining("."));
            pendingArgs.clear();
          }
          super.visitMethodInsn(opcode, owner, name, descriptor, isInterface);
        }

        @Override
        public void visitFieldInsn(int opcode, String owner, String name, String descriptor) {
          if (opcode == PUTSTATIC && lastConstructedVersion != null) {
            fields.put(name, lastConstructedVersion);
            lastConstructedVersion = null;
          }
          super.visitFieldInsn(opcode, owner, name, descriptor);
        }
      }

      @Override
      public void visitEnd() {
        supportedTools[0] = getSupportedTools();
      }

      private SupportedTools getSupportedTools() {
        return SupportedTools.builder()
            .node(getSupportedVersions(NODE))
            .pnpm(getSupportedVersions(PNPM))
            .npm(getSupportedVersions(NPM))
            .bun(getBunVersion())
            .build();
      }

      /**
       * Bun's supported version is exposed as a single {@code SUPPORTED_BUN_VERSION} field of
       * type {@code FrontendVersion}, not as separate major/minor int constants like node/npm/pnpm,
       * and there is no default/should-work version for it.
       */
      private SupportedVersions getBunVersion() {
        String supported = (String) fields.get(SUPPORTED + BUN + VERSION);
        return supported != null
            ? SupportedVersions.builder().supportedVersion(supported).build()
            : null;
      }

      private SupportedVersions getSupportedVersions(String tool) {
        String defaultVersion = getDefaultVersion(tool);
        String supportedVersion = getVersion(SUPPORTED, tool);
        String shouldWorkVersion = getVersion(SHOULD_WORK, tool);
        return defaultVersion != null || supportedVersion != null ? SupportedVersions.builder()
          .defaultVersion(defaultVersion)
            .supportedVersion(supportedVersion)
          .shouldWorkVersion(shouldWorkVersion)
          .build() : null;
      }

      private String getDefaultVersion(String tool) {
        String s = (String) fields.get(DEFAULT + tool + VERSION);
        return s == null ? null : s.replaceFirst("^[Vv]", "");
      }

      private String getVersion(String prefix, String tool) {
        Object major = fields.get(prefix+tool+MAJOR_VERSION);
        Object minor = fields.get(prefix+tool+MINOR_VERSION);
        return major!=null && minor!=null ? major +"."+minor : null;
      }
    };

    // SKIP_CODE is intentionally omitted: the <clinit> bytecode must be read to recover
    // SUPPORTED_BUN_VERSION, which is built at runtime (new FrontendVersion(...)) rather than
    // stored as a compile-time constant field.
    new ClassReader(data).accept(cv, SKIP_DEBUG | SKIP_FRAMES);
    return supportedTools[0];
  }

}

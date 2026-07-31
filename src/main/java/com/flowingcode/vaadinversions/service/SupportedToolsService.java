package com.flowingcode.vaadinversions.service;

import static org.springframework.asm.ClassReader.SKIP_CODE;
import static org.springframework.asm.ClassReader.SKIP_DEBUG;
import static org.springframework.asm.ClassReader.SKIP_FRAMES;
import static org.springframework.asm.Opcodes.ASM9;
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
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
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
      public void visitEnd() {
        supportedTools[0] = getSupportedTools();
      }

      private SupportedTools getSupportedTools() {
        return SupportedTools.builder()
            .node(getSupportedVersions(NODE))
            .pnpm(getSupportedVersions(PNPM))
            .npm(getSupportedVersions(NPM))
            .build();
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

    new ClassReader(data).accept(cv, SKIP_CODE | SKIP_DEBUG | SKIP_FRAMES);
    return supportedTools[0];
  }

}

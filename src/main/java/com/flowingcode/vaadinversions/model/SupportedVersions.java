package com.flowingcode.vaadinversions.model;

import lombok.AccessLevel;
import lombok.Builder;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.json.JSONObject;

@Getter
@Builder
@RequiredArgsConstructor(access = AccessLevel.PRIVATE)
@EqualsAndHashCode
public class SupportedVersions {

  private static final String DEFAULT_VERSION = "default";
  private static final String SUPPORTED_VERSION = "supported";
  private static final String SHOULD_WORK_VERSION = "shouldWork";

  private final String defaultVersion;
  private final String supportedVersion;
  private final String shouldWorkVersion;

  @Override
  public String toString() {
    String s = defaultVersion != null ? defaultVersion + "/" + supportedVersion : supportedVersion;
    if (shouldWorkVersion != null) {
      s += " (should work: " + shouldWorkVersion + ")";
    }
    return s;
  }

  public JSONObject toJson() {
    JSONObject obj = new JSONObject();
    if (defaultVersion != null) {
      obj.put(DEFAULT_VERSION, defaultVersion);
    }
    if (supportedVersion != null) {
      obj.put(SUPPORTED_VERSION, supportedVersion);
    }
    if (shouldWorkVersion != null) {
      obj.put(SHOULD_WORK_VERSION, shouldWorkVersion);
    }
    return obj;
  }

  public static SupportedVersions fromJson(JSONObject obj) {
    var b = builder();
    if (obj.has(DEFAULT_VERSION)) {
      b.defaultVersion(obj.getString(DEFAULT_VERSION));
    }
    if (obj.has(SUPPORTED_VERSION)) {
      b.supportedVersion(obj.getString(SUPPORTED_VERSION));
    }
    if (obj.has(SHOULD_WORK_VERSION)) {
      b.shouldWorkVersion(obj.getString(SHOULD_WORK_VERSION));
    }
    return b.build();
  }

}
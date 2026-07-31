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
public class SupportedTools {

  private static final String NPM = "npm";
  private static final String NODE = "node";
  private static final String PNPM = "pnpm";
  private static final String BUN = "bun";

  private final SupportedVersions npm;
  private final SupportedVersions node;
  private final SupportedVersions pnpm;
  private final SupportedVersions bun;

  @Override
  public String toString() {
    StringBuilder sb = new StringBuilder();
    if (npm != null) {
      sb.append("NPM=").append(npm);
    }
    if (node != null) {
      sb.append(" NODE=").append(node);
    }
    if (pnpm != null) {
      sb.append(" PNPM=").append(pnpm);
    }
    if (bun != null) {
      sb.append(" BUN=").append(bun);
    }
    return sb.toString().trim();
  }

  public JSONObject toJson() {
    JSONObject obj = new JSONObject();
    if (npm != null) {
      obj.put(NPM, npm.toJson());
    }
    if (pnpm != null) {
      obj.put(PNPM, pnpm.toJson());
    }
    if (node != null) {
      obj.put(NODE, node.toJson());
    }
    if (bun != null) {
      obj.put(BUN, bun.toJson());
    }
    return obj;
  }

  public static SupportedTools fromJson(JSONObject obj) {
    var b = builder();
    if (obj.has(NPM)) {
      b.npm(SupportedVersions.fromJson(obj.getJSONObject(NPM)));
    }
    if (obj.has(PNPM)) {
      b.pnpm(SupportedVersions.fromJson(obj.getJSONObject(PNPM)));
    }
    if (obj.has(NODE)) {
      b.node(SupportedVersions.fromJson(obj.getJSONObject(NODE)));
    }
    if (obj.has(BUN)) {
      b.bun(SupportedVersions.fromJson(obj.getJSONObject(BUN)));
    }
    return b.build();
  }
}

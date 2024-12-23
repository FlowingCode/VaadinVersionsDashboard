package com.flowingcode.vaadinversions.model;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

public class MinorVersion implements Comparable<MinorVersion> {

  private final PatchVersion first;
  private final PatchVersion last;

  @Getter
  @Setter
  private boolean requiresSubscription;

  @Getter
  @Setter
  private boolean supported;

  @Getter
  @Setter
  private LocalDate endOfSupport;

  public MinorVersion(List<PatchVersion> vv) {
    first = vv.stream().min(Comparator.naturalOrder()).get();
    last = vv.stream().max(Comparator.naturalOrder()).get();
    if (!first.getVersion().getMinor().equals(last.getVersion().getMinor())) {
      throw new IllegalArgumentException();
    }
  }

  public LocalDate getFirstReleaseDate() {
    return first.getReleaseDate();
  }

  public LocalDate getLastReleaseDate() {
    return last.getReleaseDate();
  }

  public VersionNumber getLastReleaseVersion() {
    return last.getVersion();
  }

  public String getMinorString() {
    String v = last.getVersion().toString();
    return v.substring(0, v.lastIndexOf('.'));
  }

  @Override
  public int compareTo(MinorVersion o) {
    return getLastReleaseVersion().compareTo(o.getLastReleaseVersion());
  }

  @Override
  public String toString() {
    return getLastReleaseVersion() + " " + getFirstReleaseDate() + "/" + getLastReleaseDate()
        + (supported ? "" : " EOL") + (requiresSubscription ? "*" : "");
  }


}

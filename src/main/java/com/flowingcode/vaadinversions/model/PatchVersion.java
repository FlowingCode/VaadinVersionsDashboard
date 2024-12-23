package com.flowingcode.vaadinversions.model;

import java.time.LocalDate;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@Getter
public class PatchVersion implements Comparable<PatchVersion> {

  private final VersionNumber version;
  private final LocalDate releaseDate;

  @Override
  public int compareTo(PatchVersion o) {
    return version.compareTo(o.version);
  }

  @Override
  public String toString() {
    return version + " " + releaseDate;
  }
}

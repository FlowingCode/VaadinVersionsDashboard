package com.flowingcode.vaadinversions.model;

import java.util.Arrays;
import java.util.stream.Stream;

public class VersionNumber implements Comparable<VersionNumber> {

  private final int v[];

  public VersionNumber(String v) {
    this(Stream.of(v.split("\\.")).mapToInt(Integer::parseInt).toArray());
  }

  public VersionNumber(int[] v) {
    if (v.length != 3) {
      throw new IllegalArgumentException();
    }
    this.v = v;
  }

  @Override
  public int compareTo(VersionNumber o) {
    return Arrays.compare(v, o.v);
  }

  @Override
  public String toString() {
    return v[0] + "." + v[1] + "." + v[2];
  }

  @Override
  public int hashCode() {
    return Arrays.hashCode(v);
  }

  @Override
  public boolean equals(Object obj) {
    if (this == obj) {
      return true;
    }
    if (obj == null) {
      return false;
    }
    if (getClass() != obj.getClass()) {
      return false;
    }
    VersionNumber other = (VersionNumber) obj;
    return Arrays.equals(v, other.v);
  }

  public VersionNumber getMinor() {
    return new VersionNumber(new int[] {v[0], v[1], 0});
  }

  public int getMajor() {
    return v[0];
  }

}

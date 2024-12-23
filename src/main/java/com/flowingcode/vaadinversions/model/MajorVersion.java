package com.flowingcode.vaadinversions.model;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import lombok.Getter;
import lombok.ToString;
import org.ini4j.Profile.Section;

@ToString
public class MajorVersion implements Comparable<MajorVersion> {

  private LocalDate endOfFreeMaintenance;

  @Getter
  private int majorVersion;

  private List<MinorVersion> minors;

  public MajorVersion(Section section) {
    majorVersion = Integer.parseInt(section.getName().substring(7));
    endOfFreeMaintenance = getDate(section, "free");
    minors = new ArrayList<>();
  }

  private LocalDate getDate(Section section, String key) {
    return Optional.ofNullable(section.get(key)).map(LocalDate::parse).orElse(null);
  }

  public void setSupportedMinors(List<MinorVersion> vv) {
    if (vv.stream().anyMatch(v -> v.getLastReleaseVersion().getMajor() != majorVersion)) {
      throw new IllegalArgumentException();
    }

    minors = vv.stream().sorted(Comparator.reverseOrder()).toList();

    // Minor versions are supported for 3 more months after the next minor is released.

    LocalDate today = LocalDate.now();

    minors.get(0).setSupported(true);

    for (int i = 1; i < minors.size(); i++) {
      var next = minors.get(i - 1);
      var prev = minors.get(i);

      LocalDate endOfSupport = next.getFirstReleaseDate().plusMonths(3);
      prev.setEndOfSupport(endOfSupport);
      prev.setSupported(today.compareTo(endOfSupport) < 0);
    }

    if (endOfFreeMaintenance != null) {
      for (MinorVersion v : minors) {
        v.setRequiresSubscription(v.getLastReleaseDate().compareTo(endOfFreeMaintenance) > 0);
      }
    }

  }

  public List<MinorVersion> getMinors() {
    return new ArrayList<>(minors);
  }

  @Override
  public int compareTo(MajorVersion o) {
    return Integer.compare(majorVersion, o.majorVersion);
  }

}

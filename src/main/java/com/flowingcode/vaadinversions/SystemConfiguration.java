package com.flowingcode.vaadinversions;

import com.flowingcode.vaadinversions.model.MajorVersion;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.Map;
import java.util.TreeMap;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.ini4j.Config;
import org.ini4j.Ini;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Component;

@Component
public class SystemConfiguration {

  private Map<Integer,MajorVersion> majorVersions;

  public SystemConfiguration(@Value("${config-file:classpath:/config.ini}") Resource resource)
      throws IOException {
    Ini ini;
    Config.getGlobal().setTree(false);
    try (InputStream in = resource.getInputStream()) {
        ini = new Ini(in);
    }

    majorVersions = new TreeMap<>(Comparator.reverseOrder());
    majorVersions.putAll(ini.entrySet().stream()
      .filter(e->e.getKey().startsWith("vaadin."))
      .map(Map.Entry::getValue)
      .map(MajorVersion::new)
        .collect(Collectors.toMap(MajorVersion::getMajorVersion, Function.identity())));
  }

  public Collection<MajorVersion> getMajorVersions() {
    return new ArrayList<>(majorVersions.values());
  }

  public MajorVersion getMajorVersion(int v) {
    return majorVersions.get(v);
  }

}

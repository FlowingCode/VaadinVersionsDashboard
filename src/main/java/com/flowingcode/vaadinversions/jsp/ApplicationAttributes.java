package com.flowingcode.vaadinversions.jsp;

import com.flowingcode.vaadinversions.SystemConfiguration;
import jakarta.servlet.ServletContext;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.context.ServletContextAware;

@Configuration
public class ApplicationAttributes implements ServletContextAware {

  @Autowired
  private SystemConfiguration configuration;

  @Override
  public void setServletContext(ServletContext servletContext) {
    servletContext.setAttribute("versions", configuration.getMajorVersions());
  }

}

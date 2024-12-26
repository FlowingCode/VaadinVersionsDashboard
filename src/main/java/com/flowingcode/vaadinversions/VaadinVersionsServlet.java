package com.flowingcode.vaadinversions;

import com.flowingcode.vaadinversions.service.VaadinVersionsService;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Date;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.context.support.SpringBeanAutowiringSupport;

@WebServlet("")
public class VaadinVersionsServlet extends HttpServlet {

  private static final long serialVersionUID = 1L;

  @Autowired
  private VaadinVersionsService service;

  @Override
  public void init() throws ServletException {
    SpringBeanAutowiringSupport.processInjectionBasedOnServletContext(this, getServletContext());
  }

  @Override
  protected void doGet(HttpServletRequest request, HttpServletResponse response)
      throws ServletException, IOException {

    service.update();

    response.setHeader("Cache-Control", "max-age=7200");
    request.setAttribute("lastUpdated", new Date());
    request.getRequestDispatcher("/WEB-INF/index.jsp").forward(request, response);
  }

}

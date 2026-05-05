package com.ordermanagement;

import com.ordermanagement.config.ApplicationConfig;
import com.ordermanagement.servlet.*;
import jakarta.servlet.DispatcherType;
import jakarta.servlet.MultipartConfigElement;
import org.eclipse.jetty.server.Server;
import org.eclipse.jetty.servlet.FilterHolder;
import org.eclipse.jetty.servlet.ServletContextHandler;
import org.eclipse.jetty.servlet.ServletHolder;

import java.util.EnumSet;

public class Main {

    public static void main(String[] args) throws Exception {
        int port = Integer.parseInt(
                ApplicationConfig.getInstance().getProperty("server.port", "8080"));

        Server server = new Server(port);
        ServletContextHandler context = new ServletContextHandler(ServletContextHandler.SESSIONS);
        context.setContextPath("/");

        // CORS filter
        FilterHolder cors = new FilterHolder(new CorsFilter());
        context.addFilter(cors, "/*", EnumSet.of(DispatcherType.REQUEST, DispatcherType.FORWARD));

        // Servlets
        context.addServlet(new ServletHolder(new AuthServlet()),    "/api/auth/*");
        context.addServlet(new ServletHolder(new OrderServlet()),   "/api/orders/*");
        context.addServlet(new ServletHolder(new ProductServlet()), "/api/products/*");
        context.addServlet(new ServletHolder(new UserServlet()),    "/api/users/*");
        context.addServlet(new ServletHolder(new PaymentServlet()), "/api/payments/*");
        String uploadDir = ApplicationConfig.getInstance().getProperty("upload.dir", "./uploads");
        MultipartConfigElement multipartConfig = new MultipartConfigElement(
                uploadDir, 5 * 1024 * 1024L, 10 * 1024 * 1024L, 0);

        ServletHolder uploadHolder = new ServletHolder(new ImageServlet());
        uploadHolder.getRegistration().setMultipartConfig(multipartConfig);
        context.addServlet(uploadHolder, "/api/images/*");
        context.addServlet(new ServletHolder(new ImageServlet()), "/uploads/*");

        server.setHandler(context);
        server.start();
        System.out.println("Order Management System started on port " + port);
        server.join();
    }
}

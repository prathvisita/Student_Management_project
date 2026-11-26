package com.pk.Student_Management_project.SpringSec;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.net.http.WebSocket;

@Component
public class jwtFilter extends OncePerRequestFilter {

    @Autowired
    private ApplicationContext context;

    @Autowired
    private JwtService jwtService;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {
        String authHeader=request.getHeader("Authorization");
        String Token=null;
        String username=null;

        if(authHeader!=null&&authHeader.startsWith("Bearer ")){
            Token=authHeader.substring(7);
            username=JwtService.extract(Token);
        }

        if(username!=null&& SecurityContextHolder.getContext().getAuthentication()==null){
            UserDetails userDetailsr=context.getBean(MyUserDetailService.class).loadUserByUsername(username);

            if(jwtService.validate(userDetailsr,Token)){
                UsernamePasswordAuthenticationToken AUTH_TOKEN=new UsernamePasswordAuthenticationToken(userDetailsr,null,userDetailsr.getAuthorities());
                AUTH_TOKEN.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                SecurityContextHolder.getContext().setAuthentication(AUTH_TOKEN);
            }
            filterChain.doFilter(request,response);
        }
    }
}

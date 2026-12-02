package com.familymanager.auth.service.impl;

import com.familymanager.common.exception.ConflictException;
import com.familymanager.common.exception.UnauthorizedException;
import com.familymanager.modules.auth.dto.request.*;
import com.familymanager.modules.auth.mapper.AuthMapper;
import com.familymanager.modules.auth.service.impl.AuthServiceImpl;
import com.familymanager.modules.user.entity.User;
import com.familymanager.modules.user.repository.UserRepository;
import com.familymanager.security.JwtService;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.*;
import org.springframework.security.crypto.password.PasswordEncoder;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceImplTest {
    @Mock UserRepository repo; @Mock PasswordEncoder encoder; @Mock AuthenticationManager manager; @Mock JwtService jwt;
    AuthServiceImpl service;
    @BeforeEach void init(){ service=new AuthServiceImpl(repo,encoder,manager,jwt,new AuthMapper(),86400000L); }

    @Test void registerNormalizesEmailHashesPasswordAndReturnsToken(){
        var req=new RegisterRequest(" PERSON@Example.COM ","password123");
        var saved=new User("person@example.com","encoded");
        when(repo.existsByEmailIgnoreCase("person@example.com")).thenReturn(false);
        when(encoder.encode("password123")).thenReturn("encoded");
        when(repo.save(any(User.class))).thenReturn(saved);
        when(jwt.generateToken("person@example.com")).thenReturn("token");
        var result=service.register(req);
        assertEquals("token",result.accessToken()); assertEquals("Bearer",result.tokenType());
        assertEquals(86400L,result.expiresIn()); assertEquals("person@example.com",result.user().email());
        verify(repo).save(argThat(u->u.getEmail().equals("person@example.com") && u.getPasswordHash().equals("encoded")));
    }
    @Test void registerRejectsDuplicateEmail(){
        when(repo.existsByEmailIgnoreCase("person@example.com")).thenReturn(true);
        assertThrows(ConflictException.class,()->service.register(new RegisterRequest(" Person@Example.com ","password123")));
        verify(repo,never()).save(any()); verifyNoInteractions(encoder);
    }
    @Test void loginAuthenticatesAndReturnsToken(){
        var user=new User("person@example.com","encoded");
        when(repo.findByEmailIgnoreCase("person@example.com")).thenReturn(Optional.of(user));
        when(jwt.generateToken("person@example.com")).thenReturn("token");
        var result=service.login(new LoginRequest(" PERSON@Example.COM ","password123"));
        verify(manager).authenticate(argThat(a->a.getName().equals("person@example.com") && a.getCredentials().equals("password123")));
        assertEquals("token",result.accessToken()); assertEquals("person@example.com",result.user().email());
    }
    @Test void loginRejectsBadCredentials(){
        doThrow(new BadCredentialsException("bad")).when(manager).authenticate(any());
        assertThrows(UnauthorizedException.class,()->service.login(new LoginRequest("person@example.com","wrong")));
        verify(repo,never()).findByEmailIgnoreCase(anyString()); verify(jwt,never()).generateToken(anyString());
    }
    @Test void loginRejectsMissingUserAfterAuthentication(){
        when(repo.findByEmailIgnoreCase("person@example.com")).thenReturn(Optional.empty());
        assertThrows(UnauthorizedException.class,()->service.login(new LoginRequest("person@example.com","password123")));
        verify(jwt,never()).generateToken(anyString());
    }
    @Test void loginRejectsDeactivatedAccount(){
        var user=new User("person@example.com","encoded"); user.setActive(false);
        when(repo.findByEmailIgnoreCase("person@example.com")).thenReturn(Optional.of(user));
        var ex=assertThrows(UnauthorizedException.class,()->service.login(new LoginRequest("person@example.com","password123")));
        assertEquals("This account has been deactivated",ex.getMessage()); verify(jwt,never()).generateToken(anyString());
    }
}

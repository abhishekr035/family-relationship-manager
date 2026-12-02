package com.familymanager.user.service.impl;

import com.familymanager.common.exception.*;
import com.familymanager.modules.user.dto.request.UpdateUserRequest;
import com.familymanager.modules.user.entity.User;
import com.familymanager.modules.user.mapper.UserMapper;
import com.familymanager.modules.user.repository.UserRepository;
import com.familymanager.modules.user.service.impl.UserServiceImpl;
import org.junit.jupiter.api.*; import org.junit.jupiter.api.extension.ExtendWith; import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension; import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*; import static org.mockito.ArgumentMatchers.*; import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceImplTest {
    @Mock UserRepository repo; UserServiceImpl service;
    @BeforeEach void init(){service=new UserServiceImpl(repo,new UserMapper());}
    @Test void getProfileMapsUser(){
        when(repo.findByEmailIgnoreCase("person@example.com")).thenReturn(Optional.of(new User("person@example.com","hash")));
        var result=service.getCurrentUserProfile(" person@example.com ");
        assertEquals("person@example.com",result.email()); assertTrue(result.active()); assertFalse(result.emailVerified());
    }
    @Test void getProfileRejectsBlankEmail(){assertThrows(ResourceNotFoundException.class,()->service.getCurrentUserProfile(" ")); verifyNoInteractions(repo);}
    @Test void getProfileRejectsUnknownUser(){when(repo.findByEmailIgnoreCase("missing@example.com")).thenReturn(Optional.empty()); assertThrows(ResourceNotFoundException.class,()->service.getCurrentUserProfile("missing@example.com"));}
    @Test void updateNormalizesEmailAndResetsVerification(){
        var user=new User("old@example.com","hash"); user.setEmailVerified(true);
        when(repo.findByEmailIgnoreCase("old@example.com")).thenReturn(Optional.of(user));
        when(repo.existsByEmailIgnoreCaseAndIdNot("new@example.com",user.getId())).thenReturn(false);
        when(repo.save(user)).thenReturn(user);
        var result=service.updateCurrentUserProfile("old@example.com",new UpdateUserRequest(" NEW@Example.COM "));
        assertEquals("new@example.com",user.getEmail()); assertFalse(user.isEmailVerified()); assertEquals("new@example.com",result.email());
    }
    @Test void updateRejectsEmailUsedByAnotherAccount(){
        var user=new User("old@example.com","hash"); when(repo.findByEmailIgnoreCase("old@example.com")).thenReturn(Optional.of(user));
        when(repo.existsByEmailIgnoreCaseAndIdNot("taken@example.com",user.getId())).thenReturn(true);
        assertThrows(ConflictException.class,()->service.updateCurrentUserProfile("old@example.com",new UpdateUserRequest("taken@example.com")));
        assertEquals("old@example.com",user.getEmail()); verify(repo,never()).save(any());
    }
    @Test void updatePreservesVerificationWhenEmailUnchanged(){
        var user=new User("person@example.com","hash"); user.setEmailVerified(true);
        when(repo.findByEmailIgnoreCase("person@example.com")).thenReturn(Optional.of(user)); when(repo.save(user)).thenReturn(user);
        var result=service.updateCurrentUserProfile("person@example.com",new UpdateUserRequest("PERSON@example.com"));
        assertTrue(user.isEmailVerified()); assertEquals("person@example.com",result.email());
        verify(repo,never()).existsByEmailIgnoreCaseAndIdNot(anyString(),any());
    }
    @Test void updateRejectsUnknownUser(){
        when(repo.findByEmailIgnoreCase("missing@example.com")).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class,()->service.updateCurrentUserProfile("missing@example.com",new UpdateUserRequest("new@example.com")));
    }
}



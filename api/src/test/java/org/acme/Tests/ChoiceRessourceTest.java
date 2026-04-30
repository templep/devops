package org.acme.Tests;

import fr.istic.tlc.dao.ChoiceRepository;
import fr.istic.tlc.dao.PollRepository;
import fr.istic.tlc.dao.UserRepository;
import fr.istic.tlc.resources.ChoiceResourceEx;
import fr.istic.tlc.resources.itf.ChoiceResource;
import org.mockito.Mock;
import fr.istic.tlc.domain.Choice;
import fr.istic.tlc.domain.Poll;
import fr.istic.tlc.domain.User;

import static org.junit.Assert.assertEquals;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.Test;
import org.apache.http.HttpStatus;
import org.junit.jupiter.api.BeforeEach;
import org.mockito.InjectMocks;
import org.mockito.MockitoAnnotations;
import org.springframework.http.ResponseEntity;

import java.util.Arrays;
import java.util.List;

public class ChoiceRessourceTest {
    @InjectMocks
    private ChoiceResourceEx choiceressource;

    @Mock
    private PollRepository repositoryPoll ;
    @Mock
    private ChoiceRepository choiceRep;
    @Mock 
    private UserRepository userRep;
    @BeforeEach
    void initMocks(){
        MockitoAnnotations.openMocks(this);
        }
    @Test
    void TestRetrieveAllChoicesFromPoll_Poll_inexistant(){
        when(this.repositoryPoll.findBySlug("inexistant_slug")).thenReturn(null);
        ResponseEntity<List<Choice>> response = choiceressource.retrieveAllChoicesFromPoll("slug-inexistant");
        assertEquals(org.springframework.http.HttpStatus.NOT_FOUND, response.getStatusCode());
    }
    @Test
    void TestRetrieveAllchoices_Existant(){
        Poll poll1 = new Poll();
        when(this.repositoryPoll.findBySlug("existant_poll")).thenReturn(poll1);
        ResponseEntity<List<Choice>> response=choiceressource.retrieveAllChoicesFromPoll("existant_poll");
        assertEquals(org.springframework.http.HttpStatus.OK, response.getStatusCode());
    }

    @Test
    void TestRetriveAllFromUserExistant(){
        User user=new User();
        when(this.userRep.findById((long) 1)).thenReturn(user);
        when(this.userRep.findById((long)2)).thenReturn(null);
        ResponseEntity<List<Choice>> response = choiceressource.retrieveAllChoicesFromUser((long)1);
        ResponseEntity<List<Choice>> response2 = choiceressource.retrieveAllChoicesFromUser((long)2);
        assertEquals(org.springframework.http.HttpStatus.OK, response.getStatusCode());
        assertEquals(org.springframework.http.HttpStatus.NOT_FOUND , response2.getStatusCode());
    }
    @Test
    void testRetrieveChoiceFromPoll_ChoicePasDansPoll() {
        Poll poll = new Poll();
        Choice choice = new Choice(); 
        poll.setPollChoices(Arrays.asList()); 
        when(repositoryPoll.findBySlug("mon-slug")).thenReturn(poll);
        when(choiceRep.findById(1L)).thenReturn(choice);

        ResponseEntity<Choice> response = choiceressource.retrieveChoiceFromPoll("mon-slug", 1L);
        assertEquals(org.springframework.http.HttpStatus.NOT_FOUND, response.getStatusCode());
    }

     @Test
    void testRetrieveChoiceFromPoll_ChoiceExistantDansPoll() {
        Poll poll = new Poll();
        Choice choice = new Choice();
        poll.setPollChoices(Arrays.asList(choice)); 
        when(repositoryPoll.findBySlug("mon-slug")).thenReturn(poll);
        when(choiceRep.findById(1L)).thenReturn(choice);

        ResponseEntity<Choice> response = choiceressource.retrieveChoiceFromPoll("mon-slug", 1L);
        assertEquals(org.springframework.http.HttpStatus.OK, response.getStatusCode());
        assertEquals(choice, response.getBody());
    }

        

}

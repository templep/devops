package fr.istic.tlc.domain;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class PollTest {

    private Poll poll;

    @BeforeEach
    void setUp() {
        poll = new Poll();
    }

    @Test
    void defaultConstructor_shouldCreatePoll() {
        assertNotNull(poll);
    }

    @Test
    void defaultConstructor_shouldGenerateSlugs() {
        assertNotNull(poll.getSlug());
        assertFalse(poll.getSlug().isEmpty());
        assertNotNull(poll.getSlugAdmin());
        assertFalse(poll.getSlugAdmin().isEmpty());
    }

    @Test
    void defaultConstructor_slugAndSlugAdminShouldBeDifferent() {
        assertNotEquals(poll.getSlug(), poll.getSlugAdmin());
    }

    @Test
    void parameteredConstructor_shouldSetFields() {
        List<Choice> choices = new ArrayList<>();
        Poll p = new Poll("Stand-up", "Paris", "Daily meeting", false, choices);

        assertEquals("Stand-up", p.getTitle());
        assertEquals("Paris", p.getLocation());
        assertEquals("Daily meeting", p.getDescription());
        assertFalse(p.isHas_meal());
        assertSame(choices, p.getPollChoices());
    }

    @Test
    void setTitle_shouldUpdateTitle() {
        poll.setTitle("Sprint Review");
        assertEquals("Sprint Review", poll.getTitle());
    }

    @Test
    void setLocation_shouldUpdateLocation() {
        poll.setLocation("Rennes");
        assertEquals("Rennes", poll.getLocation());
    }

    @Test
    void setDescription_shouldUpdateDescription() {
        poll.setDescription("A description");
        assertEquals("A description", poll.getDescription());
    }

    @Test
    void setHas_meal_shouldToggle() {
        poll.setHas_meal(true);
        assertTrue(poll.isHas_meal());
        poll.setHas_meal(false);
        assertFalse(poll.isHas_meal());
    }

    @Test
    void isClos_defaultShouldBeFalse() {
        assertFalse(poll.isClos());
    }

    @Test
    void setClos_shouldUpdateFlag() {
        poll.setClos(true);
        assertTrue(poll.isClos());
    }

    @Test
    void setSlug_shouldUpdateSlug() {
        poll.setSlug("custom-slug");
        assertEquals("custom-slug", poll.getSlug());
    }

    @Test
    void setSlugAdmin_shouldUpdateSlugAdmin() {
        poll.setSlugAdmin("admin-slug");
        assertEquals("admin-slug", poll.getSlugAdmin());
    }

    @Test
    void addChoice_shouldAddToList() {
        List<Choice> choices = new ArrayList<>();
        poll.setPollChoices(choices);

        Choice c = new Choice();
        poll.addChoice(c);

        assertEquals(1, poll.getPollChoices().size());
        assertTrue(poll.getPollChoices().contains(c));
    }

    @Test
    void removeChoice_shouldRemoveFromList() {
        Choice c = new Choice();
        List<Choice> choices = new ArrayList<>();
        choices.add(c);
        poll.setPollChoices(choices);

        poll.removeChoice(c);

        assertTrue(poll.getPollChoices().isEmpty());
    }

    @Test
    void addComment_shouldAddToList() {
        Comment comment = new Comment();
        poll.addComment(comment);

        assertEquals(1, poll.getPollComments().size());
    }

    @Test
    void removeComment_shouldRemoveFromList() {
        Comment comment = new Comment();
        poll.addComment(comment);
        poll.removeComment(comment);

        assertTrue(poll.getPollComments().isEmpty());
    }

    @Test
    void setSelectedChoice_shouldUpdateSelectedChoice() {
        Choice c = new Choice();
        poll.setSelectedChoice(c);
        assertSame(c, poll.getSelectedChoice());
    }

    @Test
    void setPadURL_shouldUpdatePadURL() {
        poll.setPadURL("https://pad.example.com/abc");
        assertEquals("https://pad.example.com/abc", poll.getPadURL());
    }

    @Test
    void setCreatedAt_shouldUpdateDate() {
        Date now = new Date();
        poll.setCreatedAt(now);
        assertEquals(now, poll.getCreatedAt());
    }

    @Test
    void setUpdatedAt_shouldUpdateDate() {
        Date now = new Date();
        poll.setUpdatedAt(now);
        assertEquals(now, poll.getUpdatedAt());
    }

    @Test
    void toString_shouldContainTitle() {
        poll.setTitle("My Poll");
        assertTrue(poll.toString().contains("My Poll"));
    }
}

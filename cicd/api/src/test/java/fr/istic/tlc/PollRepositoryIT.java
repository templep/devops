package fr.istic.tlc;

import fr.istic.tlc.dao.PollRepository;
import fr.istic.tlc.domain.Poll;
import io.quarkus.test.common.QuarkusTestResource;
import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests d'intégration du PollRepository sur une vraie base MySQL
 * démarrée via Testcontainers (MySQLTestResource).
 */
@QuarkusTest
@QuarkusTestResource(MySQLTestResource.class)
class PollRepositoryIT {

    @Inject
    PollRepository pollRepository;

    @Test
    @Transactional
    void persistAndFindBySlug_shouldWork() {
        Poll poll = new Poll();
        poll.setTitle("Integration Test Poll");
        poll.setLocation("Rennes");
        pollRepository.persist(poll);

        Poll found = pollRepository.findBySlug(poll.getSlug());
        assertNotNull(found, "Le sondage doit être retrouvé par son slug");
        assertEquals("Integration Test Poll", found.getTitle());
        assertEquals("Rennes", found.getLocation());
    }

    @Test
    @Transactional
    void persistAndFindByAdminSlug_shouldWork() {
        Poll poll = new Poll();
        poll.setTitle("Admin Slug Test");
        pollRepository.persist(poll);

        Poll found = pollRepository.findByAdminSlug(poll.getSlugAdmin());
        assertNotNull(found, "Le sondage doit être retrouvé par son slug admin");
        assertEquals("Admin Slug Test", found.getTitle());
    }

    @Test
    @Transactional
    void count_shouldIncrementAfterPersist() {
        long before = pollRepository.count();
        Poll poll = new Poll();
        poll.setTitle("Count Test Poll");
        pollRepository.persist(poll);
        assertEquals(before + 1, pollRepository.count(),
                "Le nombre de sondages doit augmenter de 1 après la persistance");
    }
}

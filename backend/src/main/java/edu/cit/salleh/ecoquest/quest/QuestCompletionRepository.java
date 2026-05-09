package edu.cit.salleh.ecoquest.quest;

import edu.cit.salleh.ecoquest.user.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface QuestCompletionRepository
        extends JpaRepository<QuestCompletion, Long> {

    boolean existsByUserAndQuest(User user, Quest quest);
    List<QuestCompletion> findByUser(User user);
}
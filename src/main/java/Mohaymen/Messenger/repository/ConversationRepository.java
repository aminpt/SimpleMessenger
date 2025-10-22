package Mohaymen.Messenger.repository;

import Mohaymen.Messenger.model.Conversation;
import Mohaymen.Messenger.model.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.Optional;

public interface ConversationRepository extends JpaRepository<Conversation, Long> {
    @Query("""
        select c from Conversation c
        where (c.user1 = :user1 and c.user2 = :user2)
           or (c.user1 = :user2 and c.user2 = :user1)
    """)
    Optional<Conversation> findConversationBetweenTwoUser(User user1, User user2);

    @Query("""
        select c from Conversation c
        where c.user1 = :user
           or c.user2 = :user order by c.lastMessageTime desc
    """)
    Page<Conversation> findConversationsByUser(User user, Pageable pageable);

    Optional<Conversation> findByUuid(String uuid);
}

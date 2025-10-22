package Mohaymen.Messenger.repository;

import Mohaymen.Messenger.model.Conversation;
import Mohaymen.Messenger.model.Message;
import Mohaymen.Messenger.model.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface MessageRepository extends JpaRepository<Message, Integer> {
    Optional<Message> findByUuid(String uuid);
    Page<Message> findByConversationOrderByCreatedAtDesc(Conversation conversation, Pageable pageable);
}

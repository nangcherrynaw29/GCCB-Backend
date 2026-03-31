package be.kdg.gc2bbackend.messaging.infrastructure;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Set;

public interface ChatMessageJpaRepository extends JpaRepository<ChatMessageJpaEntity, Integer> {

    List<ChatMessageJpaEntity> findByChatIdOrderBySentAtAsc(Integer chatId);

    List<ChatMessageJpaEntity> findByChatIdInAndDeletedFalseOrderBySentAtDesc(Set<Integer> chatIds);

    @Modifying
    @Query("DELETE FROM ChatMessageJpaEntity m WHERE m.chatId = :chatId")
    void deleteAllByChatId(@Param("chatId") Integer chatId);
}

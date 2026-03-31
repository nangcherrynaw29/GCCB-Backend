package be.kdg.gc2bbackend.messaging.infrastructure;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ChatMemberJpaRepository extends JpaRepository<ChatMemberJpaEntity, Integer> {

    boolean existsByChat_IdAndUserId(Integer chatId, Integer userId);

    default boolean isNotMember(Integer chatId, Integer userId) {
        return !existsByChat_IdAndUserId(chatId, userId);
    }

    @Modifying
    @Query("DELETE FROM ChatMemberJpaEntity m WHERE m.chat.id = :chatId AND m.userId = :userId")
    void deleteByChat_IdAndUserId(@Param("chatId") Integer chatId, @Param("userId") Integer userId);
}

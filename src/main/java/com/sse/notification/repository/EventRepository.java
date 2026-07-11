package com.sse.notification.repository;

import com.sse.notification.model.Event;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface EventRepository extends JpaRepository<Event, Long> {

    @Query(value = "SELECT * FROM events WHERE channel IN (:channels) AND id > :afterId ORDER BY id ASC",
           nativeQuery = true)
    List<Event> findEventsAfterId(@Param("channels") List<String> channels, @Param("afterId") Long afterId);

    @Query(value = "SELECT * FROM events WHERE channel = :channel ORDER BY id ASC",
           nativeQuery = true)
    List<Event> findByChannel(@Param("channel") String channel);

    @Query(value = "SELECT * FROM events WHERE channel = :channel AND id > :afterId ORDER BY id ASC",
           nativeQuery = true)
    List<Event> findByChannelAfterId(@Param("channel") String channel, @Param("afterId") Long afterId);

    @Query(value = "SELECT * FROM events WHERE channel = :channel ORDER BY id ASC LIMIT :limit",
           nativeQuery = true)
    List<Event> findByChannelWithLimit(@Param("channel") String channel, @Param("limit") int limit);

    @Query(value = "SELECT * FROM events WHERE channel = :channel AND id > :afterId ORDER BY id ASC LIMIT :limit",
           nativeQuery = true)
    List<Event> findByChannelAfterIdWithLimit(@Param("channel") String channel,
                                              @Param("afterId") Long afterId,
                                              @Param("limit") int limit);
}

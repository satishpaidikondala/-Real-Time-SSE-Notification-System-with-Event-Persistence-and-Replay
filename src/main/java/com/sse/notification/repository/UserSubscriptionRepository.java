package com.sse.notification.repository;

import com.sse.notification.model.UserSubscription;
import com.sse.notification.model.UserSubscriptionId;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface UserSubscriptionRepository extends JpaRepository<UserSubscription, UserSubscriptionId> {

    List<UserSubscription> findByUserId(Integer userId);

    boolean existsByUserIdAndChannel(Integer userId, String channel);
}

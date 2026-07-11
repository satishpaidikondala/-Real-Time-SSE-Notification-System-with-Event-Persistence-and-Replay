-- Create events table
CREATE TABLE IF NOT EXISTS events (
    id BIGSERIAL PRIMARY KEY,
    channel VARCHAR(255) NOT NULL,
    event_type VARCHAR(255) NOT NULL,
    payload JSONB NOT NULL,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW()
);

-- Create index on (channel, id) for efficient replay lookups
CREATE INDEX IF NOT EXISTS idx_events_channel_id ON events (channel, id);

-- Create user_subscriptions table
CREATE TABLE IF NOT EXISTS user_subscriptions (
    user_id INTEGER NOT NULL,
    channel VARCHAR(255) NOT NULL,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
    PRIMARY KEY (user_id, channel)
);

-- Seed sample data: two users
INSERT INTO user_subscriptions (user_id, channel) VALUES
    (1, 'notifications'),
    (1, 'alerts'),
    (2, 'notifications'),
    (2, 'system')
ON CONFLICT (user_id, channel) DO NOTHING;

-- Seed sample events
INSERT INTO events (channel, event_type, payload, created_at) VALUES
    ('notifications', 'USER_NOTIFICATION', '{"message": "Welcome to the SSE Notification System!", "userId": 1}', NOW() - INTERVAL '1 hour'),
    ('notifications', 'USER_NOTIFICATION', '{"message": "Your profile has been updated.", "userId": 1}', NOW() - INTERVAL '30 minutes'),
    ('alerts', 'SYSTEM_ALERT', '{"severity": "info", "message": "System is running smoothly."}', NOW() - INTERVAL '15 minutes'),
    ('system', 'SYSTEM_ALERT', '{"severity": "warning", "message": "Scheduled maintenance at 2:00 AM."}', NOW() - INTERVAL '10 minutes'),
    ('notifications', 'USER_NOTIFICATION', '{"message": "New feature available: Event Replay!", "userId": 2}', NOW() - INTERVAL '5 minutes');

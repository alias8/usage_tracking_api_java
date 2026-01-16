-- Seed data for testing
INSERT INTO users (user_id, api_calls_limit_per_hour, current_api_calls) VALUES
    ('550e8400-e29b-41d4-a716-446655440001', 100, 50),   -- User with plenty of calls left
    ('550e8400-e29b-41d4-a716-446655440002', 100, 100),  -- User at limit
    ('550e8400-e29b-41d4-a716-446655440003', 10, 5);     -- User with 5 calls remaining
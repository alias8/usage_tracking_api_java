-- Seed data for testing

-- Insert plans first
INSERT INTO plans (plan_id, plan_name, api_calls_limit_per_hour)
VALUES ('660e8400-e29b-41d4-a716-446655440001', 'Basic', 10),
       ('660e8400-e29b-41d4-a716-446655440002', 'Pro', 100);

-- Insert users referencing plans
INSERT INTO users (user_id, plan_id, current_api_calls)
VALUES ('550e8400-e29b-41d4-a716-446655440001', '660e8400-e29b-41d4-a716-446655440002',
        50),                                                                                  -- Pro user with plenty of calls left
       ('550e8400-e29b-41d4-a716-446655440002', '660e8400-e29b-41d4-a716-446655440002', 100), -- Pro user at limit
       ('550e8400-e29b-41d4-a716-446655440003', '660e8400-e29b-41d4-a716-446655440001',
        5); -- Basic user with 5 calls remaining
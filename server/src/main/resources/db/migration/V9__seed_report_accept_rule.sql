INSERT INTO violation_rule (
    id,
    rule_code,
    name,
    description,
    enabled,
    punishment_json,
    created_at,
    updated_at
)
SELECT
    9000000000001,
    'REPORT_ACCEPTED',
    '举报成立默认处罚',
    '举报成立后默认执行扣分、冻结和侵权作品下架',
    1,
    JSON_OBJECT(
        'deductScore', 30,
        'freezeDays', 7,
        'takeDown', TRUE
    ),
    NOW(3),
    NOW(3)
WHERE NOT EXISTS (
    SELECT 1
    FROM violation_rule
    WHERE rule_code = 'REPORT_ACCEPTED'
);

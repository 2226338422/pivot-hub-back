UPDATE sys_menu
SET status = 0
WHERE code IN ('community', 'community_developer', 'community_public');

DELETE FROM sys_permission
WHERE menu_id IN (
    SELECT uuid FROM sys_menu
    WHERE code IN ('community', 'community_developer', 'community_public')
);

-- * Latest version of each bean of table `recipes`.
CREATE VIEW versioned_recipes AS
WITH vt1 AS (
    SELECT recipes.*,
           COALESCE(recipes.id_original_bean, recipes.id)
               AS actual_id_original_bean
    FROM recipes
)
SELECT * FROM vt1
WHERE vt1.bean_version = (
    SELECT MAX(vt2.bean_version)
    FROM vt1 AS vt2
    WHERE vt2.actual_id_original_bean = vt1.actual_id_original_bean
);

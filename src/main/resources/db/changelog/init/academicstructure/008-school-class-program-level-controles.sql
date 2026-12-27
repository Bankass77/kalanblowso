-- 008-school-class-program-level — contrôles (lecture seule)
-- À exécuter AVANT toute affectation manuelle.
-- Aucune modification de données.

-- Pré-contrôle des échelles : confronter niveau_ordre (classe) et ordre (program_level)
-- pour le même établissement. Si une classe (ex. 3e, niveau_ordre=3) tombe sur un
-- libellé/ordre incohérent, NE PAS faire de reprise automatique : affectation manuelle.
SELECT
    sc.code_classe,
    sc.niveau_ordre,
    p.code      AS programme,
    pl.libelle  AS program_level_libelle,
    pl.ordre    AS program_level_ordre,
    pl.id       AS program_level_id
FROM school_class sc
LEFT JOIN program p
  ON lower(p.etablissement_id::text) = lower(sc.etablissement_id::text)
LEFT JOIN program_level pl
  ON pl.program_id = p.id
 AND pl.ordre = sc.niveau_ordre
ORDER BY sc.code_classe, p.code, pl.ordre;

-- 5a. Nombre de classes par statut (classes sans program_level_id)
--     RATTACHABLE_UNIQUE = exactement 1 candidat (affectation manuelle possible après
--                          confirmation de l'échelle) ; pas de reprise automatique.
WITH candidats_par_classe AS (
    SELECT
        sc.id AS school_class_id,
        COUNT(pl.id) AS nb_candidats
    FROM school_class sc
    LEFT JOIN program p
      ON lower(p.etablissement_id::text) = lower(sc.etablissement_id::text)
    LEFT JOIN program_level pl
      ON pl.program_id = p.id
     AND pl.ordre = sc.niveau_ordre
    WHERE sc.program_level_id IS NULL
    GROUP BY sc.id
)
SELECT
    CASE
        WHEN nb_candidats = 0 THEN 'AUCUNE_CORRESPONDANCE'
        WHEN nb_candidats = 1 THEN 'RATTACHABLE_UNIQUE'
        ELSE 'AMBIGUE'
    END AS statut,
    COUNT(*) AS nombre_classes
FROM candidats_par_classe
GROUP BY 1
ORDER BY 1;

-- 5b. Détail actionnable des classes sans program_level_id (à corriger manuellement)
SELECT
    sc.id                AS school_class_id,
    sc.code_classe,
    sc.etablissement_id,
    sc.niveau_ordre,
    sc.actif,
    COUNT(pl.id)         AS nb_niveaux_correspondants,
    CASE
        WHEN COUNT(pl.id) = 0 THEN 'AUCUNE_CORRESPONDANCE'
        WHEN COUNT(pl.id) = 1 THEN 'RATTACHABLE_UNIQUE'
        ELSE 'AMBIGUE'
    END                  AS motif,
    COALESCE(
        string_agg(
            format('%s (program_level.id=%s, program=%s [%s], ordre=%s)',
                   pl.libelle, pl.id, p.code, p.id, pl.ordre),
            ' | ' ORDER BY p.code, pl.libelle
        ) FILTER (WHERE pl.id IS NOT NULL),
        '(aucun)'
    ) AS candidats
FROM school_class sc
LEFT JOIN program p
  ON lower(p.etablissement_id::text) = lower(sc.etablissement_id::text)
LEFT JOIN program_level pl
  ON pl.program_id = p.id
 AND pl.ordre = sc.niveau_ordre
WHERE sc.program_level_id IS NULL
GROUP BY
    sc.id, sc.code_classe, sc.etablissement_id, sc.niveau_ordre, sc.actif
ORDER BY motif, sc.etablissement_id, sc.niveau_ordre, sc.code_classe;

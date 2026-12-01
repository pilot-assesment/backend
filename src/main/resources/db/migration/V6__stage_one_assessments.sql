-- Reuse the original empty catalogue placeholders; no player data is stored.
UPDATE exercises SET display_order = display_order + 100 WHERE stage_id = 1;
UPDATE exercises SET slug='concentration', title='Concentration', exercise_type='assessment', description='Apply four rules to pairs of digits.', status='available' WHERE id=2;
UPDATE exercises SET slug='acoustic-memory', title='Acoustic Memory', exercise_type='assessment', description='Recall spoken digit sequences.', status='available' WHERE id=3;
UPDATE exercises SET slug='spatial-orientation-ii', title='Spatial Orientation II', exercise_type='assessment', description='Read rotated clocks.', status='available' WHERE id=4;
UPDATE exercises SET title='Mental Arithmetics', exercise_type='assessment', description='Calculate spoken expressions.', status='available' WHERE id=5;
UPDATE exercises SET slug='analytical-thinking', title='Analytical Thinking', exercise_type='assessment', description='Match symbol and letter patterns.', status='available' WHERE id=6;
UPDATE exercises SET slug='visual-perception', title='Visual Perception', exercise_type='assessment', description='Remember and read selected instruments.', status='available' WHERE id=7;
INSERT INTO exercises (id,stage_id,slug,title,description,exercise_type,display_order,status) VALUES
(8,1,'spatial-orientation-iii','Spatial Orientation III','Follow spoken cube rotations.','assessment',108,'available'),
(9,1,'english-vocabulary','English Vocabulary','Choose the meaning that fits.','assessment',109,'available'),
(10,1,'english-grammar','English Grammar','Complete English sentences.','assessment',110,'available'),
(11,1,'english-comprehension','English Comprehension','Read a passage, then answer its question.','assessment',111,'available'),
(12,1,'mathematics-logics','Mathematics and Logics','Solve numerical and logical problems.','assessment',112,'available'),
(13,1,'physics','Physics','Solve physics problems and interpret diagrams.','assessment',113,'available');
UPDATE exercises SET display_order = CASE id WHEN 5 THEN 1 WHEN 2 THEN 2 WHEN 6 THEN 3 WHEN 4 THEN 4 WHEN 8 THEN 5 WHEN 7 THEN 6 WHEN 3 THEN 7 WHEN 1 THEN 8 ELSE id END WHERE stage_id=1;
INSERT INTO exercise_modes (id,exercise_id,slug,title,description,mode_type,display_order,status)
SELECT 100+id,id,'standard','Practice','Reference task format with original practice questions.','standard',1,'available' FROM exercises WHERE stage_id=1 AND exercise_type='assessment';
INSERT INTO exercise_configurations (id,exercise_id,configuration_json,version)
SELECT 100+id,id,JSON_OBJECT(
  'schemaVersion',1,'version',1,'exerciseType','assessment','contentId',slug,
  'questionCount',CASE id WHEN 2 THEN 150 WHEN 4 THEN 50 WHEN 6 THEN 25 WHEN 7 THEN 30 WHEN 11 THEN 5 WHEN 12 THEN 11 WHEN 13 THEN 15 ELSE 20 END,
  'totalSeconds',CASE id WHEN 3 THEN 1800 WHEN 5 THEN 1200 WHEN 7 THEN 900 WHEN 8 THEN 600 WHEN 2 THEN 540 WHEN 4 THEN 600 WHEN 6 THEN 600 WHEN 9 THEN 240 WHEN 10 THEN 240 WHEN 12 THEN 2100 WHEN 13 THEN 2400 ELSE 0 END,
  'prepareSeconds',CASE WHEN id IN(3,5,8) THEN 2 WHEN id=7 THEN 4 ELSE 0 END,
  'exposureSeconds',CASE WHEN id=7 THEN 5 ELSE 0 END,
  'answerSeconds',CASE WHEN id=5 THEN 20 WHEN id=11 THEN 30 ELSE 0 END,
  'readingSeconds',CASE WHEN id=11 THEN 90 ELSE 0 END
),1 FROM exercises WHERE stage_id=1 AND exercise_type='assessment';
UPDATE exercise_modes SET title='Multitasking' WHERE exercise_id=1 AND slug='concentration';
UPDATE exercise_modes SET title='Adaptability',description='P and W swap directions.' WHERE exercise_id=1 AND slug='reversed';
UPDATE exercise_modes SET title='Mixed (extra)' WHERE exercise_id=1 AND slug='mixed';
UPDATE exercise_modes SET description='Normal, Multitasking and Adaptability with a break between each.' WHERE exercise_id=1 AND slug='full-practice';

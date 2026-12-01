UPDATE stages SET status='available', description='Flight multitasking, cognitive tasks and questionnaires.' WHERE id=2;
INSERT INTO exercises (id,stage_id,slug,title,description,exercise_type,display_order,status) VALUES
(14,2,'personality','Personality Questionnaire','Eight sections of preference and self-report items.','stage-two',1,'available'),
(15,2,'flight-multitasking','Flight Multitasking','Two flights with concurrent tasks and memory debriefs.','stage-two',2,'available'),
(16,2,'cognitive-foundation','Cognitive Foundation','Six sections of reasoning, perception and memory.','stage-two',3,'available'),
(17,2,'motivation','Motivation Questionnaire','Thirty-six six-point preference items.','stage-two',4,'available');
INSERT INTO exercise_modes (id,exercise_id,slug,title,description,mode_type,display_order,status)
SELECT 100+id,id,'standard','Practice','Reference format with original practice content.','standard',1,'available' FROM exercises WHERE stage_id=2;
INSERT INTO exercise_configurations (id,exercise_id,configuration_json,version)
SELECT 100+id,id,JSON_OBJECT('schemaVersion',1,'version',1,'exerciseType','stage-two','contentId',slug,
'questionCount',CASE id WHEN 14 THEN 326 WHEN 15 THEN 20 ELSE 36 END,
'totalSeconds',CASE id WHEN 15 THEN 180 WHEN 16 THEN 1800 ELSE 0 END),1 FROM exercises WHERE stage_id=2;

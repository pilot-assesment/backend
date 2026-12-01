INSERT INTO stages (id, slug, title, description, display_order, status) VALUES
(1, '1', 'Stage 1', 'Build your foundations: coordination, focus and control.', 1, 'available'),
(2, '2', 'Stage 2', 'The next chapter of your preparation.', 2, 'coming-soon'),
(3, '3', 'Stage 3', 'More ways to practise are on the horizon.', 3, 'coming-soon'),
(4, '4', 'Stage 4', 'Bring your skills together.', 4, 'coming-soon');
INSERT INTO exercises (id, stage_id, slug, title, description, exercise_type, display_order, status) VALUES
(1, 1, 'hand-eye', 'Hand-Eye Coordination', 'Balance a ball, follow the target and keep your focus.', 'hand-eye', 1, 'available'),
(2, 1, 'multitasking', 'Multitasking', 'Manage several tasks at the same time.', 'multitasking', 2, 'coming-soon'),
(3, 1, 'memory', 'Memory', 'Practise recalling sequences and patterns.', 'memory', 3, 'coming-soon'),
(4, 1, 'spatial-orientation', 'Spatial Orientation', 'Develop your sense of direction and position.', 'spatial-orientation', 4, 'coming-soon'),
(5, 1, 'mental-arithmetic', 'Mental Arithmetic', 'Keep your calculations clear under pressure.', 'mental-arithmetic', 5, 'coming-soon'),
(6, 1, 'reaction-time', 'Reaction Time', 'Respond accurately to changing signals.', 'reaction-time', 6, 'coming-soon'),
(7, 1, 'instrument-monitoring', 'Instrument Monitoring', 'Keep track of instruments and changing information.', 'instrument-monitoring', 7, 'coming-soon');
INSERT INTO exercise_modes (id, exercise_id, slug, title, description, mode_type, display_order, status) VALUES
(1, 1, 'normal', 'Normal', 'Find your balance with standard controls.', 'normal', 1, 'available'),
(2, 1, 'concentration', 'Concentration', 'Balance the ball while responding to colour signals.', 'concentration', 2, 'available'),
(3, 1, 'reversed', 'Reversed Controls', 'Adapt to the opposite Q and P controls.', 'reversed', 3, 'available'),
(4, 1, 'mixed', 'Mixed', 'Combine reversed controls with colour recognition.', 'mixed', 4, 'available'),
(5, 1, 'full-practice', 'Full Practice', 'Run all four modes, with a break between each.', 'full-practice', 5, 'available');
INSERT INTO exercise_configurations (id, exercise_id, configuration_json, version) VALUES
(1, 1, '{"schemaVersion":1,"version":1,"segmentCount":7,"segmentDuration":30,"targetSequence":[3,2,4,1,5,0,6],"physics":{"fixedStepHz":120,"boardLength":14,"ballRadius":0.3,"gravity":9.81,"rollingFactor":0.7142857143,"ballFriction":0.22,"boardDamping":2,"playerTorque":1.8,"ballTorqueInfluence":0.9,"maxBoardAngle":0.32,"maxAngularVelocity":1.2,"dropHeight":2.2},"concentration":{"defaultDifficulty":6,"slow":{"intervalMin":4,"intervalMax":6,"visibleFor":2.2,"responseLimit":2.2},"fast":{"intervalMin":0.8,"intervalMax":1.5,"visibleFor":0.65,"responseLimit":0.65},"leftProbability":0.5,"colorWeights":{"red":1,"green":1,"blue":1}}}', 1);

-- ============================================================
-- Quiz Platform — Sample Seed Data
-- Run this after schema.sql to get sample quizzes + questions
-- ============================================================

USE quiz_platform;

-- Sample Quizzes
INSERT IGNORE INTO quizzes (id, title, description, category_id, created_by, time_limit_sec, difficulty, is_active) VALUES
(1, 'Java Basics', 'Test your core Java knowledge', 5, 1, 600, 1, 1),
(2, 'Math Fundamentals', 'Basic mathematics quiz', 2, 1, 300, 1, 1),
(3, 'General Science', 'Science questions for everyone', 3, 1, 600, 2, 1),
(4, 'World History', 'Key events in world history', 4, 1, 600, 2, 1),
(5, 'Tech & Computers', 'Technology and computer science', 5, 1, 600, 3, 1);

-- Java Basics Questions
INSERT IGNORE INTO questions (quiz_id, category_id, type, text, option_a, option_b, option_c, option_d, correct_option, difficulty, explanation) VALUES
(1, 5, 'mcq', 'What does JVM stand for?', 'Java Virtual Machine', 'Java Variable Method', 'Java Verified Module', 'Java Version Manager', 'A', 1, 'JVM stands for Java Virtual Machine.'),
(1, 5, 'mcq', 'Which keyword is used to inherit a class in Java?', 'extends', 'implements', 'inherits', 'super', 'A', 1, 'The extends keyword is used for class inheritance.'),
(1, 5, 'mcq', 'What is the default value of an int in Java?', '0', 'null', '-1', 'undefined', 'A', 1, 'Primitive int fields default to 0.'),
(1, 5, 'mcq', 'Which of these is NOT a Java primitive type?', 'String', 'int', 'boolean', 'char', 'A', 1, 'String is a class, not a primitive type.'),
(1, 5, 'true_false', 'Java is a platform-independent language.', NULL, NULL, NULL, NULL, 'true', 1, 'Java compiles to bytecode which runs on any JVM.'),
(1, 5, 'true_false', 'An interface can have a constructor in Java.', NULL, NULL, NULL, NULL, 'false', 2, 'Interfaces cannot have constructors.'),
(1, 5, 'mcq', 'Which method is the entry point of a Java program?', 'main()', 'start()', 'run()', 'init()', 'A', 1, 'public static void main(String[] args) is the entry point.'),
(1, 5, 'fill_blank', 'The process of converting an object into a byte stream is called ___.', NULL, NULL, NULL, NULL, 'Serialization', 2, 'Serialization converts objects to byte streams.'),
(1, 5, 'mcq', 'What is the size of int in Java?', '4 bytes', '2 bytes', '8 bytes', '1 byte', 'A', 1, 'int is always 4 bytes (32 bits) in Java.'),
(1, 5, 'mcq', 'Which collection does NOT allow duplicate elements?', 'Set', 'List', 'ArrayList', 'LinkedList', 'A', 2, 'Set does not allow duplicate elements.');

-- Math Questions
INSERT IGNORE INTO questions (quiz_id, category_id, type, text, option_a, option_b, option_c, option_d, correct_option, difficulty, explanation) VALUES
(2, 2, 'mcq', 'What is 2 to the power of 10?', '1024', '512', '2048', '256', 'A', 1, '2^10 = 1024.'),
(2, 2, 'mcq', 'What is the value of pi to 2 decimal places?', '3.14', '3.41', '3.12', '3.16', 'A', 1, 'Pi ≈ 3.14159...'),
(2, 2, 'true_false', 'A prime number has exactly two distinct factors.', NULL, NULL, NULL, NULL, 'true', 1, 'A prime is divisible only by 1 and itself.'),
(2, 2, 'fill_blank', 'The square root of 144 is ___.', NULL, NULL, NULL, NULL, '12', 1, '12 x 12 = 144.'),
(2, 2, 'mcq', 'What is 15% of 200?', '30', '25', '35', '20', 'A', 1, '15/100 x 200 = 30.');

-- Science Questions
INSERT IGNORE INTO questions (quiz_id, category_id, type, text, option_a, option_b, option_c, option_d, correct_option, difficulty, explanation) VALUES
(3, 3, 'mcq', 'What is the chemical symbol for water?', 'H2O', 'CO2', 'O2', 'H2', 'A', 1, 'Water is H2O - two hydrogen atoms and one oxygen atom.'),
(3, 3, 'mcq', 'How many planets are in our solar system?', '8', '9', '7', '10', 'A', 1, 'There are 8 planets after Pluto was reclassified.'),
(3, 3, 'true_false', 'The Earth is the third planet from the Sun.', NULL, NULL, NULL, NULL, 'true', 1, 'Mercury, Venus, Earth - Earth is third.'),
(3, 3, 'fill_blank', 'The powerhouse of the cell is the ___.', NULL, NULL, NULL, NULL, 'mitochondria', 1, 'Mitochondria produce ATP energy for the cell.'),
(3, 3, 'mcq', 'What is the speed of light?', '3x10^8 m/s', '3x10^6 m/s', '3x10^10 m/s', '3x10^4 m/s', 'A', 2, 'Speed of light is approximately 3x10^8 meters per second.');
